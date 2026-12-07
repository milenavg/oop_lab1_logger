package logger;

public interface Formatter {
    String format(String loggerName, LogLevel level, String message);
}
