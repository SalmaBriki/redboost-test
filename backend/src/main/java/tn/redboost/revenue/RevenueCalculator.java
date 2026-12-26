package tn.redboost.revenue;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Calcul de l'évolution du chiffre d'affaires.
 * Classe volontairement sans dépendance Spring : elle se teste avec un simple {@code new}.
 *
 * <p>Règles :
 * <ul>
 *   <li>évolution % = (fin − départ) / départ × 100, arrondie à 2 décimales (HALF_UP) ;</li>
 *   <li>départ ou fin manquant → pas de pourcentage, une remarque explique pourquoi ;</li>
 *   <li>départ = 0 → pourcentage non défini, on affiche l'écart en TND ;</li>
 *   <li>groupe : (Σ fins − Σ départs) / Σ départs, sur les entrepreneurs ayant un départ et une fin.</li>
 * </ul>
 */
public class RevenueCalculator {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private final BigDecimal atypicalThresholdPercent;

    public RevenueCalculator(BigDecimal atypicalThresholdPercent) {
        this.atypicalThresholdPercent = atypicalThresholdPercent;
    }

    public Report compute(List<EntrepreneurInput> inputs) {
        List<EntrepreneurResult> results = inputs.stream().map(this::computeOne).toList();
        return new Report(results, computeGroup(results), atypicalThresholdPercent);
    }

    private EntrepreneurResult computeOne(EntrepreneurInput in) {
        List<String> warnings = new ArrayList<>();
        BigDecimal percent = null;
        BigDecimal absolute = null;
        BigDecimal provisional = null;
        boolean atypical = false;
        EvolutionStatus status;

        if (in.start() == null) {
            status = EvolutionStatus.START_MISSING;
            warnings.add("Mesure de départ manquante : évolution impossible à calculer.");
        } else if (in.end() == null) {
            status = EvolutionStatus.END_MISSING;
            warnings.add("Mesure de fin manquante : évolution départ → fin non calculable.");
            if (in.mid() != null && in.start().signum() > 0) {
                provisional = percent(in.start(), in.mid());
                warnings.add("Évolution provisoire départ → mi-parcours : " + fr(provisional)
                        + " % (à ne pas confondre avec l'évolution finale).");
            }
        } else if (in.start().signum() == 0) {
            status = EvolutionStatus.START_ZERO;
            absolute = in.end().subtract(in.start());
            warnings.add("Chiffre d'affaires de départ nul : pourcentage non défini (division par zéro). "
                    + "Écart en valeur absolue : " + plain(absolute) + " TND.");
        } else {
            status = EvolutionStatus.COMPUTED;
            percent = percent(in.start(), in.end());
            absolute = in.end().subtract(in.start());
            if (percent.abs().compareTo(atypicalThresholdPercent) >= 0) {
                atypical = true;
                String ratio = "";
                if (in.mid() != null && in.mid().signum() > 0) {
                    ratio = " La valeur de fin est "
                            + plain(in.end().divide(in.mid(), 1, RoundingMode.HALF_UP))
                            + " fois celle de mi-parcours.";
                }
                warnings.add("Évolution atypique (" + fr(percent) + " %) : possible erreur de saisie, "
                        + "à vérifier auprès de l'entrepreneur." + ratio);
            }
        }

        if (in.mid() == null) {
            boolean noEffect = status == EvolutionStatus.COMPUTED || status == EvolutionStatus.START_ZERO;
            warnings.add("Mesure de mi-parcours manquante"
                    + (noEffect ? " (sans effet sur le calcul départ → fin)." : "."));
        }

        boolean inGroup = status == EvolutionStatus.COMPUTED || status == EvolutionStatus.START_ZERO;
        return new EntrepreneurResult(in.id(), in.start(), in.mid(), in.end(),
                percent, absolute, provisional, status, atypical, inGroup, List.copyOf(warnings));
    }

    private GroupResult computeGroup(List<EntrepreneurResult> results) {
        List<EntrepreneurResult> included = results.stream().filter(EntrepreneurResult::inGroup).toList();
        List<EntrepreneurResult> core = included.stream().filter(r -> !r.atypical()).toList();

        BigDecimal sumStart = sum(included, true);
        BigDecimal sumEnd = sum(included, false);

        return new GroupResult(
                sumStart,
                sumEnd,
                percentOrNull(sumStart, sumEnd),
                percentOrNull(sum(core, true), sum(core, false)),
                included.stream().map(EntrepreneurResult::id).toList(),
                results.stream().filter(r -> !r.inGroup()).map(EntrepreneurResult::id).toList(),
                results.stream().filter(EntrepreneurResult::atypical).map(EntrepreneurResult::id).toList());
    }

    private static BigDecimal sum(List<EntrepreneurResult> list, boolean start) {
        return list.stream()
                .map(r -> start ? r.start() : r.end())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static BigDecimal percentOrNull(BigDecimal from, BigDecimal to) {
        return from.signum() == 0 ? null : percent(from, to);
    }

    static BigDecimal percent(BigDecimal from, BigDecimal to) {
        return to.subtract(from).multiply(HUNDRED).divide(from, 2, RoundingMode.HALF_UP);
    }

    private static String fr(BigDecimal value) {
        return String.format(Locale.FRANCE, "%.2f", value);
    }

    private static String plain(BigDecimal value) {
        return value.stripTrailingZeros().toPlainString();
    }
}
