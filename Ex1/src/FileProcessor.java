import java.nio.file.Path;

public interface FileProcessor {
    ProcessingResult process(Path inputFile, Path outputDir) throws ProcessingException;
}
