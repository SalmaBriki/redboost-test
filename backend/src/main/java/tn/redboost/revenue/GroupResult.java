package tn.redboost.revenue;

import java.math.BigDecimal;
import java.util.List;

/**
 * Évolution de l'ensemble du groupe, calculée sur les entrepreneurs ayant un départ ET une fin.
 *
 * @param evolutionPercent                 évolution du groupe en % (somme des fins / somme des départs)
 * @param evolutionPercentWithoutAtypical  même calcul sans les valeurs atypiques
 */
public record GroupResult(
        BigDecimal totalStart,
        BigDecimal totalEnd,
        BigDecimal evolutionPercent,
        BigDecimal evolutionPercentWithoutAtypical,
        List<String> includedIds,
        List<String> excludedIds,
        List<String> atypicalIds) {
}
