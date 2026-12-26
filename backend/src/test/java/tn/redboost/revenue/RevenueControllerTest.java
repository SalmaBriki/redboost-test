package tn.redboost.revenue;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class RevenueControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void renvoieLesSixEntrepreneursEtLeGroupe() throws Exception {
        mockMvc.perform(get("/api/entrepreneurs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.entrepreneurs.length()").value(6))
                .andExpect(jsonPath("$.entrepreneurs[0].id").value("E1"))
                .andExpect(jsonPath("$.entrepreneurs[0].evolutionPercent").value(116.67))
                .andExpect(jsonPath("$.entrepreneurs[1].evolutionPercent").doesNotExist())
                .andExpect(jsonPath("$.group.evolutionPercent").value(305.26));
    }
}
