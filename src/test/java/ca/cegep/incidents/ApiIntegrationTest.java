package ca.cegep.incidents;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ApiIntegrationTest {

    private static final Pattern ID = Pattern.compile("\"id\"\\s*:\\s*(\\d+)");
    private static final String INCIDENT_VALIDE = "{\"description\":\"Écran noir\",\"priorite\":\"HAUTE\",\"posteId\":1}";

    @Value("${local.server.port}")
    private int port;

    private final HttpClient client = HttpClient.newHttpClient();

    private HttpResponse<String> envoyer(String methode, String chemin, String corps) throws Exception {
        HttpRequest requete = HttpRequest.newBuilder(URI.create("http://localhost:" + port + chemin))
                .header("Content-Type", "application/json")
                .method(methode, corps == null ? BodyPublishers.noBody() : BodyPublishers.ofString(corps))
                .build();
        return client.send(requete, BodyHandlers.ofString());
    }

    private long creerIncident() throws Exception {
        HttpResponse<String> reponse = envoyer("POST", "/api/incidents", INCIDENT_VALIDE);
        assertEquals(201, reponse.statusCode());
        Matcher m = ID.matcher(reponse.body());
        assertTrue(m.find(), "Aucun id dans : " + reponse.body());
        return Long.parseLong(m.group(1));
    }

    @Test
    void listerLocaux_retourne200() throws Exception {
        assertEquals(200, envoyer("GET", "/api/locaux", null).statusCode());
    }

    @Test
    void listerPostes_retourne200() throws Exception {
        assertEquals(200, envoyer("GET", "/api/postes", null).statusCode());
    }

    @Test
    void trouverLocal_existant_retourne200() throws Exception {
        assertEquals(200, envoyer("GET", "/api/locaux/1", null).statusCode());
    }

    @Test
    void trouverLocal_inexistant_retourne404() throws Exception {
        assertEquals(404, envoyer("GET", "/api/locaux/999999", null).statusCode());
    }

    @Test
    void trouverPoste_existant_retourne200() throws Exception {
        assertEquals(200, envoyer("GET", "/api/postes/1", null).statusCode());
    }

    @Test
    void trouverPoste_inexistant_retourne404() throws Exception {
        assertEquals(404, envoyer("GET", "/api/postes/999999", null).statusCode());
    }

    @Test
    void creerIncident_valide_estOuvert() throws Exception {
        long id = creerIncident();

        HttpResponse<String> reponse = envoyer("GET", "/api/incidents/" + id, null);

        assertEquals(200, reponse.statusCode());
        assertTrue(reponse.body().contains("OUVERT"));
    }

    @Test
    void listerIncidents_retourne200() throws Exception {
        creerIncident();

        HttpResponse<String> reponse = envoyer("GET", "/api/incidents", null);

        assertEquals(200, reponse.statusCode());
        assertTrue(reponse.body().contains("Écran noir"));
    }

    @Test
    void creerIncident_sansPosteId_retourne400() throws Exception {
        HttpResponse<String> reponse = envoyer("POST", "/api/incidents",
                "{\"description\":\"Sans poste\",\"priorite\":\"HAUTE\"}");

        assertEquals(400, reponse.statusCode());
    }

    @Test
    void creerIncident_posteInexistant_retourne404() throws Exception {
        HttpResponse<String> reponse = envoyer("POST", "/api/incidents",
                "{\"description\":\"Poste fantôme\",\"priorite\":\"HAUTE\",\"posteId\":999999}");

        assertEquals(404, reponse.statusCode());
    }

    @Test
    void trouverIncident_inexistant_retourne404() throws Exception {
        assertEquals(404, envoyer("GET", "/api/incidents/999999", null).statusCode());
    }

    @Test
    void assignerTechnicien_formateLeNomEtPasseAAssigne() throws Exception {
        long id = creerIncident();

        HttpResponse<String> reponse = envoyer("PATCH", "/api/incidents/" + id + "/assigner",
                "{\"technicien\":\"  wIllIAm AlEx    AngEl \"}");

        assertEquals(200, reponse.statusCode());
        assertTrue(reponse.body().contains("William Alex Angel"));
        assertTrue(reponse.body().contains("ASSIGNE"));
    }

    @Test
    void assignerTechnicien_nomVide_retourne400() throws Exception {
        long id = creerIncident();

        HttpResponse<String> reponse = envoyer("PATCH", "/api/incidents/" + id + "/assigner",
                "{\"technicien\":\"   \"}");

        assertEquals(400, reponse.statusCode());
    }

    @Test
    void incidentFerme_nePeutPasEtreRouvert_retourne409() throws Exception {
        long id = creerIncident();
        envoyer("PATCH", "/api/incidents/" + id + "/assigner", "{\"technicien\":\"Angel\"}");
        for (String statut : new String[] {"EN_COURS", "RESOLU", "FERME"}) {
            assertEquals(200, envoyer("PATCH", "/api/incidents/" + id + "/statut",
                    "{\"nouveauStatut\":\"" + statut + "\"}").statusCode());
        }

        HttpResponse<String> reponse = envoyer("PATCH", "/api/incidents/" + id + "/statut",
                "{\"nouveauStatut\":\"OUVERT\"}");

        assertEquals(409, reponse.statusCode());
    }

    @Test
    void supprimerIncident_retourne204_puis404() throws Exception {
        long id = creerIncident();

        assertEquals(204, envoyer("DELETE", "/api/incidents/" + id, null).statusCode());
        assertEquals(404, envoyer("GET", "/api/incidents/" + id, null).statusCode());
    }

    @Test
    void changerStatut_incidentInexistant_retourne404() throws Exception {
        HttpResponse<String> reponse = envoyer("PATCH", "/api/incidents/999999/statut",
                "{\"nouveauStatut\":\"EN_COURS\"}");

        assertEquals(404, reponse.statusCode());
    }

    @Test
    void assignerTechnicien_incidentInexistant_retourne404() throws Exception {
        HttpResponse<String> reponse = envoyer("PATCH", "/api/incidents/999999/assigner",
                "{\"technicien\":\"Will\"}");

        assertEquals(404, reponse.statusCode());
    }

    @Test
    void delaiCible_prioriteHaute_estPlafonneA4() throws Exception {
        long id = creerIncident();

        HttpResponse<String> reponse =
                envoyer("GET", "/api/incidents/" + id + "/delai-cible?heuresEcoulees=100", null);

        assertEquals(200, reponse.statusCode());
        assertTrue(reponse.body().contains("\"delaiCibleHeures\":4"));
    }

    @Test
    void modifierIncident_valide_retourne200() throws Exception {
        long id = creerIncident();

        HttpResponse<String> reponse = envoyer("PUT", "/api/incidents/" + id,
                "{\"description\":\"Clavier cassé\",\"priorite\":\"BASSE\",\"posteId\":2}");

        assertEquals(200, reponse.statusCode());
        assertTrue(reponse.body().contains("Clavier cassé"));
    }

    @Test
    void modifierIncident_posteInexistant_retourne404() throws Exception {
        long id = creerIncident();

        HttpResponse<String> reponse = envoyer("PUT", "/api/incidents/" + id,
            "{\"description\":\"Clavier cassé\",\"priorite\":\"BASSE\",\"posteId\":999999}");

        assertEquals(404, reponse.statusCode());
    }

    @Test
    void modifierIncident_inexistant_retourne404() throws Exception {
        HttpResponse<String> reponse = envoyer("PUT", "/api/incidents/999999",
                "{\"description\":\"Clavier cassé\",\"priorite\":\"BASSE\",\"posteId\":1}");

        assertEquals(404, reponse.statusCode());
    }

    @Test
    void ajouterCommentaire_retourne201_puisLeListe() throws Exception {
        long id = creerIncident();

        HttpResponse<String> ajout = envoyer("POST", "/api/incidents/" + id + "/commentaires",
                "{\"auteur\":\"Alex\",\"contenu\":\"Câble remplacé\"}");
        HttpResponse<String> liste = envoyer("GET", "/api/incidents/" + id + "/commentaires", null);

        assertEquals(201, ajout.statusCode());
        assertEquals(200, liste.statusCode());
        assertTrue(liste.body().contains("Câble remplacé"));
        assertTrue(liste.body().contains("Alex"));
    }

    @Test
    void ajouterCommentaire_incidentInexistant_retourne404() throws Exception {
        HttpResponse<String> reponse = envoyer("POST", "/api/incidents/999999/commentaires",
                "{\"auteur\":\"Will\",\"contenu\":\"Texte\"}");

        assertEquals(404, reponse.statusCode());
    }

    @Test
    void listerCommentaires_incidentInexistant_retourne404() throws Exception {
        assertEquals(404, envoyer("GET", "/api/incidents/999999/commentaires", null).statusCode());
    }

    @Test
    void ajouterCommentaire_auteurVide_retourne400() throws Exception {
        long id = creerIncident();

        HttpResponse<String> reponse = envoyer("POST", "/api/incidents/" + id + "/commentaires",
            "{\"auteur\":\"  \",\"contenu\":\"Texte\"}");

        assertEquals(400, reponse.statusCode());
    }

    @Test
    void ajouterCommentaire_contenuVide_retourne400() throws Exception {
        long id = creerIncident();

        HttpResponse<String> reponse = envoyer("POST", "/api/incidents/" + id + "/commentaires",
            "{\"auteur\":\"Angel\",\"contenu\":\"\"}");

        assertEquals(400, reponse.statusCode());
    }
}