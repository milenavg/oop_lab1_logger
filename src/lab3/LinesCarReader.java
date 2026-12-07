package lab3;

import logger.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

// one car per line: id type passengers isDining consumption
public class LinesCarReader implements CarReader {
    private static final int FIELDS = 5;

    private final String path;
    private final Logger logger;
    private int rejected = 0;

    public LinesCarReader(String path, Logger logger) {
        this.path = path;
        this.logger = logger;
    }

    @Override
    public List<Car> readAll() throws IOException {
        List<Car> cars = new ArrayList<>();
        List<String> lines = Files.readAllLines(Path.of(path));

        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty()) {
                continue;
            }
            try {
                Car car = parse(line, i + 1);
                cars.add(car);
                logger.trace("Car % was read: % % dining=% consumption=%",
                        car.id(), car.type(), car.passengers(), car.isDining(), car.consumption());
            } catch (InvalidCarException e) {
                rejected++;
                logger.error("Car rejected: % (\"%\")", e.getMessage(), line);
            }
        }
        return cars;
    }

    @Override
    public int getRejected() {
        return rejected;
    }

    public Car parse(String line, int lineNumber) throws InvalidCarException {
        String[] words = line.split("\\s+");

        int id;
        try {
            id = Integer.parseInt(words[0]);
        } catch (NumberFormatException e) {
            throw new InvalidCarException("line " + lineNumber + ": id \"" + words[0] + "\" is not a number");
        }
        String car = "car " + id;

        if (words.length != FIELDS) {
            throw new InvalidCarException(car + ": expected " + FIELDS + " fields, got " + words.length);
        }

        CarType type;
        try {
            type = CarType.valueOf(words[1]);
        } catch (IllegalArgumentException e) {
            throw new InvalidCarException(car + ": unknown type " + words[1]);
        }

        if (words[2].equals("null")) {
            throw new InvalidCarException(car + ": no passengers");
        }
        Passengers passengers;
        try {
            passengers = Passengers.valueOf(words[2]);
        } catch (IllegalArgumentException e) {
            throw new InvalidCarException(car + ": unknown passengers " + words[2]);
        }

        // Boolean.parseBoolean would turn any other word into false
        if (!words[3].equals("true") && !words[3].equals("false")) {
            throw new InvalidCarException(car + ": isDining must be true or false, got " + words[3]);
        }
        boolean isDining = words[3].equals("true");

        int consumption;
        try {
            consumption = Integer.parseInt(words[4]);
        } catch (NumberFormatException e) {
            throw new InvalidCarException(car + ": consumption \"" + words[4] + "\" is not a number");
        }
        if (consumption < 0) {
            throw new InvalidCarException(car + ": negative consumption " + consumption);
        }

        return new Car(id, type, passengers, isDining, consumption);
    }
}
