import java.io.*;
import java.nio.file.*;
import java.util.*;

public class LogProcessor {

    public void processLogFile(Path logFile, LogAnalysisConfig config) throws Exception {
        List<LogEntry> buffer = new ArrayList<>();
        StatsAggregator stats = new StatsAggregator();
        try (BufferedReader br = Files.newBufferedReader(logFile)) {
            String line;
            while ((line = br.readLine()) != null) {
                Optional<LogEntry> optEntry = config.parser.parse(line);
                if (optEntry.isPresent()) {
                    LogEntry entry = optEntry.get();
                    buffer.add(entry);
                    stats.update(entry);
                    for (PatternAlertRule rule : config.alertRules) {
                        if (rule.matches(line)) config.alertDispatcher.dispatch(rule, entry);
                    }
                }
                if (buffer.size() > config.maxInMemorySamples) buffer.clear(); // tiết kiệm RAM
            }
        }
        config.exporter.export(buffer);
        stats.printReport();
    }

    public void startRealtimeMonitoring(Path logDir, LogAnalysisConfig config) throws Exception {
        Tailer tailer = new Tailer(logDir, config);
        tailer.start();
    }
}
