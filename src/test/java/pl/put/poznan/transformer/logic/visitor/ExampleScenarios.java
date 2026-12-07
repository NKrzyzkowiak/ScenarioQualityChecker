package pl.put.poznan.transformer.logic.visitor;

import com.fasterxml.jackson.databind.ObjectMapper;
import pl.put.poznan.transformer.logic.model.Scenario;
import pl.put.poznan.transformer.logic.model.Step;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/** Scenarios shared by the visitor tests. */
final class ExampleScenarios {

    /** The "Dodanie książki" scenario from README.md, as JSON sent to the REST API. */
    static final String BOOK_ADDING_JSON = "{"
            + "\"title\":\"Dodanie książki\","
            + "\"actors\":[\"Bibliotekarz\"],"
            + "\"systemActor\":\"System\","
            + "\"steps\":["
            + "{\"text\":\"Bibliotekarz wybiera opcję dodania nowej pozycji książkowej\"},"
            + "{\"text\":\"Wyświetla się formularz.\"},"
            + "{\"text\":\"Bibliotekarz podaje dane książki.\"},"
            + "{\"text\":\"IF: Bibliotekarz pragnie dodać egzemplarze książki\",\"subSteps\":["
            + "  {\"text\":\"Bibliotekarz wybiera opcję definiowania egzemplarzy\"},"
            + "  {\"text\":\"System prezentuje zdefiniowane egzemplarze\"},"
            + "  {\"text\":\"FOR EACH egzemplarz:\",\"subSteps\":["
            + "    {\"text\":\"Bibliotekarz wybiera opcję dodania egzemplarza\"},"
            + "    {\"text\":\"System prosi o podanie danych egzemplarza\"},"
            + "    {\"text\":\"Bibliotekarz podaje dane egzemplarza i zatwierdza.\"},"
            + "    {\"text\":\"System informuje o poprawnym dodaniu egzemplarza i prezentuje zaktualizowaną listę egzemplarzy.\"}"
            + "  ]}"
            + "]},"
            + "{\"text\":\"Bibliotekarz zatwierdza dodanie książki.\"},"
            + "{\"text\":\"System informuje o poprawnym dodaniu książki.\"}"
            + "]}";

    private ExampleScenarios() {
    }

    /**
     * The "Dodanie książki" scenario from README.md: 13 steps, 2 of them keyword steps.
     *
     * @return a new scenario object
     */
    static Scenario bookAdding() {
        return new Scenario("Dodanie książki", List.of("Bibliotekarz"), "System", Arrays.asList(
                new Step("Bibliotekarz wybiera opcję dodania nowej pozycji książkowej"),
                new Step("Wyświetla się formularz."),
                new Step("Bibliotekarz podaje dane książki."),
                new Step("IF: Bibliotekarz pragnie dodać egzemplarze książki", Arrays.asList(
                        new Step("Bibliotekarz wybiera opcję definiowania egzemplarzy"),
                        new Step("System prezentuje zdefiniowane egzemplarze"),
                        new Step("FOR EACH egzemplarz:", Arrays.asList(
                                new Step("Bibliotekarz wybiera opcję dodania egzemplarza"),
                                new Step("System prosi o podanie danych egzemplarza"),
                                new Step("Bibliotekarz podaje dane egzemplarza i zatwierdza."),
                                new Step("System informuje o poprawnym dodaniu egzemplarza "
                                        + "i prezentuje zaktualizowaną listę egzemplarzy."))))),
                new Step("Bibliotekarz zatwierdza dodanie książki."),
                new Step("System informuje o poprawnym dodaniu książki.")));
    }

    /**
     * Reads a scenario from JSON the same way Spring does for a REST request body.
     *
     * @param json scenario as JSON
     * @return the scenario
     * @throws IOException when the JSON is not valid
     */
    static Scenario fromJson(String json) throws IOException {
        return new ObjectMapper().readValue(json, Scenario.class);
    }
}
