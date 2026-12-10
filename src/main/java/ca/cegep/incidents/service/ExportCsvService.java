package ca.cegep.incidents.service;

import ca.cegep.incidents.model.Incident;
import ca.cegep.incidents.repository.IncidentRepository;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.springframework.stereotype.Service;


@Service
public class ExportCsvService {

    private static final String ENTETE =
            "id,description,priorite,statut,posteId,dateSignalement,technicienAssigne";

    private final IncidentRepository incidentRepository;

    public ExportCsvService(IncidentRepository incidentRepository) {
        this.incidentRepository = incidentRepository;
    }

    public String genererCsv() {
        List<Incident> incidents = incidentRepository.findAll();
        StringBuilder sb = new StringBuilder();
        sb.append(ENTETE).append("\n");

        for (Incident incident : incidents) {
            sb.append(echapper(incident.getId())).append(",")
                    .append(echapper(incident.getDescription())).append(",")
                    .append(echapper(incident.getPriorite())).append(",")
                    .append(echapper(incident.getStatut())).append(",")
                    .append(echapper(incident.getPosteId())).append(",")
                    .append(echapper(incident.getDateSignalement())).append(",")
                    .append(echapper(incident.getTechnicienAssigne()))
                    .append("\n");
        }

        return sb.toString();
    }

    public byte[] genererCsvOctets() {
        return genererCsv().getBytes(StandardCharsets.UTF_8);
    }

    private String echapper(Object valeur) {
        if (valeur == null) {
            return "";
        }
        String texte = String.valueOf(valeur);
        String texteSecurise = neutraliserFormuleCsv(texte);
        if (texteSecurise.contains(",") || texteSecurise.contains("\"")
                || texteSecurise.contains("\n") || texteSecurise.contains("\r")) {
            return "\"" + texteSecurise.replace("\"", "\"\"") + "\"";
        }
        return texteSecurise;
    }

    private String neutraliserFormuleCsv(String texte) {
        if (!texte.isEmpty() && ("=+-@".indexOf(texte.charAt(0)) >= 0)) {
            return "'" + texte;
        }
        return texte;
    }
}