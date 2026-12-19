package etl.dlq;

import java.time.LocalDateTime;

public record ErrorRecord(LocalDateTime timestamp, int line, String rawData, String error) {
    public String[] toCsvRow() {
        return new String[]{timestamp.toString(), Integer.toString(line), rawData, error};
    }
}
