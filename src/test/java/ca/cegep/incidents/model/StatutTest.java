package ca.cegep.incidents.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StatutTest {

    @Test
    void cheminNormal_estPermis() {
        assertTrue(Statut.OUVERT.peutPasserA(Statut.ASSIGNE));
        assertTrue(Statut.ASSIGNE.peutPasserA(Statut.EN_COURS));
        assertTrue(Statut.EN_COURS.peutPasserA(Statut.RESOLU));
        assertTrue(Statut.RESOLU.peutPasserA(Statut.FERME));
    }

    @Test
    void resolu_peutEtreRouvertEnCours() {
        assertTrue(Statut.RESOLU.peutPasserA(Statut.EN_COURS));
    }

    @Test
    void sautsEtRetoursEnArriere_sontInterdits() {
        assertFalse(Statut.OUVERT.peutPasserA(Statut.RESOLU));
        assertFalse(Statut.EN_COURS.peutPasserA(Statut.OUVERT));
        assertFalse(Statut.OUVERT.peutPasserA(Statut.OUVERT));
    }

    @Test
    void ferme_nAAucuneTransition() {
        assertEquals(0, Statut.FERME.transitionsPossibles().size());
    }

    @Test
    void estActif_fauxSeulementPourResoluEtFerme() {
        assertTrue(Statut.OUVERT.estActif());
        assertTrue(Statut.EN_COURS.estActif());
        assertFalse(Statut.RESOLU.estActif());
        assertFalse(Statut.FERME.estActif());
    }
}
