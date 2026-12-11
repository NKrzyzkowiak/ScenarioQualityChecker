package pl.put.poznan.transformer.logic.model;

import java.util.List;
import java.util.Locale;

/**
 * Keywords that can start a {@link Step} of a scenario: {@code IF}, {@code ELSE}
 * and {@code FOR EACH}.
 * <p>
 * A step is a keyword step when its text starts with one of the keywords as a
 * whole word. The check:
 * </p>
 * <ul>
 *     <li>ignores letter case, so {@code "if"} and {@code "If"} match too,</li>
 *     <li>ignores whitespace before the keyword,</li>
 *     <li>accepts any run of whitespace between {@code FOR} and {@code EACH},</li>
 *     <li>needs the keyword to end the text or be followed by a character that
 *     is not a letter or digit, so {@code "IF: ..."} and {@code "FOR EACH egzemplarz"}
 *     match, but {@code "IFRAME"} or {@code "Elsewhere"} do not.</li>
 * </ul>
 * <p>This class only has static members and cannot be instantiated.</p>
 */
public final class Keywords {

    /** The keywords, in upper case, with a single space between words. */
    public static final List<String> KEYWORDS = List.of("IF", "ELSE", "FOR EACH");

    private Keywords() {
    }

    /**
     * Tells whether a step text starts with one of the {@link #KEYWORDS}.
     *
     * @param text text of a step; may be {@code null}
     * @return {@code true} when the text starts with a keyword as a whole word,
     *         {@code false} otherwise, including for {@code null} or blank text
     */
    public static boolean isKeywordStep(String text) {
        if (text == null) {
            return false;
        }
        String normalized = text.strip().replaceAll("\\s+", " ").toUpperCase(Locale.ROOT);
        for (String keyword : KEYWORDS) {
            if (startsWithWord(normalized, keyword)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Tells whether {@code text} starts with {@code word} followed by the end of
     * the text or by a character that is not a letter or digit.
     */
    private static boolean startsWithWord(String text, String word) {
        if (!text.startsWith(word)) {
            return false;
        }
        return text.length() == word.length()
                || !Character.isLetterOrDigit(text.charAt(word.length()));
    }
}
