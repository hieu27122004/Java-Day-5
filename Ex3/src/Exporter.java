import java.util.List;

public interface Exporter {
    void export(List<LogEntry> entries) throws Exception;
}
