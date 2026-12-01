package lifeapp;

import java.time.temporal.IsoFields;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Fitness planer: broj treninga po sedmici i ukupno minuta. */
public class FitnessModule extends TrackerModule {
    private static final String REST = "Bez vježbanja";

    public FitnessModule() {
        super("fitness", "Yoga / fitness planner", "Aktivnost", "Minute", 1440, "Intenzitet",
                "Lagana", "Umjerena", "Intenzivna", REST);
    }

    @Override
    protected String statistics(List<Entry> entries) {
        Map<String, Integer> weeks = new TreeMap<>();
        int workouts = 0;
        double minutes = 0;
        for (Entry e : entries) {
            if (e.getChoice().equals(REST)) continue;
            String week = String.format("%d/%02d", e.getDate().get(IsoFields.WEEK_BASED_YEAR),
                    e.getDate().get(IsoFields.WEEK_OF_WEEK_BASED_YEAR));
            weeks.merge(week, 1, Integer::sum);
            workouts++;
            minutes += e.getValue();
        }
        StringBuilder sb = new StringBuilder("Ukupno treninga: " + workouts + "\n");
        sb.append("Ukupno minuta: ").append(number(minutes)).append("\n");
        double perWeek = weeks.isEmpty() ? 0 : (double) workouts / weeks.size();
        sb.append("Prosjek treninga po sedmici: ").append(number(Math.round(perWeek * 10) / 10.0)).append("\n\n");
        sb.append("Treninzi po sedmici (godina/sedmica):\n");
        weeks.forEach((week, count) -> sb.append(bar(week, count, 7)));
        return sb.toString();
    }
}
