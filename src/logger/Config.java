package logger;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Config {
    // LinkedHashMap keeps the order of the file (needed later for the stations)
    private final Map<String, String> values;

    private Config(Map<String, String> values) {
        this.values = values;
    }

    public static Config load(String path) throws IOException {
        Map<String, String> values = new LinkedHashMap<>();
        List<String> lines = Files.readAllLines(Path.of(path));

        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            int eq = line.indexOf('=');
            if (eq < 0) {
                throw new ConfigException(path + " line " + (i + 1) + ": expected key = value, got \"" + line + "\"");
            }
            values.put(line.substring(0, eq).trim(), line.substring(eq + 1).trim());
        }
        return new Config(values);
    }

    public String get(String key) {
        return values.get(key);
    }

    public String getOr(String key, String defaultValue) {
        return values.getOrDefault(key, defaultValue);
    }

    // in the order of the file
    public List<String> keysStartingWith(String prefix) {
        List<String> keys = new ArrayList<>();
        for (String key : values.keySet()) {
            if (key.startsWith(prefix)) {
                keys.add(key);
            }
        }
        return keys;
    }
}
