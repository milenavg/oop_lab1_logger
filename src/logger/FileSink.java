package logger;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public class FileSink implements Sink {
    private final Path path;

    public FileSink(String fileName) {
        this.path = Path.of(fileName);
    }

    @Override
    public void write(String line) {
        try {
            Files.writeString(path, line + System.lineSeparator(),
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            // logging must never crash the program
            System.err.println("FileSink: could not write to \"" + path + "\": " + e.getMessage());
        }
    }
}
