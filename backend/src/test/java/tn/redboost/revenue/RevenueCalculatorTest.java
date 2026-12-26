package tn.redboost.revenue;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RevenueCalculatorTest {

    private Report report;

    @BeforeEach
    void setUp() {
        RevenueCalculator calculator = new RevenueCalculator(new BigDecimal("500"));
        report = calculator.compute(List.of(
                input("E1", "1200", "1800", "2600"),
                input("E2", "800", "800", null),
                input("E3", "0", "500", "1500"),
                input("E4", "3000", null, "3600"),
                input("E5", "500", "450", "400"),
                input("E6", "1000", "1500", "15000")));
    }

    @Test
    void calculeLEvolutionNormale() {
        EntrepreneurResult e1 = find("E1");
        assertThat(e1.status()).isEqualTo(EvolutionStatus.COMPUTED);
        assertThat(e1.evolutionPercent()).isEqualByComparingTo("116.67");
        assertThat(e1.atypical()).isFalse();
    }

    @Test
    void neCalculePasLEvolutionSiLaFinEstManquante() {
        EntrepreneurResult e2 = find("E2");
        assertThat(e2.status()).isEqualTo(EvolutionStatus.END_MISSING);
        assertThat(e2.evolutionPercent()).isNull();
        assertThat(e2.provisionalPercent()).isEqualByComparingTo("0");
        assertThat(e2.inGroup()).isFalse();
    }

    @Test
    void gereLeDepartAZeroSansDivisionParZero() {
        EntrepreneurResult e3 = find("E3");
        assertThat(e3.status()).isEqualTo(EvolutionStatus.START_ZERO);
        assertThat(e3.evolutionPercent()).isNull();
        assertThat(e3.evolutionAbsolute()).isEqualByComparingTo("1500");
        assertThat(e3.inGroup()).isTrue();
    }

    @Test
    void laMesureDeMiParcoursManquanteNeBloquePasLeCalcul() {
        EntrepreneurResult e4 = find("E4");
        assertThat(e4.evolutionPercent()).isEqualByComparingTo("20");
        assertThat(e4.warnings()).anyMatch(w -> w.contains("mi-parcours manquante"));
    }

    @Test
    void gereUneBaisse() {
        assertThat(find("E5").evolutionPercent()).isEqualByComparingTo("-20");
    }

    @Test
    void signaleLaValeurAtypique() {
        EntrepreneurResult e6 = find("E6");
        assertThat(e6.evolutionPercent()).isEqualByComparingTo("1400");
        assertThat(e6.atypical()).isTrue();
    }

    @Test
    void calculeLEvolutionDuGroupe() {
        GroupResult group = report.group();
        assertThat(group.includedIds()).containsExactly("E1", "E3", "E4", "E5", "E6");
        assertThat(group.excludedIds()).containsExactly("E2");
        assertThat(group.totalStart()).isEqualByComparingTo("5700");
        assertThat(group.totalEnd()).isEqualByComparingTo("23100");
        assertThat(group.evolutionPercent()).isEqualByComparingTo("305.26");
        assertThat(group.evolutionPercentWithoutAtypical()).isEqualByComparingTo("72.34");
        assertThat(group.atypicalIds()).containsExactly("E6");
    }

    private EntrepreneurResult find(String id) {
        return report.entrepreneurs().stream().filter(e -> e.id().equals(id)).findFirst().orElseThrow();
    }

    private static EntrepreneurInput input(String id, String start, String mid, String end) {
        return new EntrepreneurInput(id, toBd(start), toBd(mid), toBd(end));
    }

    private static BigDecimal toBd(String value) {
        return value == null ? null : new BigDecimal(value);
    }
}
