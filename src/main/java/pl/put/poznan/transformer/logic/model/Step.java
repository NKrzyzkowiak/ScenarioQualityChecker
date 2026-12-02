package pl.put.poznan.transformer.logic.model;

import pl.put.poznan.transformer.logic.visitor.ScenarioVisitor;

import java.util.ArrayList;
import java.util.List;

/**
 * One step of a {@link Scenario}.
 * <p>
 * A step has its text, for example {@code "IF: Bibliotekarz pragnie dodać egzemplarze książki"},
 * and an ordered list of sub-steps. Sub-steps are steps too, so steps can be
 * nested to any depth. A step with no sub-steps has an empty list, never
 * {@code null}.
 * </p>
 */
public class Step {

    /** Text of the step, possibly starting with a keyword such as IF, ELSE or FOR EACH. May be {@code null}. */
    private String text;

    /** Sub-steps of this step, in order. Empty when there are none, never {@code null}. */
    private List<Step> subSteps = new ArrayList<>();

    /**
     * Creates an empty step with no text and no sub-steps.
     * Needed by Jackson when reading a step from JSON.
     */
    public Step() {
    }

    /**
     * Creates a step with no sub-steps.
     *
     * @param text text of the step
     */
    public Step(String text) {
        this.text = text;
    }

    /**
     * Creates a step with sub-steps.
     *
     * @param text     text of the step
     * @param subSteps sub-steps in order; {@code null} means none
     */
    public Step(String text, List<Step> subSteps) {
        this.text = text;
        setSubSteps(subSteps);
    }

    /**
     * Lets a visitor process this step (Visitor design pattern).
     * <p>
     * Only {@link ScenarioVisitor#visit(Step)} is called here. Sub-steps are not
     * visited automatically: the visitor calls {@code accept} on each of
     * {@link #getSubSteps()} when it wants to go deeper.
     * </p>
     *
     * @param visitor the visitor to run on this step
     */
    public void accept(ScenarioVisitor visitor) {
        visitor.visit(this);
    }

    /**
     * Tells whether this step has any sub-steps.
     *
     * @return {@code true} when the sub-step list is not empty
     */
    public boolean hasSubSteps() {
        return !subSteps.isEmpty();
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public List<Step> getSubSteps() {
        return subSteps;
    }

    /**
     * Sets the sub-steps. A {@code null} list is stored as an empty list.
     *
     * @param subSteps sub-steps in order
     */
    public void setSubSteps(List<Step> subSteps) {
        this.subSteps = subSteps == null ? new ArrayList<>() : subSteps;
    }
}
