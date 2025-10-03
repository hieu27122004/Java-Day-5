import java.io.FileWriter;
import java.util.List;

public class JsonExporter implements Exporter {
    private final String filePath;

    public JsonExporter(String filePath) {
        this.filePath = filePath;
    }

    @Override
    public void export(List<LogEntry> entries) throws Exception {
        try (FileWriter fw = new FileWriter(filePath)) {
            fw.write("[\n");
            for (int i = 0; i < entries.size(); i++) {
                LogEntry e = entries.get(i);
                fw.write(String.format("  {\"time\":\"%s\", \"level\":\"%s\", \"message\":\"%s\"}",
                        e.getTimestamp(), e.getLevel(), e.getMessage().replace("\"", "'")));
                if (i < entries.size() - 1) fw.write(",");
                fw.write("\n");
            }
            fw.write("]");
        }
        System.out.println("Xuất JSON: " + filePath);
    }
}
