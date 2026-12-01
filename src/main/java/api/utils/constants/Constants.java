package api.utils.constants;

import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class Constants {
    public static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern(
            "EEE MMM dd HH:mm:ss z yyyy",
            Locale.ENGLISH
    );
    public static final DateTimeFormatter DATE_FORMAT_NEW = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
}
