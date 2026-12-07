package logger;

public class Logger {
    private final String name;
    private final Formatter formatter;
    private final Sink sink;
    static LogLevel level = LogLevel.INFO;

    public Logger(String name, Formatter formatter, Sink sink) {
        this.name = name;
        this.formatter = formatter;
        this.sink = sink;
    }

    public static void setLevel(LogLevel newLevel) {
        level = newLevel;
    }

    // Bonus version
    public void log(LogLevel msgLevel, String message, Object... args) {
        // 1) filter by level
        if (msgLevel.ordinal() < level.ordinal()) {
            return;
        }
        // 2) put the arguments inside the message: "Pair at % and %", 3, 7 -> "Pair at 3 and 7"
        String text = formatMessage(message, args);
        // 3) ask the formatter for the full line ([%t] [%l] %n: %m)
        String line = formatter.format(name, msgLevel, text);
        // 4) give the line to the sink
        sink.write(line);
    }

    // shortcuts from the UML diagram
    public void trace(String message, Object... args) {
        log(LogLevel.TRACE, message, args);
    }

    public void info(String message, Object... args) {
        log(LogLevel.INFO, message, args);
    }

    public void warn(String message, Object... args) {
        log(LogLevel.WARN, message, args);
    }

    public void error(String message, Object... args) {
        log(LogLevel.ERROR, message, args);
    }

    private String formatMessage(String message, Object... args) {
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
