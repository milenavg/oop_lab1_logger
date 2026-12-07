package lab2;

import logger.*;
import java.util.ArrayList;
import java.util.List;

public class Main {
    
    // the created managers and displays
    static List<DisplayManager> managers = new ArrayList<>();
    static List<Display> displays = new ArrayList<>();

    // set in main, with the shared formatter and sink
    static Logger shopParserLogger;   // problems in the file itself
    static Logger shopManagerLogger;  // given to every manager that is created
    static Logger shopDisplayLogger;  // given to every display that is created

    // Error handling:
    //  ERROR = the line can't be executed: unknown command, missing/extra word, not a number,
    //          value <= 0, manager/display does not exist, buying a display the manager does not have
    //  WARN  = the line is strange, but nothing is broken and the shop stays correct:
    //          MANAGER/DISPLAY that already exists (the object the file wants is already there),
    //          the same display assigned twice to a manager, ASSIST with fewer than 2 displays
    //  Every ERROR/WARN contains the line number; the line is skipped and the next one runs.

    // safety net: whatever happens inside one line, the program never crashes
    static void parseCommandSafely(String line, int lineNumber) {
        try {
            parseCommand(line, lineNumber);
        } catch (Exception e) {
            shopParserLogger.error("line %: unexpected problem (%), the line is skipped", lineNumber, e);
        }
    }

    // takes ONE line, splits it into words and runs the right action
    static void parseCommand(String line, int lineNumber) {
        String trimmed = line.trim();
        // empty line or comment: nothing to do
        if (trimmed.isEmpty() || trimmed.startsWith("#")) {
            return;
        }

        String[] words = trimmed.split("\\s+");   // one or more spaces between words
        String command = words[0].toUpperCase();  // commands are not case-sensitive

        switch (command) {
            case "MANAGER" -> createManager(words, lineNumber);
            case "DISPLAY" -> createDisplay(words, lineNumber);
            case "ASSIGN" -> assign(words, lineNumber);
            case "COMPARE" -> compare(words, lineNumber);
            case "ASSIST" -> assist(words, lineNumber);
            case "BUY" -> buy(words, lineNumber);
            default -> shopParserLogger.error("line %: unknown command \"%\"", lineNumber, words[0]);
        }
    }

    // ASSIGN model manager
    // the display already exists (created by DISPLAY), the manager only receives a reference -> aggregation
    static void assign(String[] words, int lineNumber) {
        if (!hasArguments(words, 2, "ASSIGN model manager", lineNumber)) {
            return;
        }
        Display d = displayOrError(words[1], lineNumber);
        DisplayManager m = managerOrError(words[2], lineNumber);
        if (d == null || m == null) {
            return;
        }
        // WARN: not broken, the manager already has it -> the line is skipped
        if (m.hasDisplay(d)) {
            shopParserLogger.warn("line %: % already has %, the second ASSIGN is ignored",
                    lineNumber, m.getName(), d.getModel());
            return;
        }
        m.assignDisplay(d);
    }

    // COMPARE model1 model2
    static void compare(String[] words, int lineNumber) {
        if (!hasArguments(words, 2, "COMPARE model1 model2", lineNumber)) {
            return;
        }
        Display a = displayOrError(words[1], lineNumber);
        Display b = displayOrError(words[2], lineNumber);
        if (a != null && b != null) {
            a.compareWithMonitor(b);
        }
    }

    // ASSIST manager
    static void assist(String[] words, int lineNumber) {
        if (!hasArguments(words, 1, "ASSIST manager", lineNumber)) {
            return;
        }
        DisplayManager m = managerOrError(words[1], lineNumber);
        // if (m != null) {
        //     m.assist(); // WARN inside if there is nothing to compare
        // }
        if (m == null) {
            return;
        }
        // WARN: the command is correct, the manager exists, there is just nothing to compare
        if (m.getDisplayCount() < 2) {
            shopParserLogger.warn("line %: % has % display(s), there is nothing to compare",
                    lineNumber, m.getName(), m.getDisplayCount());
            return;
        }
        m.assist();
    }

