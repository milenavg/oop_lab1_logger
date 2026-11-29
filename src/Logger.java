public class Logger {
    private final String name;
    private final Formatter formatter;
    private final Sink sink;
    static LogLevel level = LogLevel.INFO;

    // aggregation: formatter and sink are created outside and only used here,
    // the same objects can be shared by many loggers
    public Logger(String name, Formatter formatter, Sink sink) {
        this.name = name;
        this.formatter = formatter;
        this.sink = sink;
    }

    public static void setLevel(LogLevel newLevel) {
        level = newLevel;
    }

    // Task 2 version (before the bonus):
    // public void log(LogLevel msgLevel, String message) {
    //     // filter by level
    //     if (msgLevel.ordinal() < level.ordinal()) {
    //         return;
    //     }
    //     // ask the formatter for the line
    //     String line = formatter.format(name, msgLevel, message);
    //     // give the line to the sink
    //     sink.write(line);
    // }

    // Bonus version
    public void log(LogLevel msgLevel, String message, Object... args) {
        // 1) filter by level
        if (msgLevel.ordinal() < level.ordinal()) {
            return;
        }
        // 2) put the arguments inside the message: "Pair at % and %", 3, 7 -> "Pair at 3 and 7"
        String text = formatter.formatMessage(message, args);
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
}
