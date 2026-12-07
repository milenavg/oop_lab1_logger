package lab2;

import logger.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

// Shop: reads the command file and returns its lines
class CommandReader {
    private final String path;
    private final Logger logger;

    public CommandReader(String path, Logger logger) {
        this.path = path;
        this.logger = logger;
    }

    // returns all lines of the file
    // if the file is missing or can't be read: logs an ERROR and returns an EMPTY list (no crash)
    public List<String> readLines() {
        Path file = Path.of(path);

        if (!Files.isRegularFile(file)) {
            logger.error("Command file \"%\" does not exist", path);
            return new ArrayList<>();
        }

        try {
            List<String> lines = Files.readAllLines(file);
            logger.info("Read % line(s) from \"%\"", lines.size(), path);
            return lines;
        } catch (IOException e) {
            // the file exists, but something went wrong while reading it (no permission, etc.)
            logger.error("Could not read \"%\": %", path, e.getMessage());
            return new ArrayList<>();
        }
    }
}
