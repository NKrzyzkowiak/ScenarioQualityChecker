package pl.put.poznan.transformer.logic.model;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import pl.put.poznan.transformer.logic.visitor.ScenarioVisitor;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ScenarioModelTest {

    /** Records the order of visits and walks the tree like a real visitor. */
    private static class RecordingVisitor implements ScenarioVisitor {
        final List<String> visited = new ArrayList<>();

        @Override
        public void visit(Scenario scenario) {
            visited.add("scenario:" + scenario.getTitle());
            for (Step step : scenario.getSteps()) {
                step.accept(this);
            }
        }

        @Override
        public void visit(Step step) {
            visited.add(step.getText());
            for (Step sub : step.getSubSteps()) {
                sub.accept(this);
            }
        }
    }

    @Test
    void acceptDispatchesToVisitorInDepthFirstOrder() {
        Scenario scenario = new Scenario("T", Arrays.asList("A"), "System", Arrays.asList(
                new Step("1"),
                new Step("2", Arrays.asList(new Step("2.1", Arrays.asList(new Step("2.1.1"))))),
                new Step("3")));

        RecordingVisitor visitor = new RecordingVisitor();
        scenario.accept(visitor);

        assertEquals(Arrays.asList("scenario:T", "1", "2", "2.1", "2.1.1", "3"), visitor.visited);
    }

    @Test
    void nullListsBecomeEmpty() {
        Scenario scenario = new Scenario("T", null, null, null);
        Step step = new Step("x", null);
        step.setSubSteps(null);

        assertTrue(scenario.getActors().isEmpty());
        assertTrue(scenario.getSteps().isEmpty());
        assertTrue(step.getSubSteps().isEmpty());
        assertFalse(step.hasSubSteps());
        assertTrue(new Step("y").getSubSteps().isEmpty());
    }

    @Test
    void readsFromJsonIncludingMissingAndNullLists() throws Exception {
        String json = "{\"title\":\"Dodanie książki\",\"actors\":[\"Bibliotekarz\"],\"systemActor\":\"System\","
                + "\"steps\":[{\"text\":\"a\"},{\"text\":\"IF: b\",\"subSteps\":[{\"text\":\"c\",\"subSteps\":null}]}]}";

        Scenario scenario = new ObjectMapper().readValue(json, Scenario.class);

        assertEquals("Dodanie książki", scenario.getTitle());
        assertEquals(Arrays.asList("Bibliotekarz"), scenario.getActors());
        assertEquals("System", scenario.getSystemActor());
        assertEquals(2, scenario.getSteps().size());
        assertTrue(scenario.getSteps().get(0).getSubSteps().isEmpty());
        Step ifStep = scenario.getSteps().get(1);
        assertTrue(ifStep.hasSubSteps());
        assertEquals("c", ifStep.getSubSteps().get(0).getText());
        assertTrue(ifStep.getSubSteps().get(0).getSubSteps().isEmpty());
    }

    @Test
    void emptyJsonGivesEmptyScenario() throws Exception {
        Scenario scenario = new ObjectMapper().readValue("{}", Scenario.class);
        assertTrue(scenario.getSteps().isEmpty());
        assertTrue(scenario.getActors().isEmpty());
    }
}
