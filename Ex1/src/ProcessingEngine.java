import java.nio.file.Path;
import java.util.Map;
import java.util.concurrent.*;

public class ProcessingEngine {
    private final ExecutorService executor = Executors.newFixedThreadPool(4);
    private final Map<String, FileProcessor> processors;

    public ProcessingEngine(Map<String, FileProcessor> processors) { this.processors = processors; }

    public Future<ProcessingResult> processFile(Path file, Path outputDir) {
        return executor.submit(() -> {
            String fileName = file.getFileName().toString().toLowerCase();
            Path toProcess = file;

            // Giải nén nếu là file .gz
            if (fileName.endsWith(".gz")) {
                Path decompressed = outputDir.resolve(fileName.replace(".gz", ""));
                CompressionUtil.decompressGzip(file, decompressed);
                toProcess = decompressed;
                fileName = toProcess.getFileName().toString().toLowerCase();
            }

            FileProcessor processor = null;
            if (fileName.endsWith(".csv")) processor = processors.get("csv");
            else if (fileName.endsWith(".json")) processor = processors.get("json");
            else if (fileName.endsWith(".xml")) processor = processors.get("xml");
            if (processor == null) throw new ProcessingException("Không hỗ trợ loại file: " + fileName);

            int attempt = 0;
            while (attempt < 3) {
                try {
                    return processor.process(toProcess, outputDir);
                } catch (RetryableException re) {
                    attempt++;
                    Thread.sleep(500 * attempt);
                }
            }
            throw new ProcessingException("Quá số lần thử lại!");
        });
    }

    public void shutdown() { executor.shutdown(); }
}
