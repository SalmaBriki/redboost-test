package tn.redboost.revenue;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.List;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Repository;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

/** Lit les données de l'énoncé dans {@code data/entrepreneurs.json} (pas de base de données pour ce test). */
@Repository
public class EntrepreneurRepository {

    private static final String DATA_FILE = "data/entrepreneurs.json";

    private final ObjectMapper objectMapper;

    public EntrepreneurRepository(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public List<EntrepreneurInput> findAll() {
        try (InputStream in = new ClassPathResource(DATA_FILE).getInputStream()) {
            return objectMapper.readValue(in, new TypeReference<List<EntrepreneurInput>>() { });
        } catch (IOException e) {
            throw new UncheckedIOException("Impossible de lire " + DATA_FILE, e);
        }
    }
}
