import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class JSONProcessor implements FileProcessor {
    @Override
    public ProcessingResult process(Path inputFile, Path outputDir) throws ProcessingException {
        long totalRecords = 0, errorRecords = 0;
        try {
            long totalBytes = Files.size(inputFile);
            ProgressTracker tracker = new ProgressTracker(totalBytes);
            try (BufferedReader br = Files.newBufferedReader(inputFile)) {
                String line;
                while ((line = br.readLine()) != null) {
                    try {
                        // Kiểm tra rất đơn giản: phải bắt đầu bằng { và kết thúc bằng }
                        String trimmed = line.trim();
                        if (!(trimmed.startsWith("{") && trimmed.endsWith("}"))) {
                            throw new IllegalArgumentException("Không phải JSON Object");
                        }
                    } catch (Exception ex) {
                        errorRecords++;
                    }
                    totalRecords++;
                    tracker.increment(line.getBytes().length + 1);
                }
            }
        } catch (IOException ex) {
            throw new ProcessingException("Lỗi IO khi đọc file JSON", ex);
        }
        Map<String, Object> meta = new HashMap<>();
        meta.put("totalRecords", totalRecords);
        meta.put("errorRecords", errorRecords);
        return new ProcessingResult(inputFile, true, "Hoàn thành JSON", meta);
    }
}
