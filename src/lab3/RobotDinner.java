package lab3;

import logger.*;

public class RobotDinner implements Dineable {
    private final Stats stats;
    private final Logger logger;

    public RobotDinner(Stats stats, Logger logger) {
        this.stats = stats;
        this.logger = logger;
    }

    @Override
    public boolean accepts(Passengers passengers) {
        return passengers == Passengers.ROBOTS;
    }

    @Override
    public void serveDinner(Car car) {
        if (!accepts(car.passengers())) {
            throw new IllegalArgumentException("car " + car.id() + " carries " + car.passengers() + ", not ROBOTS");
        }
        stats.dined(car);
        logger.trace("Serving dinner to robots in car %", car.id());
    }
}
