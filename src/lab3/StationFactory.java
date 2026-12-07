package lab3;

import logger.*;

import java.util.ArrayList;
import java.util.List;

// station.<name> = fuel restaurant queue [capacity]
// the only place where the concrete queues, fuel services and restaurants are chosen
public class StationFactory {
    private static final String PREFIX = "station.";

    private final Stats stats;
    private final LoggerFactory loggers;
    private final Logger logger;

    public StationFactory(Stats stats, LoggerFactory loggers) {
        this.stats = stats;
        this.loggers = loggers;
        this.logger = loggers.create("StationFactory");
    }

    // a broken line is logged and skipped; with no station left the program cannot work
    public List<CarStation> createAll(Config config) {
        List<CarStation> stations = new ArrayList<>();
        for (String key : config.keysStartingWith(PREFIX)) {
            try {
                stations.add(create(key + " = " + config.get(key)));
            } catch (ConfigException e) {
                logger.error("% -> station skipped", e.getMessage());
            }
        }
        if (stations.isEmpty()) {
            throw new ConfigException("the config has no valid station.* line");
        }
        return stations;
    }

    public CarStation create(String line) {
        int eq = line.indexOf('=');
        String key = eq < 0 ? line.trim() : line.substring(0, eq).trim();
        if (eq < 0 || !key.startsWith(PREFIX) || key.length() == PREFIX.length()) {
            throw new ConfigException("\"" + line + "\": expected station.<name> = fuel restaurant queue [capacity]");
        }
        String name = key.substring(PREFIX.length());
        String value = line.substring(eq + 1).trim();
        String where = key + " = " + value;

        String[] words = value.split("\\s+");
        if (words.length < 3 || words.length > 4) {
            throw new ConfigException(where + ": expected fuel restaurant queue [capacity]");
        }
        Logger stationLogger = loggers.create(key);
        Refuelable fuel = createFuel(words[0], where, stationLogger);
        Dineable dining = createDining(words[1], where, stationLogger);
        Queue<Car> queue = createQueue(words[2], words.length == 4 ? words[3] : null, where);

        String queueText = words.length == 4 ? words[2] + " " + words[3] : words[2];
        logger.info("Station % built: fuel %, restaurant %, queue %",
                name, words[0].toUpperCase(), words[1].toUpperCase(), queueText);
        return new CarStation(name, queue, fuel, dining, stats, stationLogger);
    }

    private Refuelable createFuel(String word, String where, Logger stationLogger) {
        return switch (word.toUpperCase()) {
            case "ELECTRIC" -> new ElectricStation(stats, stationLogger);
            case "GAS" -> new GasStation(stats, stationLogger);
            default -> throw new ConfigException(where + ": unknown fuel " + word + ", expected ELECTRIC or GAS");
        };
    }

    private Dineable createDining(String word, String where, Logger stationLogger) {
        return switch (word.toUpperCase()) {
            case "PEOPLE" -> new PeopleDinner(stats, stationLogger);
            case "ROBOTS" -> new RobotDinner(stats, stationLogger);
            case "NONE" -> new NoDining();
            default -> throw new ConfigException(where + ": unknown restaurant " + word + ", expected PEOPLE, ROBOTS or NONE");
        };
    }

    private Queue<Car> createQueue(String type, String capacityWord, String where) {
        switch (type.toLowerCase()) {
            case "linked" -> {
                if (capacityWord != null) {
                    throw new ConfigException(where + ": a linked queue has no capacity");
                }
                return new LinkedQueue<>();
            }
            case "circular" -> {
                return new CircularQueue<>(readCapacity(capacityWord, "circular", where));
            }
            case "array" -> {
                return new ArrayQueue<>(readCapacity(capacityWord, "array", where));
            }
            default -> throw new ConfigException(where + ": unknown queue " + type + ", expected circular, linked or array");
        }
    }

    private int readCapacity(String word, String type, String where) {
        if (word == null) {
            throw new ConfigException(where + ": a " + type + " queue needs a capacity");
        }
        int capacity;
        try {
            capacity = Integer.parseInt(word);
        } catch (NumberFormatException e) {
            throw new ConfigException(where + ": capacity \"" + word + "\" is not a number");
        }
        if (capacity <= 0) {
            throw new ConfigException(where + ": capacity must be greater than 0, got " + capacity);
        }
        return capacity;
    }
}
