package lab1;

import logger.*;

public class Main {
    public static void main(String[] args) {
        System.out.println("Task 1: Formatter test");

        // non-static version: each formatter keeps its own format
        PatternFormatter f1 = new PatternFormatter(); // default format
        Formatter f2 = new PatternFormatter("%l | %m");
        System.out.println(f1.format("Test", LogLevel.INFO, "hello"));
        System.out.println(f2.format("Other", LogLevel.ERROR, "from f2"));
        System.out.println(f1.format("Test", LogLevel.WARN, "f1 still has its own format"));

        f1.setFormat("[%l] %r -> %m");              // changes only f1
        System.out.println(f1.format("Test", LogLevel.INFO, "random"));
        System.out.println(f2.format("Other", LogLevel.INFO, "f2 did not change"));

        Formatter f3 = new PatternFormatter("%n: %m");
        System.out.println(f3.format("Test", LogLevel.INFO, "Ratio is 100%n"));

        System.out.println();
        System.out.println("Task 2: composition");
        // Formatter.setFormat("[%l] %n: %m");
        Logger.setLevel(LogLevel.INFO);
        Logger own = new Logger("Own", new PatternFormatter(), new ConsoleSink());
        own.log(LogLevel.INFO, "I built my own formatter and sink");
        own.log(LogLevel.TRACE, "hidden: TRACE is below INFO");

        System.out.println();
        System.out.println("Task 2: aggregation");
        // Formatter sharedFormatter = new PatternFormatter();
        Formatter sharedFormatter = new PatternFormatter("[%l] %n: %m");
        ConsoleSink sharedSink = new ConsoleSink();
        Logger first = new Logger("First", sharedFormatter, sharedSink);
        Logger second = new Logger("Second", sharedFormatter, sharedSink);
        first.log(LogLevel.INFO, "I use the shared formatter and sink");
        second.log(LogLevel.WARN, "me too, same objects");

        // Sharing: static vs aggregation (example from the UML part)
        System.out.println();
        System.out.println("Sharing: static vs aggregation");
        PatternFormatter shared = new PatternFormatter("[%t] [%l] %n: %m");
        ConsoleSink console = new ConsoleSink();
        Logger parser = new Logger("Parser", shared, console);
        Logger manager = new Logger("Manager", shared, console);
        // different format, it is not shared, because special has its own Formatter object
        Logger special = new Logger("Special", new PatternFormatter("%l >> %m"), console);
        parser.info("parser and manager share one formatter");
        manager.info("same format as parser");
        special.info("special has its own format");

        // changing the shared formatter changes parser AND manager, but not special
        shared.setFormat("{%n} %m");
        parser.info("format changed for parser");
        manager.info("and for manager too");
        special.info("but not for special");

        // Bonus: % placeholders inside the message (varargs)
        System.out.println();
        System.out.println("Bonus: message placeholders");
        // Formatter.setFormat("[%l] %n: %m");
        Logger.setLevel(LogLevel.INFO);
        // Logger bonus = new Logger("Parentheses");
        Logger bonus = new Logger("Parentheses", new PatternFormatter("[%l] %n: %m"), new ConsoleSink());
        bonus.info("Pair found at % and %", 3, 7);                // normal case
        bonus.info("More % than % arguments: % %", "one", "two"); // extra % stay as they are
        bonus.info("More arguments than %", "one", "two", "three"); // extra arguments are ignored
        bonus.info("Progress: %%%", 50);                           // %% is a literal %
        bonus.info("Ratio is 100%n");                              // no arguments: % stays, same as in Task 1
        bonus.warn("Different types: %, %, %", 3.14, true, null);  // any Object works

        // the message is built only if the level passes the filter
        Object spy = new Object() {
            @Override
            public String toString() {
                System.out.println("   (toString was called, the message is being built)");
                return "spy";
            }
        };
        bonus.trace("hidden: % ", spy); // TRACE < INFO -> filtered, toString is NOT called
        bonus.info("shown: %", spy);    // INFO passes -> toString IS called

        System.out.println();
        System.out.println("Lab 1: parentheses validator");
        ParenthesesValidator validator = new ParenthesesValidator();

        // Formatter.setFormat("[%t] [%l] %n: %m");
        // not needed anymore: the validator's Logger("Parentheses") creates its own Formatter
        // with the default format "[%t] [%l] %n: %m"

        // 1) one input with TRACE level: we see every step
        System.out.println(" level = TRACE ");
        Logger.setLevel(LogLevel.TRACE);
        validator.isValid("(()");

        // 2) all test cases with INFO level: TRACE messages are hidden
        System.out.println();
        System.out.println(" level = INFO ");
        Logger.setLevel(LogLevel.INFO);

        String[] inputs    = { "())()",  ")((()))", "(",   "(())((()())())" };
        boolean[] expected = { false, false,     false, true };

        for (int i = 0; i < inputs.length; i++) {
            System.out.println("input: \"" + inputs[i] + "\"");
            boolean result = validator.isValid(inputs[i]);
            String status = (result == expected[i]) ? "PASS" : "FAIL";
            System.out.println(status + "  expected=" + expected[i] + "  got=" + result);
        }

        // extra credit: %r
        System.out.println();
        System.out.println("%r placeholder");
        // Formatter.setFormat("[%l] %r -> %m");
        Logger.setLevel(LogLevel.TRACE);
        // Logger demo = new Logger("Demo");
        Logger demo = new Logger("Demo", new PatternFormatter("[%l] %r -> %m"), new ConsoleSink());
        for (int i = 0; i < 3; i++) {
            demo.log(LogLevel.TRACE, "trace message");
            demo.log(LogLevel.INFO, "info message");
            demo.log(LogLevel.WARN, "warn message");
            demo.log(LogLevel.ERROR, "error message");
        }
    }
}
