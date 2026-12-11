package pl.put.poznan.transformer.rest;

/**
 * Wynik analizy scenariusza zwracany przez REST API.
 * <p>
 * Zawiera łączną liczbę kroków, liczbę kroków rozpoczynających się od słowa
 * kluczowego oraz scenariusz w postaci tekstu z numeracją kroków.
 * </p>
 */
public class AnalysisResult {

    /** Łączna liczba kroków scenariusza, łącznie ze wszystkimi podkrokami. */
    private final int stepCount;

    /** Liczba kroków rozpoczynających się od słowa kluczowego. */
    private final int keywordStepCount;

    /** Scenariusz w postaci tekstu z numeracją kroków. */
    private final String numberedScenario;

    /**
     * Tworzy wynik analizy scenariusza.
     *
     * @param stepCount        łączna liczba kroków
     * @param keywordStepCount liczba kroków ze słowem kluczowym
     * @param numberedScenario ponumerowany scenariusz
     */
    public AnalysisResult(int stepCount, int keywordStepCount, String numberedScenario) {
        this.stepCount = stepCount;
        this.keywordStepCount = keywordStepCount;
        this.numberedScenario = numberedScenario;
    }

    /**
     * Zwraca łączną liczbę kroków scenariusza.
     *
     * @return liczba kroków na wszystkich poziomach zagłębienia
     */
    public int getStepCount() {
        return stepCount;
    }

    /**
     * Zwraca liczbę kroków rozpoczynających się od słowa kluczowego.
     *
     * @return liczba kroków ze słowem kluczowym na wszystkich poziomach
     */
    public int getKeywordStepCount() {
        return keywordStepCount;
    }

    /**
     * Zwraca scenariusz w postaci tekstu z numeracją kroków.
     *
     * @return ponumerowany scenariusz
     */
    public String getNumberedScenario() {
        return numberedScenario;
    }
}
