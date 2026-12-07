package logger;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.Random;

public class PatternFormatter implements Formatter {
    // UML version
    private static final String DEFAULT_FORMAT = "[%t] [%l] %n: %m"; // ex: [14:30:25] [INFO] Parentheses: Valid input
    private String format;

    // a formatter with the default format
    public PatternFormatter() {
        this(DEFAULT_FORMAT); // calls the constructor below
    }

    public PatternFormatter(String format) {
        this.format = format;
    }

    // not static anymore: changes the format only of THIS formatter object
    public void setFormat(String newFormat) {
        this.format = newFormat;
    }

    private static final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final Random RANDOM = new Random();

    private static final Map<LogLevel, String[]> RANDOM_MESSAGES = Map.of(
            LogLevel.TRACE, new String[] { "Taking a closer look", "Step by step", "Following the details" },
            LogLevel.INFO,  new String[] { "Operation completed", "Everything looks good", "Here is your result" },
            LogLevel.WARN,  new String[] { "Something looks odd", "Proceed with caution", "This was unexpected" },
            LogLevel.ERROR, new String[] { "Something went wrong", "This cannot continue", "Please check the input" }
    );
    @Override
    public String format(String loggerName, LogLevel msgLevel, String message) {
        StringBuilder result = new StringBuilder();

        for (int i=0; i< format.length(); i++) {
            char c =  format.charAt(i);

            if (c == '%' && i+1 < format.length()) {
                char next= format.charAt(i+1);
                String value = switch (next) {
                    case 't' -> LocalTime.now().format(timeFormatter);
                    case 'm' -> message;
                    case 'n' -> loggerName;
                    case 'l' -> msgLevel.toString();
                    case 'r' -> randomMessage(msgLevel);
                    default -> null;
                };

                if (value != null) {
                    result.append(value);
                    i++; // skip the letter after %
                    continue;
                }
            }

            result.append(c);
        }

        return result.toString();
    }
    private String randomMessage(LogLevel msgLevel) {
        String[] options = RANDOM_MESSAGES.get(msgLevel);
        return options[RANDOM.nextInt(options.length)];
    }
}
