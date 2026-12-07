package lab3;

import logger.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

// java -cp out lab3.StationApp data/lab3/stations-good.conf
public class StationApp {
    public static void main(String[] args) {
        if (args.length != 1) {
            System.err.println("usage: java lab3.StationApp <config file>");
            System.exit(1);
        }
        Config config = loadConfigOrExit(args[0]);

        LoggerFactory loggers = new LoggerFactory(config);
        Logger logger = loggers.create("Main");
        Logger dispatcherLogger = loggers.create("Dispatcher");
        Stats stats = new Stats();

        List<CarStation> stations = new StationFactory(stats, loggers).createAll(config);
        Dispatcher dispatcher = new Dispatcher(stations, readServeEvery(config, logger), dispatcherLogger);

        String input = config.get("input");
        if (input == null) {
            throw new ConfigException("input is missing: expected input = data/lab3/cars.txt");
        }
        CarReader reader = CarReader.forFile(input, loggers.create("CarReader"));
        List<Car> cars = readCarsOrExit(reader, input, logger);
        stats.carsRejected(reader.getRejected());

        for (Car car : cars) {
            stats.carRead();
            try {
                dispatcher.dispatch(car);
            } catch (NoStationException e) {
                stats.carUnserved();
                dispatcherLogger.error("No station for %", e.getMessage());
            }
        }
        dispatcher.finish();

        logger.info("Final stats: % (%)", stats.toJson().replaceAll("\\s+", " "), stats.summary());
        System.out.println(stats.toJson());
        System.out.println(stats.summary());
        compareWithExpected(stats, Path.of(input).resolveSibling("stats.json"));
    }

    // no config file: short message, no stack trace
    static Config loadConfigOrExit(String path) {
        try {
            return Config.load(path);
        } catch (NoSuchFileException e) {
            System.err.println("ERROR: config file \"" + path + "\" does not exist");
        } catch (IOException e) {
            System.err.println("ERROR: cannot read config file \"" + path + "\": " + e.getMessage());
        }
        System.exit(1);
        return null;
    }

    static int readServeEvery(Config config, Logger logger) {
        String value = config.get("serve.every");
        if (value == null) {
            logger.warn("serve.every is missing, using the default 5");
            return 5;
        }
        int serveEvery;
        try {
            serveEvery = Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new ConfigException("serve.every = " + value + ": not a number");
        }
        if (serveEvery <= 0) {
            throw new ConfigException("serve.every = " + value + ": must be greater than 0");
        }
        return serveEvery;
    }

    private static List<Car> readCarsOrExit(CarReader reader, String input, Logger logger) {
        try {
            return reader.readAll();
        } catch (NoSuchFileException e) {
            logger.error("input file \"%\" does not exist", input);
        } catch (IOException e) {
            logger.error("cannot read \"%\": %", input, e.getMessage());
        }
        System.exit(1);
        return null;
    }

    // line by line, without the SEED line (the program does not know the seed)
    private static void compareWithExpected(Stats stats, Path expectedFile) {
        List<String> expected = new ArrayList<>();
        try {
            for (String line : Files.readAllLines(expectedFile)) {
                if (!line.contains("\"SEED\"")) {
                    expected.add(line.trim());
                }
            }
        } catch (IOException e) {
            System.out.println("No " + expectedFile + " to compare with");
            return;
        }

        List<String> mine = stats.toJson().lines().map(String::trim).toList();
        List<String> differences = new ArrayList<>();
        for (int i = 0; i < Math.max(mine.size(), expected.size()); i++) {
            String got = i < mine.size() ? mine.get(i) : "(nothing)";
            String want = i < expected.size() ? expected.get(i) : "(nothing)";
            if (!got.equals(want)) {
                differences.add("  expected " + want + "  got " + got);
            }
        }

        if (differences.isEmpty()) {
            System.out.println("MATCH: the stats are the same as in " + expectedFile);
        } else {
            System.out.println("DIFFERENT from " + expectedFile + ":");
            differences.forEach(System.out::println);
        }
    }
}
