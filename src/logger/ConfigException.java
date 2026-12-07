package logger;

// unchecked on purpose: a broken config is not handled, the program stops with this message
public class ConfigException extends RuntimeException {
    public ConfigException(String reason) {
        super(reason);
    }
}
