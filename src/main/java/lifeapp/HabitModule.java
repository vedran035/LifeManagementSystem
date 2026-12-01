package lifeapp;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Praćenje navika: procenat ispunjenosti. */
public class HabitModule extends TrackerModule {
    public HabitModule() {
        super("habit", "Habit tracker", "Navika", null, 0, "Urađeno", "Da", "Ne");
    }

    @Override
    protected String statistics(List<Entry> entries) {
        Map<String, int[]> habits = new LinkedHashMap<>();
        int done = 0;
        for (Entry e : entries) {
            int[] count = habits.computeIfAbsent(e.getText(), k -> new int[2]);
            count[1]++;
            if (e.getChoice().equals("Da")) {
                count[0]++;
                done++;
            }
        }
        StringBuilder sb = new StringBuilder("Ukupna ispunjenost: "
                + Math.round(100.0 * done / entries.size()) + "% (" + done + "/" + entries.size() + ")\n\n");
        sb.append("Ispunjenost po navikama (%):\n");
        habits.forEach((name, c) -> sb.append(bar(name, Math.round(100.0 * c[0] / c[1]), 100)));
        return sb.toString();
    }
}
