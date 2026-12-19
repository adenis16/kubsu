package etl.dlq;

import com.opencsv.CSVWriter;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;

public class DeadLetterQueue {
    private final Path path;

    public DeadLetterQueue(Path path) {
        this.path = path;
    }

    public void write(List<ErrorRecord> errors) throws IOException {
        Files.createDirectories(path.toAbsolutePath().getParent());
        boolean headerNeeded = Files.notExists(path) || Files.size(path) == 0;
        try (CSVWriter writer = new CSVWriter(Files.newBufferedWriter(path,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND))) {
            if (headerNeeded) {
                writer.writeNext(new String[]{"timestamp", "line", "raw_data", "error"}, false);
            }
            for (ErrorRecord error : errors) {
                writer.writeNext(error.toCsvRow(), false);
            }
            writer.flush();
            if (writer.checkError()) {
                throw new IOException("Ошибка записи в " + path, writer.getException());
            }
        }
    }
}