    // BUY model manager
    static void buy(String[] words, int lineNumber) {
        if (!hasArguments(words, 2, "BUY model manager", lineNumber)) {
            return;
        }
        Display d = displayOrError(words[1], lineNumber);
        DisplayManager m = managerOrError(words[2], lineNumber);
        // if (d != null && m != null) {
        //     m.buyDisplay(d); // INFO if bought, ERROR if the manager does not have it
        // }
        if (d == null || m == null) {
            return;
        }
        // ERROR: the display exists, but it is not assigned to this manager (or was already sold)
        if (!m.hasDisplay(d)) {
            shopParserLogger.error("line %: cannot buy % from %, it is not assigned to % (or was already sold)",
                    lineNumber, d.getModel(), m.getName(), m.getName());
            return;
        }
        m.buyDisplay(d); // INFO, and WARN if the manager is left with 0 displays
    }

    // findDisplay + ERROR with the line number if it does not exist
    static Display displayOrError(String model, int lineNumber) {
        Display d = findDisplay(model);
        if (d == null) {
            shopParserLogger.error("line %: display % does not exist", lineNumber, model);
        }
        return d;
    }

    // findManager + ERROR with the line number if it does not exist
    static DisplayManager managerOrError(String name, int lineNumber) {
        DisplayManager m = findManager(name);
        if (m == null) {
            // names are case-sensitive: give a hint if only the capital letters are different
            String hint = "";
            for (DisplayManager existing : managers) {
                if (existing.getName().equalsIgnoreCase(name)) {
                    hint = " (did you mean " + existing.getName() + "? names are case-sensitive)";
                }
            }
            shopParserLogger.error("line %: manager % does not exist%", lineNumber, name, hint);
        }
        return m;
    }

    // MANAGER name
    static void createManager(String[] words, int lineNumber) {
        if (!hasArguments(words, 1, "MANAGER name", lineNumber)) {
            return;
        }
        String name = words[1];
        // if (findManager(name) != null) {
        //     shopParserLogger.error("line %: manager % already exists, the line is ignored", lineNumber, name);
        //     return;
        // }
        // WARN: the manager the file wants already exists, nothing is lost -> the line is skipped
        // (creating a second Carol would make "Carol" ambiguous, so we keep the first one)
        if (findManager(name) != null) {
            shopParserLogger.warn("line %: manager % already exists, the line is ignored", lineNumber, name);
            return;
        }
        managers.add(new DisplayManager(name, shopManagerLogger));
    }

    // DISPLAY model width height ppi
    static void createDisplay(String[] words, int lineNumber) {
        if (!hasArguments(words, 4, "DISPLAY model width height ppi", lineNumber)) {
            return;
        }
        String model = words[1];
        // if (findDisplay(model) != null) {
        //     shopParserLogger.error("line %: display % already exists, the line is ignored", lineNumber, model);
        //     return;
        // }
        // WARN: same reason as for MANAGER, the display already exists, the first one is kept
        if (findDisplay(model) != null) {
            shopParserLogger.warn("line %: display % already exists, the line is ignored", lineNumber, model);
            return;
        }
        int width, height;
        float ppi;
        try {
            width = Integer.parseInt(words[2]);
            height = Integer.parseInt(words[3]);
            ppi = Float.parseFloat(words[4]);
        } catch (NumberFormatException e) {
            // "abc" instead of a number, or a number too big for an int
            shopParserLogger.error("line %: display % has a value that is not a valid number (%)",
                    lineNumber, model, e.getMessage());
            return;
        }
        // Float.parseFloat also accepts the words "NaN" and "Infinity": they are not real sizes
        if (Float.isNaN(ppi) || Float.isInfinite(ppi)) {
            shopParserLogger.error("line %: display % has an invalid ppi (%)", lineNumber, model, words[4]);
            return;
        }
        // checked here too, so the ERROR has the line number (the constructor would throw)
        if (width <= 0 || height <= 0 || ppi <= 0) {
            shopParserLogger.error("line %: display % must have width, height and ppi greater than 0 (got %x% at % ppi)",
                    lineNumber, model, width, height, ppi);
            return;
        }
        displays.add(new Display(model, width, height, ppi, shopDisplayLogger));
    }

