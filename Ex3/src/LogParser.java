import java.util.Optional;

public interface LogParser {
    Optional<LogEntry> parse(String line);
}
