package lab3;

import logger.*;

import java.util.List;

public class Dispatcher {
    private final List<CarStation> stations;
    private final int serveEvery;
    private final Logger logger;
    private int carsSinceServe = 0;

    public Dispatcher(List<CarStation> stations, int serveEvery, Logger logger) {
        if (serveEvery <= 0) {
            throw new IllegalArgumentException("serveEvery must be greater than 0, got " + serveEvery);
        }
        this.stations = List.copyOf(stations);
        this.serveEvery = serveEvery;
        this.logger = logger;
    }

    // every car counts for serve.every, even one without a station, so full queues get emptied
    public void dispatch(Car car) throws NoStationException {
        try {
            sendToStation(car);
        } finally {
            carsSinceServe++;
            if (carsSinceServe == serveEvery) {
                serveAll();
            }
        }
    }

    // the first station, in the order of the config, that can serve the car and is not full
    private void sendToStation(Car car) throws NoStationException {
        boolean sawFull = false;
        for (CarStation station : stations) {
            if (!station.canServe(car)) {
                continue;
            }
            if (station.isFull()) {
                logger.warn("Station % is full, car % tries the next one", station.getName(), car.id());
                sawFull = true;
                continue;
            }
            station.addCar(car);
            return;
        }
        String reason = sawFull ? "every station that can serve it is full" : "no station can serve it";
        throw new NoStationException("car " + car.id() + " (" + car.type() + ", " + car.passengers()
                + (car.isDining() ? ", dining" : "") + "): " + reason);
    }

    // no more cars: serve the ones still waiting
    public void finish() {
        serveAll();
    }

    private void serveAll() {
        for (CarStation station : stations) {
            station.serveCars();
        }
        carsSinceServe = 0;
    }
}
