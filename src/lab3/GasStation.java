package lab3;

import logger.*;

public class GasStation implements Refuelable {
    private final Stats stats;
    private final Logger logger;

    public GasStation(Stats stats, Logger logger) {
        this.stats = stats;
        this.logger = logger;
    }

    @Override
    public boolean accepts(CarType type) {
        return type == CarType.GAS;
    }

    @Override
    public void refuel(Car car) {
        if (!accepts(car.type())) {
            throw new IllegalArgumentException("car " + car.id() + " is " + car.type() + ", not GAS");
        }
        stats.refueled(car);
        logger.trace("Refueling gas car % (% l)", car.id(), car.consumption());
    }
}
