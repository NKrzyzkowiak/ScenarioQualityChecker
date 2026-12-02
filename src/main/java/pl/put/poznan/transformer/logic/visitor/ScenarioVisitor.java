package pl.put.poznan.transformer.logic.visitor;

import pl.put.poznan.transformer.logic.model.Scenario;
import pl.put.poznan.transformer.logic.model.Step;

/**
 * An operation run over a {@link Scenario} and its {@link Step steps}
 * (Visitor design pattern).
 * <p>
 * Every feature of the checker, such as counting steps, counting keyword
 * steps or numbering the scenario, is one implementation of this interface.
 * New features can be added without changing the model classes.
 * </p>
 * <p>
 * The visitor walks the tree itself: {@link Scenario#accept(ScenarioVisitor)}
 * and {@link Step#accept(ScenarioVisitor)} only call the matching
 * {@code visit} method, so an implementation calls {@code accept} on the
 * children it wants to visit. Each implementation exposes its result through
 * its own getter, such as {@code getCount()} or {@code getResult()}.
 * </p>
 * <p>Typical use:</p>
 * <pre>
 * StepCountVisitor counter = new StepCountVisitor();
 * scenario.accept(counter);
 * int steps = counter.getCount();
 * </pre>
 */
public interface ScenarioVisitor {

    /**
     * Visits a whole scenario. Implementations usually call
     * {@code accept(this)} on each of {@link Scenario#getSteps()}.
     *
     * @param scenario the scenario being visited, never {@code null}
     */
    void visit(Scenario scenario);

    /**
     * Visits one step. Implementations usually call {@code accept(this)} on
     * each of {@link Step#getSubSteps()} to reach deeper levels.
     *
     * @param step the step being visited, never {@code null}
     */
    void visit(Step step);
}
