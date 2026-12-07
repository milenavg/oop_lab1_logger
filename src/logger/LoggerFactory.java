package logger;

import java.util.ArrayList;
import java.util.List;

// the only place where the concrete sinks and formatters are chosen
public final class LoggerFactory {
    private static final String DEFAULT_PATTERN = "[%t] [%l] %n: %m";

    private final Config config;
    private final List<String> warnings = new ArrayList<>();
    private final Formatter formatter;
    private final Sink sink;

    public LoggerFactory(Config config) {
        this.config = config;
        Logger.setLevel(readLevel());
        this.formatter = readFormatter();
        this.sink = readSinks();

        Logger logger = create("LoggerFactory");
        for (String warning : warnings) {
            logger.warn(warning);
        }
    }

    // all loggers share the same formatter and sink
    public Logger create(String name) {
        return new Logger(name, formatter, sink);
    }

    private String getOrWarn(String key, String defaultValue) {
        String value = config.get(key);
        if (value == null) {
            warnings.add(key + " is missing, using the default \"" + defaultValue + "\"");
            return defaultValue;
        }
        return value;
    }

    private LogLevel readLevel() {
        String value = getOrWarn("log.level", "INFO");
        try {
            return LogLevel.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ConfigException("log.level = " + value + ": expected TRACE, INFO, WARN or ERROR");
        }
    }

    private Formatter readFormatter() {
        String value = getOrWarn("log.format", "pattern");
        return switch (value.toLowerCase()) {
            case "pattern" -> new PatternFormatter(getOrWarn("log.pattern", DEFAULT_PATTERN));
            case "json", "structured" -> new JsonFormatter();
            default -> throw new ConfigException("log.format = " + value + ": expected pattern or json");
        };
    }

    private Sink readSinks() {
        String value = getOrWarn("log.sinks", "console");
        List<Sink> sinks = new ArrayList<>();

        for (String part : value.split(",")) {
            String name = part.trim().toLowerCase();
            if (name.isEmpty()) {
                continue;
            }
            switch (name) {
                case "console" -> sinks.add(new ConsoleSink());
                case "file" -> sinks.add(new FileSink(getOrWarn("log.file", "app.log")));
                default -> throw new ConfigException("log.sinks: unknown sink \"" + part.trim() + "\", expected console or file");
            }
        }

        if (sinks.isEmpty()) {
            throw new ConfigException("log.sinks is empty: expected console, file or both");
        }
        return sinks.size() == 1 ? sinks.get(0) : new MultiSink(sinks);
    }
}
