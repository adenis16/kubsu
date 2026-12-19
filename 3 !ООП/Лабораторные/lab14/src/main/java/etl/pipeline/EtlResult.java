package etl.pipeline;

import java.util.Collections;
import java.util.Map;
import java.util.TreeMap;

public record EtlResult(int extracted, int transformed, int loaded, int errors, long durationMs,
                        Map<String, Integer> categoryStats) {
    public EtlResult {
        categoryStats = Collections.unmodifiableMap(new TreeMap<>(categoryStats));
    }

    public double successRate() {
        return extracted == 0 ? 0 : 100.0 * loaded / extracted;
    }
}
