package lab3;

import logger.*;
import java.io.IOException;
import java.nio.file.NoSuchFileException;
import java.util.List;
import java.util.NoSuchElementException;

public class Main {
    // what CarStation will do on Day 7; with NoDining there is no "dining != null" check
    static boolean serve(Car car, Refuelable fuel, Dineable dining, Stats stats) {
        boolean canServe = fuel.accepts(car.type()) && (!car.isDining() || dining.accepts(car.passengers()));
        if (!canServe) {
            return false;
        }
        if (car.isDining()) {
            dining.serveDinner(car);
        }
        fuel.refuel(car);
        stats.carServed(car);
        return true;
    }

    // the same test for every queue: it only knows the Queue interface
    static void testQueue(String name, Queue<Integer> queue) {
        System.out.println(name + ":");
        for (int i = 1; i <= 5; i++) {
            try {
                queue.enqueue(i);
            } catch (QueueFullException e) {
                System.out.println("  enqueue " + i + " -> " + e.getMessage());
            }
        }
        System.out.println("  size = " + queue.size() + ", isFull = " + queue.isFull());

        StringBuilder order = new StringBuilder();
        order.append(queue.dequeue()).append(' ').append(queue.dequeue()).append(' ');
        queue.enqueue(6); // in CircularQueue this goes to the start of the array
        queue.enqueue(7);
        while (!queue.isEmpty()) {
            order.append(queue.dequeue()).append(' ');
        }
        System.out.println("  dequeued: " + order.toString().trim());

        try {
            queue.dequeue();
        } catch (NoSuchElementException e) {
            System.out.println("  dequeue on empty -> " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        System.out.println("Lab 3, Day 1: Sink interface");
        Logger.setLevel(LogLevel.INFO);
        Formatter day1Formatter = new PatternFormatter("[%t] [%l] %n: %m");

        Sink consoleSink = new ConsoleSink();
        Sink fileSink = new FileSink("app.log");
        Sink both = new MultiSink(List.of(consoleSink, fileSink));

        Logger toConsole = new Logger("Console", day1Formatter, consoleSink);
        Logger toFile = new Logger("File", day1Formatter, fileSink);
        Logger toBoth = new Logger("Main", day1Formatter, both);

        toConsole.info("only on the screen");
        toFile.info("only in app.log");
        toBoth.info("Hello");
        toBoth.warn("% is a Sink made of % sinks", "MultiSink", 2);

        Sink nested = new MultiSink(List.of(both, new FileSink("app-copy.log")));
        new Logger("Nested", day1Formatter, nested).info("screen, app.log and app-copy.log");

        System.out.println();
        System.out.println("Lab 3, Day 2: Formatter interface");
        Formatter pattern = new PatternFormatter("[%t] [%l] %n: %m");
        Formatter json = new JsonFormatter();

        Logger patternLogger = new Logger("Dispatcher", pattern, consoleSink);
        Logger jsonLogger = new Logger("Dispatcher", json, consoleSink);
        patternLogger.error("No station for car %", 7);
        jsonLogger.error("No station for car %", 7);

        jsonLogger.warn("Car % says \"hi\" from C:\\cars", 12);
        jsonLogger.info("two\nlines");

        new Logger("Station", json, new FileSink("app.json.log")).info("JSON in a file");

        System.out.println();
        System.out.println("Lab 3, Day 3: logger from a config file");
        Config config = StationApp.loadConfigOrExit("data/lab3/logger.conf");
        LoggerFactory factory = new LoggerFactory(config);
        Logger configLogger = factory.create("Dispatcher");
        configLogger.trace("hidden if log.level is INFO");
        configLogger.info("built from logger.conf");
        configLogger.error("No station for car %", 7);

        System.out.println();
        System.out.println("Lab 3, Day 4: reading cars");
        Logger readerLog = factory.create("CarReader");
        String input = config.getOr("input", "data/lab3/cars.txt");
        CarReader carReader = CarReader.forFile(input, readerLog);
        try {
            List<Car> cars = carReader.readAll();
            readerLog.info("% valid car(s), % rejected", cars.size(), carReader.getRejected());
        } catch (NoSuchFileException e) {
            readerLog.error("input file \"%\" does not exist", input);
        } catch (IOException e) {
            readerLog.error("cannot read \"%\": %", input, e.getMessage());
        }

        System.out.println();
        System.out.println("Lab 3, Day 5: three queues");
        testQueue("CircularQueue", new CircularQueue<>(3));
        testQueue("LinkedQueue", new LinkedQueue<>());
        testQueue("ArrayQueue", new ArrayQueue<>(2));

        Queue<String> words = new ArrayQueue<>(1);
        for (String w : List.of("first", "in", "first", "out")) {
            words.enqueue(w);
        }
        StringBuilder sentence = new StringBuilder();
        while (!words.isEmpty()) {
            sentence.append(words.dequeue()).append(' ');
        }
        System.out.println("ArrayQueue<String>: " + sentence.toString().trim());

        System.out.println();
        System.out.println("Lab 3, Day 6: fuel, food and nothing");
        Logger.setLevel(LogLevel.TRACE);
        Stats stats = new Stats();
        Logger serviceLog = factory.create("Service");

        Refuelable northFuel = new ElectricStation(stats, serviceLog);
        Dineable northDining = new PeopleDinner(stats, serviceLog);
        Refuelable expressFuel = new GasStation(stats, serviceLog);
        Dineable expressDining = new NoDining();

        List<Car> demoCars = List.of(
                new Car(1, CarType.ELECTRIC, Passengers.PEOPLE, true, 20),
                new Car(2, CarType.ELECTRIC, Passengers.ROBOTS, false, 15),
                new Car(3, CarType.GAS, Passengers.ROBOTS, true, 30),
                new Car(4, CarType.GAS, Passengers.PEOPLE, false, 40),
                new Car(5, CarType.ELECTRIC, Passengers.ROBOTS, true, 25));

        for (Car car : demoCars) {
            stats.carRead();
            if (!serve(car, northFuel, northDining, stats) && !serve(car, expressFuel, expressDining, stats)) {
                stats.carUnserved();
                serviceLog.error("No station for car %", car.id());
            }
        }
        System.out.println(stats.toJson());
        System.out.println(stats.summary());

        System.out.println();
        System.out.println("Lab 3, Day 7: CarStation and StationFactory");
        Stats day7Stats = new Stats();
        CarStation north = new CarStation("north",
                new CircularQueue<>(8),
                new ElectricStation(day7Stats, serviceLog),
                new PeopleDinner(day7Stats, serviceLog),
                day7Stats, serviceLog);
        north.addCar(demoCars.get(0));
        north.addCar(demoCars.get(1));
        north.serveCars();

        StationFactory stationFactory = new StationFactory(day7Stats, factory);
        List<CarStation> stations = stationFactory.createAll(StationApp.loadConfigOrExit("data/lab3/stations-good.conf"));
        for (Car car : demoCars) {
            for (CarStation station : stations) {
                if (station.canServe(car) && !station.isFull()) {
                    station.addCar(car);
                    break;
                }
            }
        }
        for (CarStation station : stations) {
            station.serveCars();
        }
        System.out.println(day7Stats.summary());

        System.out.println();
        System.out.println("Lab 3, Day 8: the dispatcher");
        Logger.setLevel(LogLevel.INFO);
        Config goodConfig = StationApp.loadConfigOrExit("data/lab3/stations-good.conf");
        Stats day8Stats = new Stats();
        Logger dispatcherLog = factory.create("Dispatcher");
        List<CarStation> goodStations = new StationFactory(day8Stats, factory).createAll(goodConfig);
        Dispatcher dispatcher = new Dispatcher(goodStations, StationApp.readServeEvery(goodConfig, dispatcherLog), dispatcherLog);

        String day8Input = goodConfig.getOr("input", "data/lab3/cars.txt");
        CarReader day8Reader = CarReader.forFile(day8Input, factory.create("CarReader"));
        try {
            List<Car> day8Cars = day8Reader.readAll();
            day8Stats.carsRejected(day8Reader.getRejected());
            for (Car car : day8Cars) {
                day8Stats.carRead();
                try {
                    dispatcher.dispatch(car);
                } catch (NoStationException e) {
                    day8Stats.carUnserved();
                    dispatcherLog.error("No station: %", e.getMessage());
                }
            }
            dispatcher.finish();
            System.out.println(day8Stats.toJson());
            System.out.println(day8Stats.summary());
        } catch (IOException e) {
            dispatcherLog.error("cannot read \"%\": %", day8Input, e.getMessage());
        }
    }
}
