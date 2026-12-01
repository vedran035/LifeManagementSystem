package lifeapp;

import java.time.LocalDate;
import org.bson.Document;
import org.bson.types.ObjectId;

/** Jedan unos u tracker: datum, tekst, broj i odabrana opcija. */
public class Entry {
    private final ObjectId id; // null dok unos nije spremljen
    private final LocalDate date;
    private final String text;
    private final double value;
    private final String choice;

    public Entry(ObjectId id, LocalDate date, String text, double value, String choice) {
        this.id = id;
        this.date = date;
        this.text = text;
        this.value = value;
        this.choice = choice;
    }

    public Document toDocument(ObjectId userId, String module) {
        return new Document("userId", userId)
                .append("module", module)
                .append("date", date.toString())
                .append("text", text)
                .append("value", value)
                .append("choice", choice);
    }

    public static Entry fromDocument(Document d) {
        return new Entry(d.getObjectId("_id"), LocalDate.parse(d.getString("date")), d.getString("text"),
                d.get("value", Number.class).doubleValue(), d.getString("choice"));
    }

    public ObjectId getId() { return id; }
    public LocalDate getDate() { return date; }
    public String getText() { return text; }
    public double getValue() { return value; }
    public String getChoice() { return choice; }
}
