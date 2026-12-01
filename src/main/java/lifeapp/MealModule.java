package lifeapp;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Planer obroka: kalorije po danu. */
public class MealModule extends TrackerModule {
    public MealModule() {
        super("meal", "Meal planner", "Jelo", "Kalorije", 20000, "Obrok", "Doručak", "Ručak", "Večera", "Užina");
    }

    @Override
    protected String statistics(List<Entry> entries) {
        Map<LocalDate, Double> days = new TreeMap<>();
        for (Entry e : entries) days.merge(e.getDate(), e.getValue(), Double::sum);
        double average = days.values().stream().mapToDouble(Double::doubleValue).average().orElse(0);
        double max = days.values().stream().mapToDouble(Double::doubleValue).max().orElse(0);
        StringBuilder sb = new StringBuilder("Prosječno kalorija po danu: " + Math.round(average) + "\n\n");
        sb.append("Kalorije po danu:\n");
        days.forEach((day, total) -> sb.append(bar(Dates.format(day), total, max)));
        return sb.toString();
    }
}
