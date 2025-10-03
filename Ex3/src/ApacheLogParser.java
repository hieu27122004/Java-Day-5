import java.time.LocalDateTime;
import java.util.Optional;

public class ApacheLogParser implements LogParser {
    @Override
    public Optional<LogEntry> parse(String line) {
        try {
            return Optional.of(new LogEntry(LocalDateTime.now(), "INFO", line));
        } catch (Exception e) {
            return Optional.empty();
        }
    }
}
