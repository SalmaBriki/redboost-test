package tn.redboost.revenue;

/** Résultat du calcul de l'évolution départ → fin pour un entrepreneur. */
public enum EvolutionStatus {
    /** Évolution calculée normalement. */
    COMPUTED,
    /** Mesure de fin manquante : calcul impossible. */
    END_MISSING,
    /** Départ à 0 : pourcentage non défini (division par zéro). */
    START_ZERO,
    /** Mesure de départ manquante : calcul impossible. */
    START_MISSING
}
