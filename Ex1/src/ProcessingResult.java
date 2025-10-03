import java.nio.file.Path;
import java.util.Map;

public class ProcessingResult {
    private final Path inputFile;
    private final boolean success;
    private final String message;
    private final Map<String, Object> metadata;

    public ProcessingResult(Path inputFile, boolean success, String message, Map<String, Object> metadata) {
        this.inputFile = inputFile;
        this.success = success;
        this.message = message;
        this.metadata = metadata;
    }
    public Path getInputFile() { return inputFile; }
    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public Map<String, Object> getMetadata() { return metadata; }
}

