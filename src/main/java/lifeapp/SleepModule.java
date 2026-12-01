package lifeapp;

import java.util.List;

/** Praćenje sna: prosjek sati i pregled po danima. */
public class SleepModule extends TrackerModule {
    public SleepModule() {
        super("sleep", "Sleep tracker", "Bilješka", "Sati sna", 24, "Kvalitet", "Dobar", "Srednji", "Loš");
    }

    @Override
    protected String statistics(List<Entry> entries) {
        double average = entries.stream().mapToDouble(Entry::getValue).average().orElse(0);
        long good = entries.stream().filter(e -> e.getChoice().equals("Dobar")).count();
        StringBuilder sb = new StringBuilder("Prosječno sati sna: " + number(Math.round(average * 10) / 10.0) + "\n");
        sb.append("Noći s dobrim snom: ").append(good).append(" od ").append(entries.size()).append("\n\n");
        sb.append("Zadnji unosi (sati):\n");
        for (Entry e : entries.subList(Math.max(0, entries.size() - 14), entries.size())) {
            sb.append(bar(Dates.format(e.getDate()), e.getValue(), 12));
        }
        return sb.toString();
    }
}
