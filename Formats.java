package inventorysystem.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class Formats {
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private Formats() { }

    public static String dateTime(LocalDateTime t) {
        return t == null ? "" : t.format(DATE_TIME);
    }

    public static String money(double value) {
        return String.format("\u20B1%,.2f", value);
    }
}
