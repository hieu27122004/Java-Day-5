import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class CSVProcessor implements FileProcessor {
    @Override
    public ProcessingResult process(Path inputFile, Path outputDir) throws ProcessingException {
        long totalLines = 0, errorLines = 0;
        try {
            long totalBytes = Files.size(inputFile);
            ProgressTracker tracker = new ProgressTracker(totalBytes);

            try (BufferedReader br = Files.newBufferedReader(inputFile)) {
                String line;
                while ((line = br.readLine()) != null) {
                    try {
                        String[] parts = line.split(",");
                        if (parts.length < 2) throw new IllegalArgumentException("Thiếu cột dữ liệu!");
                    } catch (Exception ex) {
                        errorLines++;
                    }
                    totalLines++;
                    tracker.increment(line.getBytes().length + 1);
                }
            }
        } catch (IOException ex) {
            throw new ProcessingException("Lỗi IO khi đọc file CSV", ex);
        }
        Map<String, Object> meta = new HashMap<>();
        meta.put("totalLines", totalLines);
        meta.put("errorLines", errorLines);
        return new ProcessingResult(inputFile, true, "Hoàn thành CSV", meta);
    }
}
