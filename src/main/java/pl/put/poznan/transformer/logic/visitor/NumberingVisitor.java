package pl.put.poznan.transformer.logic.visitor;

import pl.put.poznan.transformer.logic.model.Scenario;
import pl.put.poznan.transformer.logic.model.Step;

import java.util.ArrayList;
import java.util.List;

/**
 * Numeruje kroki scenariusza z użyciem numeracji wielopoziomowej.
 * <p>
 * Kroki najwyższego poziomu są numerowane {@code 1.}, {@code 2.}, {@code 3.}
 * itd. Podkrok kopiuje numer rodzica i otrzymuje własny numer na kolejnym
 * poziomie, na przykład {@code 2.1.}, {@code 2.1.1.} lub {@code 2.2.}. Każdy
 * numer kończy się kropką.
 * </p>
 * <p>
 * Wynik zawiera jeden krok w każdym wierszu, na przykład:
 * </p>
 * <pre>
 * 1. Bibliotekarz wybiera opcję...
 * 2. IF: Bibliotekarz pragnie...
 * 2.1. Bibliotekarz wybiera opcję...
 * 3. Bibliotekarz zatwierdza...
 * </pre>
 * <p>
 * Wiersze są rozdzielone znakiem {@code \n}, a wynik nie kończy się znakiem
 * nowego wiersza. Wpis {@code null} na liście kroków lub podkroków jest
 * pomijany. Krok z tekstem {@code null} lub pustym jest reprezentowany tylko
 * przez swój numer, na przykład {@code 1.}. Scenariusz bez kroków daje pusty
 * tekst.
 * </p>
 * <p>
 * Wizytator jest stanowy. Należy wywołać
 * {@link Scenario#accept(ScenarioVisitor)} na całym scenariuszu; ta sama
 * instancja może następnie zostać użyta dla innego scenariusza, ponieważ
 * odwiedzenie scenariusza resetuje wynik. Instancje nie są bezpieczne
 * wątkowo.
 * </p>
 * <pre>
 * NumberingVisitor numbering = new NumberingVisitor();
 * scenario.accept(numbering);
 * String text = numbering.getNumberedScenario();
 * </pre>
 */
public class NumberingVisitor implements ScenarioVisitor {

    /** Bieżący numer na każdym poziomie, od kroku najwyższego poziomu w dół. */
    private final List<Integer> counters = new ArrayList<>();

    /** Ponumerowane wiersze scenariusza, w kolejności. */
    private final List<String> lines = new ArrayList<>();

    /**
     * Numeruje cały scenariusz od początku.
     * <p>
     * Wynik poprzedniego scenariusza jest czyszczony. Kroki najwyższego
     * poziomu są numerowane od 1, a każdy z nich jest odwiedzany przez
     * {@code accept}.
     * </p>
     *
     * @param scenario scenariusz do ponumerowania
     */
    @Override
    public void visit(Scenario scenario) {
        counters.clear();
        lines.clear();

        int number = 0;
        for (Step step : scenario.getSteps()) {
            if (step != null) {
                number++;
                setCounter(0, number);
                step.accept(this);
            }
        }
    }

    /**
     * Dodaje bieżący krok do wyniku i odwiedza jego podkroki.
     * <p>
     * Krok jest odwiedzany jako część scenariusza, ponieważ jego numer pochodzi
     * z liczników ustawionych przez rodzica.
     * </p>
     *
     * @param step krok do ponumerowania
     */
    @Override
    public void visit(Step step) {
        String prefix = format();
        String text = step.getText();
        lines.add(text == null || text.isEmpty() ? prefix : prefix + " " + text);

        int childLevel = counters.size();
        int childNumber = 0;
        for (Step subStep : step.getSubSteps()) {
            if (subStep != null) {
                childNumber++;
                setCounter(childLevel, childNumber);
                subStep.accept(this);
            }
        }
    }

    /**
     * Zwraca ponumerowany scenariusz.
     *
     * @return ponumerowane kroki rozdzielone znakiem {@code \n}, bez znaku
     *         nowego wiersza na końcu; pusty tekst dla scenariusza bez kroków
     */
    public String getNumberedScenario() {
        return String.join("\n", lines);
    }

    /**
     * Ustawia numer na danym poziomie i usuwa numery z głębszych poziomów,
     * aby nie przedostały się do sąsiedniej gałęzi.
     *
     * @param level poziom do ustawienia, 0 dla kroków najwyższego poziomu
     * @param value numer na tym poziomie, zaczynając od 1
     */
    private void setCounter(int level, int value) {
        while (counters.size() <= level) {
            counters.add(0);
        }

        counters.set(level, value);

        counters.subList(level + 1, counters.size()).clear();
    }

    /**
     * Formatuje bieżące liczniki jako numer, na przykład {@code 2.1.1.}.
     *
     * @return numer zakończony kropką
     */
    private String format() {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < counters.size(); i++) {
            if (i > 0) {
                result.append('.');
            }
            result.append(counters.get(i));
        }
        return result.append('.').toString();
    }
}
