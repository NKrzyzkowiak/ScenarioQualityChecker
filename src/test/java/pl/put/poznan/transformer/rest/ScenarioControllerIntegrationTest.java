package pl.put.poznan.transformer.rest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import pl.put.poznan.transformer.app.TextTransformerApplication;

import java.nio.charset.StandardCharsets;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Testy integracyjne endpointu REST do analizy scenariuszy.
 * <p>
 * Uruchamiają pełny kontekst aplikacji i wysyłają żądania przez MockMvc,
 * sprawdzając poprawną odpowiedź JSON, pusty scenariusz oraz błędny JSON.
 * </p>
 */
@SpringBootTest(classes = TextTransformerApplication.class)
@AutoConfigureMockMvc
class ScenarioControllerIntegrationTest {

    private static final String ENDPOINT = "/api/scenario/analyze";

    /**
     * Poprawny scenariusz: jeden zwykły krok, jeden krok IF i dwa podkroki.
     * Pierwszy krok zawiera polskie znaki, żeby sprawdzić kodowanie UTF-8.
     */
    private static final String VALID_SCENARIO_JSON = "{"
            + "\"title\":\"Dodanie książki\","
            + "\"actors\":[\"Bibliotekarz\"],"
            + "\"systemActor\":\"System\","
            + "\"steps\":["
            + "{\"text\":\"Krok pierwszy: zażółć gęślą jaźń\"},"
            + "{\"text\":\"IF: warunek\",\"subSteps\":["
            + "{\"text\":\"Podkrok pierwszy\"},"
            + "{\"text\":\"Podkrok drugi\"}"
            + "]}"
            + "]}";

    @Autowired
    private MockMvc mockMvc;

    // Poprawne żądanie zwraca liczbę kroków, liczbę kroków ze słowem kluczowym
    // i ponumerowany scenariusz.
    @Test
    void correctRequestReturnsAnalysis() throws Exception {
        mockMvc.perform(post(ENDPOINT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .characterEncoding(StandardCharsets.UTF_8.name())
                        .content(VALID_SCENARIO_JSON.getBytes(StandardCharsets.UTF_8)))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.stepCount").value(4))
                .andExpect(jsonPath("$.keywordStepCount").value(1))
                .andExpect(jsonPath("$.numberedScenario").value(
                        "1. Krok pierwszy: zażółć gęślą jaźń\n"
                                + "2. IF: warunek\n"
                                + "2.1. Podkrok pierwszy\n"
                                + "2.2. Podkrok drugi"));
    }

    // Pusty scenariusz jest poprawny: model domyślnie daje pustą listę kroków,
    // więc wszystkie wyniki są zerowe, a numeracja jest pusta.
    @Test
    void emptyScenarioReturnsZeros() throws Exception {
        mockMvc.perform(post(ENDPOINT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .characterEncoding(StandardCharsets.UTF_8.name())
                        .content("{\"steps\":[]}".getBytes(StandardCharsets.UTF_8)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stepCount").value(0))
                .andExpect(jsonPath("$.keywordStepCount").value(0))
                .andExpect(jsonPath("$.numberedScenario").value(""));
    }

    // Niepełny JSON nie może zostać odczytany jako scenariusz, więc Spring
    // odpowiada standardowym błędem 400.
    @Test
    void invalidJsonReturnsBadRequest() throws Exception {
        mockMvc.perform(post(ENDPOINT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .characterEncoding(StandardCharsets.UTF_8.name())
                        .content("{\"steps\":[".getBytes(StandardCharsets.UTF_8)))
                .andExpect(status().isBadRequest());
    }
}
