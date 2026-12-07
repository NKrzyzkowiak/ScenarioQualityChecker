package pl.put.poznan.transformer.logic.visitor;

import org.junit.jupiter.api.Test;
import pl.put.poznan.transformer.logic.model.Scenario;
import pl.put.poznan.transformer.logic.model.Step;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StepCountVisitorTest {

    private static int count(Scenario scenario) {
        StepCountVisitor counter = new StepCountVisitor();
        scenario.accept(counter);
        return counter.getCount();
    }

    @Test
    void readmeExampleHas13Steps() {
        assertEquals(13, count(ExampleScenarios.bookAdding()));
    }

    @Test
    void readmeExampleFromJsonHas13Steps() throws Exception {
        assertEquals(13, count(ExampleScenarios.fromJson(ExampleScenarios.BOOK_ADDING_JSON)));
    }

    @Test
    void flatScenarioCountsEachStep() {
        Scenario scenario = new Scenario("T", null, null,
                Arrays.asList(new Step("a"), new Step("b"), new Step("c")));
        assertEquals(3, count(scenario));
    }

    @Test
    void deeplyNestedStepsAreAllCounted() {
        Step deepest = new Step("level 5");
        Step chain = deepest;
        for (int level = 4; level >= 1; level--) {
            chain = new Step("level " + level, Arrays.asList(chain));
        }
        Scenario scenario = new Scenario("T", null, null, Arrays.asList(chain, new Step("other")));
        assertEquals(6, count(scenario));
    }

    @Test
    void stepWithManySubStepsCountsItselfAndChildren() {
        Scenario scenario = new Scenario("T", null, null, Arrays.asList(
                new Step("parent", Arrays.asList(new Step("1"), new Step("2"), new Step("3")))));
        assertEquals(4, count(scenario));
    }

    // --- edge cases (#10) ---

    @Test
    void newScenarioGivesZero() {
        assertEquals(0, count(new Scenario()));
    }

    @Test
    void emptyStepListGivesZero() {
        assertEquals(0, count(new Scenario("T", null, null, new ArrayList<>())));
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
    void jsonWithNullAndMissingSubStepsCountsOnlyRealSteps() throws Exception {
        String json = "{\"steps\":[{\"text\":\"a\",\"subSteps\":null},{\"text\":\"b\"},"
                + "{\"text\":\"c\",\"subSteps\":[]}]}";
        assertEquals(3, count(ExampleScenarios.fromJson(json)));
    }

    @Test
    void nullEntriesInListsAreSkipped() throws Exception {
        String json = "{\"steps\":[null,{\"text\":\"a\",\"subSteps\":[null,{\"text\":\"b\"}]}]}";
        assertEquals(2, count(ExampleScenarios.fromJson(json)));
    }

    @Test
    void stepWithNullTextIsStillCounted() {
        Scenario scenario = new Scenario("T", null, null, Arrays.asList(new Step(null)));
        assertEquals(1, count(scenario));
    }

    @Test
    void visitorCanBeReusedForAnotherScenario() {
        StepCountVisitor counter = new StepCountVisitor();
        ExampleScenarios.bookAdding().accept(counter);
        assertEquals(13, counter.getCount());

        List<Step> steps = Arrays.asList(new Step("only"));
        new Scenario("T", null, null, steps).accept(counter);
        assertEquals(1, counter.getCount());
    }
}
