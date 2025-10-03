import java.io.FileWriter;
import java.util.List;

public class CsvExporter implements Exporter {
    private final String filePath;

    public CsvExporter(String filePath) {
        this.filePath = filePath;
    }

    @Override
    public void export(List<LogEntry> entries) throws Exception {
        try (FileWriter fw = new FileWriter(filePath)) {
            fw.write("timestamp,level,message\n");
            for (LogEntry e : entries) {
                fw.write(String.format("%s,%s,%s%n",
                        e.getTimestamp(), e.getLevel(), e.getMessage().replace(",", " ")));
            }
        }
        System.out.println("Xuất CSV: " + filePath);
    }
}
