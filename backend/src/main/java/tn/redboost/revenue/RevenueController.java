package tn.redboost.revenue;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class RevenueController {

    private final EntrepreneurRepository repository;
    private final RevenueCalculator calculator;

    public RevenueController(EntrepreneurRepository repository, RevenueCalculator calculator) {
        this.repository = repository;
        this.calculator = calculator;
    }

    /** Liste des entrepreneurs, évolution de chacun et évolution du groupe. */
    @GetMapping("/entrepreneurs")
    public Report entrepreneurs() {
        return calculator.compute(repository.findAll());
    }
}
