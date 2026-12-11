package pl.put.poznan.transformer.rest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.put.poznan.transformer.logic.model.Scenario;
import pl.put.poznan.transformer.logic.visitor.KeywordStepCountVisitor;
import pl.put.poznan.transformer.logic.visitor.NumberingVisitor;
import pl.put.poznan.transformer.logic.visitor.StepCountVisitor;

/**
 * REST API do analizy scenariuszy.
 * <p>
 * Przyjmuje scenariusz w formacie JSON, uruchamia wszystkie zaimplementowane
 * wizytatory i zwraca wyniki w formacie JSON.
 * </p>
 */
@RestController
@RequestMapping("/api/scenario")
public class ScenarioController {

    private static final Logger logger = LoggerFactory.getLogger(ScenarioController.class);

    /**
     * Analizuje scenariusz: zlicza wszystkie kroki, zlicza kroki ze słowami
     * kluczowymi i generuje ponumerowany scenariusz.
     *
     * @param scenario scenariusz przesłany w treści żądania
     * @return wynik analizy scenariusza
     */
    @PostMapping("/analyze")
    public AnalysisResult analyze(@RequestBody Scenario scenario) {
        logger.info("Otrzymano żądanie analizy scenariusza: title={}", scenario.getTitle());
        logger.debug("Szczegóły żądania: actors={}, systemActor={}, topLevelSteps={}",
                scenario.getActors(), scenario.getSystemActor(), scenario.getSteps().size());

        StepCountVisitor stepCountVisitor = new StepCountVisitor();
        KeywordStepCountVisitor keywordStepCountVisitor = new KeywordStepCountVisitor();
        NumberingVisitor numberingVisitor = new NumberingVisitor();

        scenario.accept(stepCountVisitor);
        scenario.accept(keywordStepCountVisitor);
        scenario.accept(numberingVisitor);

        AnalysisResult result = new AnalysisResult(
                stepCountVisitor.getCount(),
                keywordStepCountVisitor.getCount(),
                numberingVisitor.getNumberedScenario());

        logger.info("Zakończono analizę scenariusza: stepCount={}, keywordStepCount={}",
                result.getStepCount(), result.getKeywordStepCount());
        logger.debug("Ponumerowany scenariusz:\n{}", result.getNumberedScenario());

        return result;
    }
}
