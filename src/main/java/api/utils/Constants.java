package api.utils;

import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class Constants {
    public static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern(
            "EEE MMM dd HH:mm:ss z yyyy",
            Locale.ENGLISH
    );
}
