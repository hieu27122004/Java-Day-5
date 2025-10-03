import java.time.LocalDateTime;
import java.util.*;

public class LogEntry {
    private LocalDateTime timestamp;
    private String level;
    private String message;
    private Map<String, Object> attributes = new HashMap<>();

    public LogEntry(LocalDateTime ts, String lvl, String msg) {
        this.timestamp = ts;
        this.level = lvl;
        this.message = msg;
    }

    public LocalDateTime getTimestamp() { return timestamp; }
    public String getLevel() { return level; }
    public String getMessage() { return message; }
    public Map<String, Object> getAttributes() { return attributes; }
}
