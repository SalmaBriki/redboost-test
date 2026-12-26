package tn.redboost.revenue;

import java.math.BigDecimal;
import java.util.List;

/** Réponse complète de l'API. */
public record Report(
        List<EntrepreneurResult> entrepreneurs,
        GroupResult group,
        BigDecimal atypicalThresholdPercent) {
}
