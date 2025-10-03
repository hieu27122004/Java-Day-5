import java.time.LocalDateTime;
import java.util.Optional;

public class AppLogParser implements LogParser {
    @Override
    public Optional<LogEntry> parse(String line) {
        return Optional.of(new LogEntry(LocalDateTime.now(), "DEBUG", line));
    }
}
