package lab3;

import logger.*;

import java.io.IOException;
import java.util.List;

public interface CarReader {
    // returns only the valid cars; the broken ones are logged and counted
    List<Car> readAll() throws IOException;

    int getRejected();

    // the reader is chosen from the file name, the rest of the program only knows CarReader
    static CarReader forFile(String path, Logger logger) {
        if (path.endsWith(".txt")) {
            return new LinesCarReader(path, logger);
        }
        throw new ConfigException("input = " + path + ": only .txt files are supported");
    }
}
