package lab3;

// one Stats object is given to every service, so two electric stations add to the same number
public class Stats {
    private int total;
    private int rejected;
    private int served;
    private int unserved;

    private int electric;
    private int gas;
    private int people;
    private int robots;
    private int diningPeople;
    private int diningRobots;
    private int consumptionElectric;
    private int consumptionGas;

    public void carRead() {
        total++;
    }

    public void carsRejected(int count) {
        total += count;
        rejected += count;
    }

    public void carUnserved() {
        unserved++;
    }

    public void carServed(Car car) {
        served++;
        if (car.passengers() == Passengers.PEOPLE) {
            people++;
        } else {
            robots++;
        }
    }

    public void refueled(Car car) {
        if (car.type() == CarType.ELECTRIC) {
            electric++;
            consumptionElectric += car.consumption();
        } else {
            gas++;
            consumptionGas += car.consumption();
        }
    }

    public void dined(Car car) {
        if (car.passengers() == Passengers.PEOPLE) {
            diningPeople++;
        } else {
            diningRobots++;
        }
    }

    private int getDining() {
        return diningPeople + diningRobots;
    }

    // same shape as the generator's stats.json (without SEED, the program does not know it)
    public String toJson() {
        return "{\n"
                + "    \"TOTAL\": " + total + ",\n"
                + "    \"REJECTED\": " + rejected + ",\n"
                + "    \"ELECTRIC\": " + electric + ",\n"
                + "    \"GAS\": " + gas + ",\n"
                + "    \"PEOPLE\": " + people + ",\n"
                + "    \"ROBOTS\": " + robots + ",\n"
                + "    \"DINING\": " + getDining() + ",\n"
                + "    \"NOT_DINING\": " + (served - getDining()) + ",\n"
                + "    \"DINING_BY\": {\"PEOPLE\": " + diningPeople + ", \"ROBOTS\": " + diningRobots + "},\n"
                + "    \"CONSUMPTION\": {\"ELECTRIC\": " + consumptionElectric + ", \"GAS\": " + consumptionGas + "}\n"
                + "}";
    }

    public String summary() {
        return "served " + served + ", rejected " + rejected + ", unserved " + unserved;
    }
}
