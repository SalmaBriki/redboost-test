package tn.redboost.revenue;

import java.math.BigDecimal;

/**
 * Données brutes d'un entrepreneur : chiffre d'affaires (en TND) aux trois étapes du programme.
 * Une valeur manquante est représentée par {@code null}.
 */
public record EntrepreneurInput(String id, BigDecimal start, BigDecimal mid, BigDecimal end) {
}
