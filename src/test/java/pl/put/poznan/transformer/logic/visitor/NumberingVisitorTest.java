package pl.put.poznan.transformer.logic.visitor;

import org.junit.jupiter.api.Test;
import pl.put.poznan.transformer.logic.model.Scenario;
import pl.put.poznan.transformer.logic.model.Step;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Testy {@link NumberingVisitor} sprawdzające numerację kroków i podkroków
 * zgodnie z kryteriami akceptacji.
 */
class NumberingVisitorTest {

    private static String number(Scenario scenario) {
        NumberingVisitor visitor = new NumberingVisitor();
        scenario.accept(visitor);
        return visitor.getNumberedScenario();
    }

    // Przykład z README/Excela: numeracja wielopoziomowa z numerem rodzica.
    @Test
    void readmeExampleIsNumberedWithParentPrefixes() {
        String expected = String.join("\n",
                "1. Bibliotekarz wybiera opcję dodania nowej pozycji książkowej",
                "2. Wyświetla się formularz.",
                "3. Bibliotekarz podaje dane książki.",
                "4. IF: Bibliotekarz pragnie dodać egzemplarze książki",
                "4.1. Bibliotekarz wybiera opcję definiowania egzemplarzy",
                "4.2. System prezentuje zdefiniowane egzemplarze",
                "4.3. FOR EACH egzemplarz:",
                "4.3.1. Bibliotekarz wybiera opcję dodania egzemplarza",
                "4.3.2. System prosi o podanie danych egzemplarza",
                "4.3.3. Bibliotekarz podaje dane egzemplarza i zatwierdza.",
                "4.3.4. System informuje o poprawnym dodaniu egzemplarza "
                        + "i prezentuje zaktualizowaną listę egzemplarzy.",
                "5. Bibliotekarz zatwierdza dodanie książki.",
                "6. System informuje o poprawnym dodaniu książki.");

        assertEquals(expected, number(ExampleScenarios.bookAdding()));
    }

    // To samo wejście w formacie JSON daje identyczny wynik.
    @Test
    void readmeExampleFromJsonIsNumberedTheSame() throws Exception {
        assertEquals(number(ExampleScenarios.bookAdding()),
                number(ExampleScenarios.fromJson(ExampleScenarios.BOOK_ADDING_JSON)));
    }

    // Płaski scenariusz: kolejne kroki numerowane od 1.
    @Test
    void flatScenarioNumbersStepsFromOne() {
        Scenario scenario = new Scenario("T", null, null, Arrays.asList(
                new Step("a"), new Step("b"), new Step("c")));

        assertEquals(String.join("\n", "1. a", "2. b", "3. c"), number(scenario));
    }

    // Zagnieżdżenie: każdy podkrok kopiuje numer rodzica.
    @Test
    void nestedStepsCopyParentNumber() {
        Scenario scenario = new Scenario("T", null, null, Arrays.asList(
                new Step("parent", Arrays.asList(
                        new Step("child", Arrays.asList(
                                new Step("grandchild", Arrays.asList(
                                        new Step("great-grandchild"))))))),
                new Step("next")));

        assertEquals(String.join("\n",
                "1. parent",
                "1.1. child",
                "1.1.1. grandchild",
                "1.1.1.1. great-grandchild",
                "2. next"), number(scenario));
    }

    // Po zakończeniu gałęzi rodzeństwo kontynuuje numerację rodzica.
    @Test
    void siblingAfterNestedBranchContinuesParentNumbering() {
        Scenario scenario = new Scenario("T", null, null, Arrays.asList(
                new Step("first", Arrays.asList(new Step("first.a"), new Step("first.b"))),
                new Step("second", Arrays.asList(new Step("second.a")))));

        assertEquals(String.join("\n",
                "1. first",
                "1.1. first.a",
                "1.2. first.b",
                "2. second",
                "2.1. second.a"), number(scenario));
    }

    // Pusty scenariusz daje pusty tekst.
    @Test
    void emptyScenarioGivesEmptyText() {
        assertEquals("", number(new Scenario()));
    }

    // Wpisy null w listach są pomijane, a numeracja pozostaje ciągła.
    @Test
    void nullEntriesAreSkippedAndNumberingStaysContiguous() throws Exception {
        String json = "{\"steps\":[null,{\"text\":\"a\"},"
                + "{\"text\":\"b\",\"subSteps\":[null,{\"text\":\"c\"}]}]}";

        assertEquals(String.join("\n", "1. a", "2. b", "2.1. c"),
                number(ExampleScenarios.fromJson(json)));
    }

    // Krok bez tekstu jest reprezentowany tylko przez swój numer.
    @Test
    void stepWithNullOrEmptyTextGetsOnlyItsNumber() {
        Scenario scenario = new Scenario("T", null, null, Arrays.asList(
                new Step(null), new Step("")));

        assertEquals(String.join("\n", "1.", "2."), number(scenario));
    }
}
