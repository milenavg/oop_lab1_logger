package logger;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class JsonFormatter implements Formatter {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");

    @Override
    public String format(String loggerName, LogLevel level, String message) {
        return "{"
                + "\"time\": \"" + LocalTime.now().format(TIME) + "\", "
                + "\"level\": \"" + level + "\", "
                + "\"logger\": \"" + escape(loggerName) + "\", "
                + "\"message\": \"" + escape(message) + "\""
                + "}";
    }

    // a " or \ inside the text would break the JSON
    private static String escape(String text) {
        if (text == null) {
            return "null";
        }
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            switch (c) {
                case '"' -> result.append("\\\"");
                case '\\' -> result.append("\\\\");
                case '\n' -> result.append("\\n");
                case '\r' -> result.append("\\r");
                case '\t' -> result.append("\\t");
                default -> result.append(c);
            }
        }
        return result.toString();
    }
}
