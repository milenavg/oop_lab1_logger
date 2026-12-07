package lab3;

import logger.*;

public class ElectricStation implements Refuelable {
    private final Stats stats;
    private final Logger logger;

    public ElectricStation(Stats stats, Logger logger) {
        this.stats = stats;
        this.logger = logger;
    }

    @Override
    public boolean accepts(CarType type) {
        return type == CarType.ELECTRIC;
    }

    @Override
    public void refuel(Car car) {
        if (!accepts(car.type())) {
            throw new IllegalArgumentException("car " + car.id() + " is " + car.type() + ", not ELECTRIC");
        }
        stats.refueled(car);
        logger.trace("Refueling electric car % (% kWh)", car.id(), car.consumption());
    }
}
