package tn.redboost.revenue;

import java.math.BigDecimal;
import java.util.List;

/**
 * Résultat par entrepreneur.
 *
 * @param evolutionPercent   évolution départ → fin en % (null si non calculable)
 * @param evolutionAbsolute  écart départ → fin en TND (null si fin ou départ manquant)
 * @param provisionalPercent évolution départ → mi-parcours, uniquement quand la fin est manquante
 * @param atypical           évolution dépassant le seuil d'alerte
 * @param inGroup            pris en compte dans le calcul du groupe
 * @param warnings           remarques à afficher (données manquantes, atypiques, etc.)
 */
public record EntrepreneurResult(
        String id,
        BigDecimal start,
        BigDecimal mid,
        BigDecimal end,
        BigDecimal evolutionPercent,
        BigDecimal evolutionAbsolute,
        BigDecimal provisionalPercent,
        EvolutionStatus status,
        boolean atypical,
        boolean inGroup,
        List<String> warnings) {
}
