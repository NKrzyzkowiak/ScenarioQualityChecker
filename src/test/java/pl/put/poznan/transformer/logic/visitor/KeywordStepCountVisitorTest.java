package pl.put.poznan.transformer.logic.visitor;

import org.junit.jupiter.api.Test;
import pl.put.poznan.transformer.logic.model.Scenario;
import pl.put.poznan.transformer.logic.model.Step;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;

class KeywordStepCountVisitorTest {

    private static int count(Scenario scenario) {
        KeywordStepCountVisitor counter = new KeywordStepCountVisitor();
        scenario.accept(counter);
        return counter.getCount();
    }

    @Test
    void readmeExampleHas2KeywordSteps() {
        assertEquals(2, count(ExampleScenarios.bookAdding()));
    }

    @Test
    void readmeExampleFromJsonHas2KeywordSteps() throws Exception {
        assertEquals(2, count(ExampleScenarios.fromJson(ExampleScenarios.BOOK_ADDING_JSON)));
    }

    @Test
    void scenarioWithoutKeywordsGivesZero() {
        Scenario scenario = new Scenario("T", null, null, Arrays.asList(
                new Step("Bibliotekarz wybiera opcję", Arrays.asList(new Step("System wyświetla formularz")))));
        assertEquals(0, count(scenario));
    }

    @Test
    void allKeywordsAreCountedAtEveryDepth() {
        Scenario scenario = new Scenario("T", null, null, Arrays.asList(
                new Step("IF: warunek", Arrays.asList(
                        new Step("FOR EACH element:", Arrays.asList(
                                new Step("IF inny warunek", Arrays.asList(new Step("zwykły krok"))),
                                new Step("ELSE:", Arrays.asList(new Step("inny krok"))))))),
                new Step("ELSE", Arrays.asList(new Step("for each pozycja")))));
        assertEquals(6, count(scenario));
    }

    @Test
    void keywordSubStepsUnderPlainStepAreCounted() {
        Scenario scenario = new Scenario("T", null, null, Arrays.asList(
                new Step("Zwykły krok", Arrays.asList(new Step("IF: zagnieżdżony")))));
        assertEquals(1, count(scenario));
    }

    @Test
    void wordsOnlyStartingLikeKeywordsAreNotCounted() {
        Scenario scenario = new Scenario("T", null, null, Arrays.asList(
                new Step("IFRAME pojawia się"),
                new Step("Elsewhere"),
                new Step("FOREACH bez spacji"),
                new Step("Bibliotekarz IF wybiera")));
        assertEquals(0, count(scenario));
    }

    // --- edge cases ---

    @Test
    void emptyScenarioGivesZero() {
        assertEquals(0, count(new Scenario()));
    }

    @Test
    void nullStepListGivesZero() {
        assertEquals(0, count(new Scenario("T", null, null, null)));
    }

    @Test
    void emptyJsonGivesZero() throws Exception {
        assertEquals(0, count(ExampleScenarios.fromJson("{}")));
    }

    @Test
    void stepWithNullTextIsSkippedButItsSubStepsAreVisited() {
        Scenario scenario = new Scenario("T", null, null, Arrays.asList(
                new Step(null, Arrays.asList(new Step("IF: x")))));
        assertEquals(1, count(scenario));
    }

    @Test
    void nullEntriesAndNullSubStepsAreSkipped() throws Exception {
        String json = "{\"steps\":[null,{\"text\":\"IF: a\",\"subSteps\":null},"
                + "{\"text\":\"b\",\"subSteps\":[null,{\"text\":\"ELSE\"}]}]}";
        assertEquals(2, count(ExampleScenarios.fromJson(json)));
    }

    @Test
    void visitorCanBeReusedForAnotherScenario() {
        KeywordStepCountVisitor counter = new KeywordStepCountVisitor();
        ExampleScenarios.bookAdding().accept(counter);
        assertEquals(2, counter.getCount());

        new Scenario("T", null, null, Arrays.asList(new Step("ELSE"))).accept(counter);
        assertEquals(1, counter.getCount());
    }
}
