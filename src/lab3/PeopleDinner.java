package lab3;

import logger.*;

public class PeopleDinner implements Dineable {
    private final Stats stats;
    private final Logger logger;

    public PeopleDinner(Stats stats, Logger logger) {
        this.stats = stats;
        this.logger = logger;
    }

    @Override
    public boolean accepts(Passengers passengers) {
        return passengers == Passengers.PEOPLE;
    }

    @Override
    public void serveDinner(Car car) {
        if (!accepts(car.passengers())) {
            throw new IllegalArgumentException("car " + car.id() + " carries " + car.passengers() + ", not PEOPLE");
        }
        stats.dined(car);
        logger.trace("Serving dinner to people in car %", car.id());
    }
}
