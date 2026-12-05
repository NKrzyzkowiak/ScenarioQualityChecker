package pl.put.poznan.transformer.logic.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KeywordsTest {

    @Test
    void listsTheThreeKeywords() {
        assertEquals(Arrays.asList("IF", "ELSE", "FOR EACH"), Keywords.KEYWORDS);
    }

    @Test
    void keywordListCannotBeChanged() {
        assertThrows(UnsupportedOperationException.class, () -> Keywords.KEYWORDS.add("WHILE"));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "IF: Bibliotekarz pragnie dodać egzemplarze książki",
            "IF Bibliotekarz pragnie",
            "IF",
            "IF:",
            "if: małe litery",
            "If: Wielka pierwsza",
            "   IF: spacje na początku",
            "ELSE",
            "ELSE:",
            "ELSE: Bibliotekarz anuluje",
            "else bibliotekarz anuluje",
            "FOR EACH egzemplarz:",
            "FOR EACH",
            "FOR  EACH dwie spacje",
            "FOR\tEACH tabulator",
            "for each egzemplarz",
            "IF(warunek)",
            "ELSE IF: drugi warunek"
    })
    void recognisesKeywordSteps(String text) {
        assertTrue(Keywords.isKeywordStep(text), text);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "",
            "   ",
            "Bibliotekarz wybiera opcję",
            "IFRAME się wyświetla",
            "Elsewhere",
            "ELSEWHERE",
            "FOREACH bez spacji",
            "FOR egzemplarza",
            "EACH egzemplarz",
            "Bibliotekarz IF wybiera",
            "System: IF coś"
    })
    void rejectsNonKeywordSteps(String text) {
        assertFalse(Keywords.isKeywordStep(text), text);
    }

    @Test
    void nullTextIsNotKeywordStep() {
        assertFalse(Keywords.isKeywordStep(null));
    }
}
