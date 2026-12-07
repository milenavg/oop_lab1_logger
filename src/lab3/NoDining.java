package lab3;

// Null Object: a station without a restaurant gets this instead of null,
// so the code never has to check "dining != null"
public class NoDining implements Dineable {
    @Override
    public boolean accepts(Passengers passengers) {
        return false;
    }

    @Override
    public void serveDinner(Car car) {
        // nothing to serve
    }
}
