package lifeapp;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/** Datumi u obliku dan.mjesec.godina. */
public final class Dates {
    private static final DateTimeFormatter OUTPUT = DateTimeFormatter.ofPattern("dd.MM.uuuu");
    private static final DateTimeFormatter INPUT =
            DateTimeFormatter.ofPattern("d.M.uuuu[.]").withResolverStyle(ResolverStyle.STRICT);

    private Dates() { }

    public static String format(LocalDate date) { return OUTPUT.format(date); }

    /** Vraća null ako datum nije ispravan. */
    public static LocalDate parse(String text) {
        try {
            return LocalDate.parse(text.trim(), INPUT);
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}
