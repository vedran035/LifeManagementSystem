package lifeapp;

import java.util.List;
import java.util.Locale;

/** Zajednički opis modula. Svaki tracker nasljeđuje ovu klasu i računa svoju statistiku. */
public abstract class TrackerModule {
    private final String key;
    private final String title;
    private final String textLabel;
    private final String valueLabel; // null ako modul nema brojčanu vrijednost
    private final double maxValue;
    private final String choiceLabel;
    private final String[] choices;

    protected TrackerModule(String key, String title, String textLabel, String valueLabel,
                            double maxValue, String choiceLabel, String... choices) {
        this.key = key;
        this.title = title;
        this.textLabel = textLabel;
        this.valueLabel = valueLabel;
        this.maxValue = maxValue;
        this.choiceLabel = choiceLabel;
        this.choices = choices;
    }

    /** Statistika izračunata iz spremljenih unosa. */
    public String analytics(List<Entry> entries) {
        if (entries.isEmpty()) return "Još nema unosa.";
        return statistics(entries);
    }

    protected abstract String statistics(List<Entry> entries);

    /** Jedan red ASCII grafikona. */
    protected static String bar(String name, double value, double max) {
        int length = max <= 1 ? 0 : (int) Math.round(30 * value / max);
        return String.format(Locale.US, "%-14.14s |%-30s| %s%n", name, "#".repeat(Math.min(30, length)), number(value));
    }

    public static String number(double value) {
        return value == Math.rint(value) ? String.valueOf((long) value) : String.format(Locale.US, "%.1f", value);
    }

    public String getKey() { return key; }
    public String getTitle() { return title; }
    public String getTextLabel() { return textLabel; }
    public String getValueLabel() { return valueLabel; }
    public double getMaxValue() { return maxValue; }
    public String getChoiceLabel() { return choiceLabel; }
    public String[] getChoices() { return choices.clone(); }
}
