package lab1;

import logger.*;

class ParenthesesValidator {
    private final Logger logger = new Logger("Parentheses", new PatternFormatter(), new ConsoleSink());
    public boolean isValid(String input) {
        int open = 0; // the number of "(" that are still waiting for match

        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);

            if (c == '(') {
                open++;
                // logger.log(LogLevel.TRACE, "Found '(' at position " + i + ", open = " + open);
                logger.trace("Found '(' at position %, open = %", i, open);
            } else if (c == ')') {
                if (open == 0) {
                    // logger.log(LogLevel.WARN, "Found ')' at position " + i + " but no '(' is open");
                    // logger.log(LogLevel.ERROR, "\"" + input + "\" is invalid: ')' at position " + i + " has no matching '('");
                    logger.warn("Found ')' at position % but no '(' is open", i);
                    logger.error("\"%\" is invalid: ')' at position % has no matching '('", input, i);
                    logResult(input, false);
                    return false;
                }
                open--;
                // logger.log(LogLevel.INFO, "Found matching pair, ')' at position " + i);
                logger.info("Found matching pair, ')' at position %", i);
            }
        }

        if (open != 0) {
            // logger.log(LogLevel.ERROR, "\"" + input + "\" is invalid: " + open + " '(' never closed");
            logger.error("\"%\" is invalid: % '(' never closed", input, open);
            logResult(input, false);
            return false;
        }

        logResult(input, true);
        return true;
    }

    private void logResult(String input, boolean valid) {
        // logger.log(LogLevel.INFO, "Result: \"" + input + "\" is " + (valid ? "valid" : "invalid"));
        logger.info("Result: \"%\" is %", input, valid ? "valid" : "invalid");
    }
}
