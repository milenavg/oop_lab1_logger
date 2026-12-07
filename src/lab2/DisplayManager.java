package lab2;

import logger.*;
import java.util.ArrayList;
import java.util.List;

// Shop: a shop assistant who is assigned some displays, compares them and sells them
// DisplayManager -> Display is aggregation (0..*): the displays are created outside,
// the manager only keeps references to them, and the same display can be in many lists
class DisplayManager {
    private final String name;
    private final List<Display> assignedDisplays = new ArrayList<>();
    private final Logger logger; // received from outside (aggregation), shared with other managers

    // Version without logger (before "Add loggers"):
    // public DisplayManager(String name) {
    //     this.name = name;
    // }

    public DisplayManager(String name, Logger logger) {
        this.name = name;
        this.logger = logger;
        // TRACE: a manager is created
        logger.trace("Manager created: %", name);
    }

    public String getName() {
        return name;
    }

    // used by the command parser to check BEFORE acting, so it can log the line number
    public boolean hasDisplay(Display d) {
        return assignedDisplays.contains(d);
    }

    public int getDisplayCount() {
        return assignedDisplays.size();
    }

    public Display tallest() {
        Display tallest = assignedDisplays.getFirst();
        for (Display d: assignedDisplays) {
            if (d.getheight() > tallest.getheight()) {
                tallest = d;
            }
        }
        return tallest;
    }

    // adds a display to the list (only the reference is stored, not a copy)
    public void assignDisplay(Display d) {
        // ERROR: there is nothing to assign
        if (d == null) {
            logger.error("% cannot be assigned a display that does not exist (null)", name);
            return;
        }
        // Before the command files: the duplicate was added, so the same display could be sold twice
        // if (assignedDisplays.contains(d)) {
        //     logger.warn("% already has %, it is now in the list twice", name, d.getModel());
        // }
        // WARN: suspicious: the same display assigned again -> ignored, so it can't be sold twice
        if (assignedDisplays.contains(d)) {
            logger.warn("% already has %, the second assignment is ignored", name, d.getModel());
            return;
        }
        assignedDisplays.add(d);
        // System.out.println(name + " was assigned " + d.getModel() + ".");
        // TRACE: a display is assigned
        logger.trace("% was assigned %", name, d.getModel());
    }

    // compares each display with the next one: 0 with 1, 1 with 2, ... until the end of the list
    public void assist() {
        System.out.println(name + " is helping you choose:");
        if (assignedDisplays.size() < 2) {
            // System.out.println(name + " has " + assignedDisplays.size()
            //         + " display(s), nothing to compare.");
            // WARN: not wrong, but the manager can't really help
            logger.warn("% has % display(s), nothing to compare", name, assignedDisplays.size());
            return;
        }
        for (int i = 0; i < assignedDisplays.size() - 1; i++) {
            Display current = assignedDisplays.get(i);
            Display next = assignedDisplays.get(i + 1);
            current.compareWithMonitor(next); // reuse of the Display methods
            System.out.println();
        }
    }

    // removes the display from the list and returns the reference to it
    // returns null if this manager does not have that display
    public Display buyDisplay(Display d) {
        // ERROR: nothing to buy
        if (d == null) {
            logger.error("Cannot buy from %: the display does not exist (null)", name);
            return null;
        }
        if (assignedDisplays.remove(d)) {
            // System.out.println("You bought " + d.getModel() + " from " + name + ".");
            // INFO: a display is bought
            logger.info("% was bought from %", d.getModel(), name);
            // WARN: not wrong, but suspicious: the manager has nothing left to sell
            if (assignedDisplays.isEmpty()) {
                logger.warn("% has 0 displays left after the purchase", name);
            }
            return d;
        }
        // System.out.println(name + " does not have " + d.getModel() + ", you can't buy it here.");
        // ERROR: the purchase failed
        logger.error("Cannot buy % from %: % does not have it", d.getModel(), name, name);
        return null;
    }

    // helper for testing: prints what the manager still has
    public void showDisplays() {
        System.out.print(name + " has " + assignedDisplays.size() + " display(s):");
        for (Display d : assignedDisplays) {
            System.out.print(" " + d.getModel());
        }
        System.out.println();
    }
}
