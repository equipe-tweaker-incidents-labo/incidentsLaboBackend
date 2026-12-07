package ca.cegep.incidents.model;

/**
 * Priorité d'un incident.
 *
 * <p>Réusinage (smells « Primitive Obsession » et « Magic Numbers ») : la priorité était une
 * {@code String} et le calcul du délai cible répétait trois fois la même structure
 * « facteur × heures, plafonné » avec des nombres codés en dur. Chaque priorité porte maintenant
 * ses propres paramètres nommés, et le calcul n'est écrit qu'une seule fois.
 */
public enum Priorite {

    HAUTE(2, 1, 4),
    MOYENNE(1, 1, 24),
    BASSE(1, 2, 72);

    /** Le délai est multiplié par ce facteur... */
    private final int multiplicateur;
    /** ...puis divisé par ce diviseur (division entière, comme dans le code d'origine)... */
    private final int diviseur;
    /** ...et ne dépasse jamais ce plafond, en heures. */
    private final int plafondHeures;

    Priorite(int multiplicateur, int diviseur, int plafondHeures) {
        this.multiplicateur = multiplicateur;
        this.diviseur = diviseur;
        this.plafondHeures = plafondHeures;
    }

    /**
     * Délai cible de résolution, en heures, pour un incident ouvert depuis {@code heuresEcoulees}.
     * Retourne 0 si aucune heure ne s'est écoulée (comportement d'origine préservé).
     */
    public int delaiCibleHeures(int heuresEcoulees) {
        if (heuresEcoulees <= 0) {
            return 0;
        }
        int delai = heuresEcoulees * multiplicateur / diviseur;
        return Math.min(delai, plafondHeures);
    }

    public int getPlafondHeures() {
        return plafondHeures;
    }
}
