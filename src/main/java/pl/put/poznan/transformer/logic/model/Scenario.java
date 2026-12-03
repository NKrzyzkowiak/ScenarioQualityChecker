package pl.put.poznan.transformer.logic.model;

import pl.put.poznan.transformer.logic.visitor.ScenarioVisitor;

import java.util.ArrayList;
import java.util.List;

/**
 * A functional requirement written as a scenario.
 * <p>
 * A scenario has a title, a list of actors, one system actor and an ordered
 * list of top-level {@link Step steps}. Each step can hold its own sub-steps,
 * so the whole scenario is a tree. The class is a plain Java bean, so Spring
 * (Jackson) can build it directly from the JSON body of a REST request:
 * </p>
 * <pre>
 * {"title": "Dodanie książki", "actors": ["Bibliotekarz"], "systemActor": "System",
 *  "steps": [{"text": "Bibliotekarz wybiera opcję...", "subSteps": []}]}
 * </pre>
 * <p>
 * Analyses of a scenario are written as {@link ScenarioVisitor visitors}: call
 * {@link #accept(ScenarioVisitor)} and then read the result from the visitor.
 * </p>
 */
public class Scenario {

    /** Title of the scenario, for example "Dodanie książki". May be {@code null}. */
    private String title;

    /** Names of the external actors taking part in the scenario. Never {@code null}. */
    private List<String> actors = new ArrayList<>();

    /** Name of the system actor, the system being described. May be {@code null}. */
    private String systemActor;

    /** Top-level steps of the scenario, in order. Never {@code null}. */
    private List<Step> steps = new ArrayList<>();

    /**
     * Creates an empty scenario with no title, no actors and no steps.
     * Needed by Jackson when reading a scenario from JSON.
     */
    public Scenario() {
    }

    /**
     * Creates a scenario with all of its parts.
     *
     * @param title       title of the scenario
     * @param actors      names of the external actors; {@code null} means none
     * @param systemActor name of the system actor
     * @param steps       top-level steps in order; {@code null} means none
     */
    public Scenario(String title, List<String> actors, String systemActor, List<Step> steps) {
        this.title = title;
        setActors(actors);
        this.systemActor = systemActor;
        setSteps(steps);
    }

    /**
     * Lets a visitor process this scenario (Visitor design pattern).
     * <p>
     * Only {@link ScenarioVisitor#visit(Scenario)} is called here. The visitor
     * decides itself whether and in what order to visit the steps, by calling
     * {@link Step#accept(ScenarioVisitor)} on each of them. This lets a visitor
     * keep track of depth and position, which numbering needs.
     * </p>
     *
     * @param visitor the visitor to run on this scenario
     */
    public void accept(ScenarioVisitor visitor) {
        visitor.visit(this);
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public List<String> getActors() {
        return actors;
    }

    /**
     * Sets the actors. A {@code null} list is stored as an empty list.
     *
     * @param actors names of the external actors
     */
    public void setActors(List<String> actors) {
        this.actors = actors == null ? new ArrayList<>() : actors;
    }

    public String getSystemActor() {
        return systemActor;
    }

    public void setSystemActor(String systemActor) {
        this.systemActor = systemActor;
    }

    public List<Step> getSteps() {
        return steps;
    }

    /**
     * Sets the top-level steps. A {@code null} list is stored as an empty list,
     * so a scenario sent without {@code "steps"} is treated as having none.
     *
     * @param steps top-level steps in order
     */
    public void setSteps(List<Step> steps) {
        this.steps = steps == null ? new ArrayList<>() : steps;
    }
}
