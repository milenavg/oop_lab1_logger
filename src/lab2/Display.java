package lab2;

import logger.*;

class Display {
    private final String model;
    private final int width;
    private final int height;
    private final float ppi;
    public int getheight(){
            return height; };
    private final Logger logger; // received from outside (aggregation), shared with other displays

    // two values closer than this are considered equal (float/double are not exact)
    private static final double EPSILON = 0.05;

    public Display(String model, int width, int height, float ppi, Logger logger) {
        this.logger = logger;
        // ERROR: a display with zero/negative values can't exist (the diagonal would divide by 0)
        if (width <= 0 || height <= 0 || ppi <= 0) {
            logger.error("Cannot create display %: invalid values %x% at % ppi", model, width, height, ppi);
            throw new IllegalArgumentException("Invalid display values for " + model);
        }
        this.model = model;
        this.width = width;
        this.height = height;
        this.ppi = ppi;
        // TRACE: a display is created
        logger.trace("Display created: % (%x%, % ppi, %\")", model, width, height, ppi,
                String.format("%.1f", getDiagonal()));
    }

    public String getModel() {
        return model;
    }

    // physical diagonal in inches: sqrt(width^2 + height^2) / ppi
    public double getDiagonal() {
        return Math.sqrt((double) width * width + (double) height * height) / ppi;
    }

    // 1 if a is bigger, -1 if a is smaller, 0 if they are (almost) equal
    private static int compareValues(double a, double b) {
        if (Math.abs(a - b) < EPSILON) {
            return 0;
        }
        return a > b ? 1 : -1;
    }

    // compares the physical size of the screens
    // returns 1 if this is bigger, -1 if smaller, 0 if the same size
    public int compareSize(Display other) {
        double mine = this.getDiagonal();
        double theirs = other.getDiagonal();
        int result = compareValues(mine, theirs);

        String me = String.format("%s (%.1f\")", this.model, mine);
        String them = String.format("%s (%.1f\")", other.model, theirs);

        if (result > 0) {
            System.out.println(me + " is bigger than " + them + ".");
        } else if (result < 0) {
            System.out.println(me + " is smaller than " + them + ".");
        } else {
            System.out.println(me + " is the same size as " + them + ".");
        }
        return result;
    }

    // compares the sharpness (ppi)
    // returns 1 if this is sharper, -1 if less sharp, 0 if equally sharp
    public int compareSharpness(Display other) {
        int result = compareValues(this.ppi, other.ppi);

        String me = String.format("%s (%.1f ppi)", this.model, this.ppi);
        String them = String.format("%s (%.1f ppi)", other.model, other.ppi);

        if (result > 0) {
            System.out.println(me + " is sharper than " + them + ".");
        } else if (result < 0) {
            System.out.println(me + " is less sharp than " + them + ".");
        } else {
            System.out.println(me + " is as sharp as " + them + ".");
        }
        return result;
    }

    public void compareWithMonitor(Display other) {
        System.out.println("Comparing " + this.model + " with " + other.model + ":");
        int size = compareSize(other);
        int sharpness = compareSharpness(other);

        String verdict;
        if (size == 0 && sharpness == 0) {
            verdict = "they are equivalent, pick the one you like more.";
        } else if (size >= 0 && sharpness >= 0) {
            verdict = this.model + " is better: it is not smaller and not less sharp.";
        } else if (size <= 0 && sharpness <= 0) {
            verdict = other.model + " is better: it is not smaller and not less sharp.";
        } else if (size > 0) {
            verdict = "it is a trade-off: " + this.model + " is bigger, but "
                    + other.model + " is sharper.";
        } else {
            verdict = "it is a trade-off: " + other.model + " is bigger, but "
                    + this.model + " is sharper.";
        }
        System.out.println("Verdict: " + verdict);
    }
}
