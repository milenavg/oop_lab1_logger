package lab3;

import logger.*;

// knows only the interfaces: which queue, fuel or restaurant it has is decided by StationFactory
public class CarStation {
    private final String name;
    private final Queue<Car> queue;
    private final Refuelable fuel;
    private final Dineable dining;
    private final Stats stats;
    private final Logger logger;

    public CarStation(String name, Queue<Car> queue, Refuelable fuel, Dineable dining, Stats stats, Logger logger) {
        this.name = name;
        this.queue = queue;
        this.fuel = fuel;
        this.dining = dining;
        this.stats = stats;
        this.logger = logger;
    }

    public String getName() {
        return name;
    }

    // a car that does not dine can go to any station with the right fuel
    public boolean canServe(Car car) {
        return fuel.accepts(car.type()) && (!car.isDining() || dining.accepts(car.passengers()));
    }

    public boolean isFull() {
        return queue.isFull();
    }

    public void addCar(Car car) {
        queue.enqueue(car);
        logger.trace("Car % added to the queue of % (% waiting)", car.id(), name, queue.size());
    }

    public void serveCars() {
        int count = 0;
        while (!queue.isEmpty()) {
            Car car = queue.dequeue();
            if (car.isDining()) {
                dining.serveDinner(car);
            }
            fuel.refuel(car);
            stats.carServed(car);
            count++;
        }
        if (count > 0) {
            logger.info("Station % served % car(s)", name, count);
        }
    }
}
