import java.time.LocalDateTime;
import java.util.Optional;

public class NginxLogParser implements LogParser {
    @Override
    public Optional<LogEntry> parse(String line) {
        return Optional.of(new LogEntry(LocalDateTime.now(), "INFO", line));
    }
}
