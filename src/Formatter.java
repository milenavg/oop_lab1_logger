import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.Random;

public class Formatter {
    // Task 1 version
    // static String format = "[%t] [%l] %n: %m"; // format ex: [14:30:25] [INFO] Parentheses: Valid input
    // public static void setFormat(String newFormat) {
    //     format = newFormat;
    // }

    // UML version
    private static final String DEFAULT_FORMAT = "[%t] [%l] %n: %m"; // ex: [14:30:25] [INFO] Parentheses: Valid input
    private String format;

    // used by Logger(name): a formatter with the default format
    public Formatter() {
        this(DEFAULT_FORMAT); // calls the constructor below
    }

    public Formatter(String format) {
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

    // Bonus
    // Rules:
    //  - more % than arguments: the extra % stays as it is (logging must never crash the program)
    //  - more arguments than %: the extra arguments are ignored
    //  - %% is a literal %, it does not use an argument
    public String formatMessage(String message, Object... args) {
        StringBuilder result = new StringBuilder();
        int argIndex = 0; // next argument to use

        for (int i = 0; i < message.length(); i++) {
            char c = message.charAt(i);

            if (c == '%') {
                // %% -> literal %
                if (i + 1 < message.length() && message.charAt(i + 1) == '%') {
                    result.append('%');
                    i++; // skip the second %
                    continue;
                }
                // % -> next argument, if there is one left
                if (argIndex < args.length) {
                    result.append(String.valueOf(args[argIndex]));
                    argIndex++;
                    continue;
                }
                // no arguments left: keep the % as it is (falls through)
            }

            result.append(c);
        }

        return result.toString();
    }
}
