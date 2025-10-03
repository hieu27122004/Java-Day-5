import javax.xml.stream.*;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class XMLProcessor implements FileProcessor {
    @Override
    public ProcessingResult process(Path inputFile, Path outputDir) throws ProcessingException {
        long totalRecords = 0, errorRecords = 0;
        try {
            long totalBytes = Files.size(inputFile);
            ProgressTracker tracker = new ProgressTracker(totalBytes);

            try (InputStream in = Files.newInputStream(inputFile)) {
                XMLInputFactory factory = XMLInputFactory.newInstance();
                XMLStreamReader reader = factory.createXMLStreamReader(in);

                while (reader.hasNext()) {
                    int event = reader.next();
                    if (event == XMLStreamConstants.START_ELEMENT && reader.getLocalName().equals("record")) {
                        try {
                            // đọc hết 1 record
                        } catch (Exception ex) {
                            errorRecords++;
                        }
                        totalRecords++;
                    }
                    tracker.increment(1024);
                }
            }
        } catch (Exception ex) {
            throw new ProcessingException("Lỗi IO khi đọc file XML", ex);
        }
        Map<String, Object> meta = new HashMap<>();
        meta.put("totalRecords", totalRecords);
        meta.put("errorRecords", errorRecords);
        return new ProcessingResult(inputFile, true, "Hoàn thành XML", meta);
    }
}