    // checks how many words come after the command; logs an ERROR if the number is wrong
    static boolean hasArguments(String[] words, int expected, String usage, int lineNumber) {
        int given = words.length - 1;
        if (given != expected) {
            shopParserLogger.error("line %: % expects % argument(s) but got % (usage: %)",
                    lineNumber, words[0], expected, given, usage);
            return false;
        }
        return true;
    }

    // finds a manager by name with a simple loop; null if there is none
    static DisplayManager findManager(String name) {
        for (DisplayManager m : managers) {
            if (m.getName().equals(name)) {
                return m;
            }
        }
        return null;
    }

    // finds a display by model with a simple loop; null if there is none
    static Display findDisplay(String model) {
        for (Display d : displays) {
            if (d.getModel().equals(model)) {
                return d;
            }
        }
        return null;
    }

    public static void main(String[] args) {
        System.out.println("Shop: Display test");

        // Shop loggers
        Logger.setLevel(LogLevel.TRACE);
        PatternFormatter shopFormatter = new PatternFormatter("[%t] [%l] %n: %m");
        ConsoleSink shopSink = new ConsoleSink();
        Logger displayLogger = new Logger("Display", shopFormatter, shopSink);
        Logger managerLogger = new Logger("Manager", shopFormatter, shopSink);

        // Display samsung = new Display("Samsung-Odyssey-G5", 2560, 1440, 93.0f);       // ~31.6"
        // Display iphone = new Display("iPhone-15-Pro", 2556, 1179, 460.0f);           // ~6.1"
        // Display neoG9 = new Display("Samsung-Odyssey-Neo-G9", 7680, 2160, 140.0f);   // ~57.0"
        Display samsung = new Display("Samsung-Odyssey-G5", 2560, 1440, 93.0f, displayLogger);      // ~31.6"
        Display iphone = new Display("iPhone-15-Pro", 2556, 1179, 460.0f, displayLogger);          // ~6.1"
        Display neoG9 = new Display("Samsung-Odyssey-Neo-G9", 7680, 2160, 140.0f, displayLogger);  // ~57.0"
        System.out.println();

        samsung.compareWithMonitor(iphone);   // trade-off: samsung bigger, iphone sharper
        System.out.println();
        samsung.compareWithMonitor(neoG9);    // neoG9 is bigger AND sharper
        System.out.println();
        neoG9.compareWithMonitor(iphone);     // trade-off
        System.out.println();
        samsung.compareWithMonitor(samsung);  // same display: equivalent

        // Shop: DisplayManager test
        System.out.println();
        System.out.println("Shop: DisplayManager test");
        // Display macbook = new Display("MacBook-Air-13", 2560, 1664, 224.0f);   // ~13.6"
        Display macbook = new Display("MacBook-Air-13", 2560, 1664, 224.0f, displayLogger);   // ~13.6"

        // DisplayManager ana = new DisplayManager("Ana");
        // DisplayManager bob = new DisplayManager("Bob");
        DisplayManager ana = new DisplayManager("Ana", managerLogger);
        DisplayManager bob = new DisplayManager("Bob", managerLogger);

        // the SAME samsung object is assigned to both managers
        ana.assignDisplay(samsung);
        ana.assignDisplay(iphone);
        ana.assignDisplay(neoG9);
        bob.assignDisplay(samsung);
        bob.assignDisplay(macbook);

        System.out.println();
        ana.assist();
        bob.assist();

        // buy the shared display from Ana
        Display bought = ana.buyDisplay(samsung);
        System.out.println("bought == samsung ? " + (bought == samsung)); // same object, not a copy

        // what they still have?
        ana.showDisplays();
        bob.showDisplays();

        // buying something a manager does not have
        bob.buyDisplay(iphone);

        // Shop: logging of suspicious (WARN) and failing (ERROR)
        System.out.println();
        System.out.println("Shop: WARN and ERROR events");
        DisplayManager cara = new DisplayManager("Cara", managerLogger);
        cara.assignDisplay(macbook);
        cara.assignDisplay(macbook); // WARN: same display twice -> ignored
        cara.assignDisplay(null); // ERROR: nothing to assign
        cara.buyDisplay(macbook); // INFO + WARN: 0 left after the purchase
        cara.buyDisplay(macbook); // ERROR: Cara has no macbook anymore
        cara.assist(); // WARN: nothing to compare

        try {
            new Display("Broken-Monitor", 0, 1080, 90.0f, displayLogger); // ERROR: invalid values
        } catch (IllegalArgumentException e) {
            System.out.println("Display was not created: " + e.getMessage());
        }

        // Shop: CommandReader
        System.out.println();
        System.out.println("Shop: CommandReader");
        Logger readerLogger = new Logger("CommandReader", shopFormatter, shopSink);

        String commandFile = (args.length > 0) ? args[0] : "data/lab2/shop-monday.txt";
        CommandReader reader = new CommandReader(commandFile, readerLogger);
        List<String> lines = reader.readLines();

        // today: just print the lines with their line numbers (starting from 1)
        for (int i = 0; i < lines.size(); i++) {
            System.out.println((i + 1) + ": " + lines.get(i));
        }

        // a file that does not exist: ERROR, empty list, the program continues normally
        CommandReader missing = new CommandReader("no-such-file.txt", readerLogger);
        List<String> none = missing.readLines();
        System.out.println("Lines read from the missing file: " + none.size());

        // Shop: driven by the command files
        // the SAME shared formatter gets a new format -> every shop logger changes at once
        shopFormatter.setFormat("[%l] %n: %m");
        Logger parserLogger = new Logger("Parser", shopFormatter, shopSink);

        // with an argument: only that file; without: Monday and Tuesday
        // String[] commandFiles = { commandFile };
        // String[] commandFiles = (args.length > 0)
        //         ? new String[] { args[0] }
        //         : new String[] { "data/lab2/shop-monday.txt", "data/lab2/shop-tuesday.txt" };
        String[] commandFiles = (args.length > 0)
                ? new String[] { args[0] }
                : new String[] { "data/lab2/shop-monday.txt", "data/lab2/shop-tuesday.txt", "data/lab2/shop-wednesday.txt" };

        // the parser uses the same shared formatter and sink
        shopParserLogger = parserLogger;
        shopManagerLogger = managerLogger;
        shopDisplayLogger = displayLogger;

        // run ALL files with different minimum levels:
        //  TRACE -> everything
        //  INFO  -> no TRACE (no "created" / "assigned" messages)
        //  ERROR -> only ERROR (no TRACE, INFO or WARN)
        // the results of COMPARE / ASSIST are not log messages (System.out), so they always appear
        LogLevel[] levels = { LogLevel.TRACE, LogLevel.INFO, LogLevel.ERROR };

        for (LogLevel minLevel : levels) {
            Logger.setLevel(minLevel); // static: one level for ALL loggers
            System.out.println();
            System.out.println("Shop with level " + minLevel);

            for (String file : commandFiles) {
                System.out.println();
                System.out.println("Shop: running " + file + " (level " + minLevel + ")");
                List<String> commands = new CommandReader(file, readerLogger).readLines();

                // a new day: start with empty lists
                managers.clear();
                displays.clear();

                for (int i = 0; i < commands.size(); i++) {
                    // parseCommand(commands.get(i), i + 1); // line numbers start from 1
                    parseCommandSafely(commands.get(i), i + 1); // never crashes because of one line
                }

                // what was created today
                System.out.print("Managers:");
                for (DisplayManager m : managers) {
                    System.out.print(" " + m.getName());
                }
                System.out.println();
                System.out.print("Displays:");
                for (Display d : displays) {
                    System.out.print(" " + d.getModel());
                }
                System.out.println();
            }
        }
    }
}
