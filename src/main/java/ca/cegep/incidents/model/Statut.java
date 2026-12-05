package ca.cegep.incidents.model;

import java.util.EnumSet;
import java.util.Set;

/**
 * Statut d'un incident et machine à états :
 * OUVERT → ASSIGNE → EN_COURS → RESOLU → FERME.
 *
 * <p>Seule exception : un incident RESOLU peut revenir EN_COURS (problème revenu après la
 * réparation). Un incident FERME est définitif : aucune transition n'en sort.
 *
 * <p>Réusinage (smell « Primitive Obsession ») : le statut était une {@code String} libre, ce qui
 * acceptait n'importe quelle valeur (ex. « FINI ») et dispersait les règles de transition.
 */
public enum Statut {

    OUVERT,
    ASSIGNE,
    EN_COURS,
    RESOLU,
    FERME;

    /** Statuts vers lesquels on peut passer à partir de celui-ci. */
    public Set<Statut> transitionsPossibles() {
        return switch (this) {
            case OUVERT -> EnumSet.of(ASSIGNE);
            case ASSIGNE -> EnumSet.of(EN_COURS);
            case EN_COURS -> EnumSet.of(RESOLU);
            case RESOLU -> EnumSet.of(FERME, EN_COURS);
            case FERME -> EnumSet.noneOf(Statut.class);
        };
    }

    public boolean peutPasserA(Statut cible) {
        return transitionsPossibles().contains(cible);
    }

    /** Un incident est « actif » tant qu'il n'est ni résolu ni fermé. */
    public boolean estActif() {
        return this != RESOLU && this != FERME;
    }
}
