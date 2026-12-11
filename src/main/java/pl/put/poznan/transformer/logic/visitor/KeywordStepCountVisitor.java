package pl.put.poznan.transformer.logic.visitor;

import pl.put.poznan.transformer.logic.model.Keywords;
import pl.put.poznan.transformer.logic.model.Scenario;
import pl.put.poznan.transformer.logic.model.Step;

/**
 * Counts the steps of a scenario that start with a keyword ({@code IF},
 * {@code ELSE} or {@code FOR EACH}), at every depth.
 * <p>
 * Whether a step starts with a keyword is decided by
 * {@link Keywords#isKeywordStep(String)}. A step with {@code null} text is not
 * a keyword step, but its sub-steps are still visited. A scenario with no
 * steps gives 0, and a {@code null} entry in a list of steps or sub-steps is
 * skipped, so no exception is thrown for incomplete input.
 * </p>
 * <pre>
 * KeywordStepCountVisitor counter = new KeywordStepCountVisitor();
 * scenario.accept(counter);
 * int keywordSteps = counter.getCount();
 * </pre>
 */
public class KeywordStepCountVisitor implements ScenarioVisitor {

    /** Number of keyword steps counted so far. */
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
     * Counts this step when it starts with a keyword, then visits all of its
     * sub-steps.
     *
     * @param step the step to check
     */
    @Override
    public void visit(Step step) {
        if (Keywords.isKeywordStep(step.getText())) {
            count++;
        }
        for (Step subStep : step.getSubSteps()) {
            if (subStep != null) {
                subStep.accept(this);
            }
        }
    }

    /**
     * Returns the number of keyword steps counted.
     *
     * @return number of keyword steps at all depths, 0 when there are none
     */
    public int getCount() {
        return count;
    }
}
