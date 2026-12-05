package pl.put.poznan.transformer.logic.visitor;

import pl.put.poznan.transformer.logic.model.Scenario;
import pl.put.poznan.transformer.logic.model.Step;

/**
 * Counts all steps of a scenario at every depth: the top-level steps and all
 * of their direct and indirect sub-steps.
 * <p>
 * A scenario with no steps gives 0. A {@code null} entry in a list of steps or
 * sub-steps is skipped, so no exception is thrown for incomplete input.
 * </p>
 * <pre>
 * StepCountVisitor counter = new StepCountVisitor();
 * scenario.accept(counter);
 * int steps = counter.getCount();
 * </pre>
 */
public class StepCountVisitor implements ScenarioVisitor {

    /** Number of steps counted so far. */
    private int count;

    /**
     * Starts counting a scenario from 0 and visits all its top-level steps.
     * The same visitor can therefore be reused for another scenario.
     *
     * @param scenario the scenario to count
     */
    @Override
    public void visit(Scenario scenario) {
        count = 0;
        for (Step step : scenario.getSteps()) {
            if (step != null) {
                step.accept(this);
            }
        }
    }

    /**
     * Counts this step and visits all of its sub-steps.
     *
     * @param step the step to count
     */
    @Override
    public void visit(Step step) {
        count++;
        for (Step subStep : step.getSubSteps()) {
            if (subStep != null) {
                subStep.accept(this);
            }
        }
    }

    /**
     * Returns the number of steps counted.
     *
     * @return number of steps at all depths, 0 for a scenario with no steps
     */
    public int getCount() {
        return count;
    }
}
