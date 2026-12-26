package tn.redboost.revenue;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class AppConfig implements WebMvcConfigurer {

    @Value("${cors.allowed-origin}")
    private String allowedOrigin;

    /** Le calculateur est une classe simple (sans Spring) : on la déclare comme bean ici. */
    @Bean
    RevenueCalculator revenueCalculator(
            @Value("${revenue.atypical-threshold-percent}") BigDecimal threshold) {
        return new RevenueCalculator(threshold);
    }

    /** CORS : seule l'application Angular est autorisée à appeler l'API (lecture seule). */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins(allowedOrigin)
                .allowedMethods("GET");
    }
}
