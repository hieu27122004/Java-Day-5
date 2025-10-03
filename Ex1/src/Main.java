import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Future;

public class Main {
    public static void main(String[] args) throws Exception {
        Map<String, FileProcessor> map = new HashMap<>();
        map.put("csv", new CSVProcessor());
        map.put("json", new JSONProcessor());
        map.put("xml", new XMLProcessor());

        ProcessingEngine engine = new ProcessingEngine(map);

        Future<ProcessingResult> fut1 = engine.processFile(
                Paths.get("D:/Java-Day-5/Ex1/src/largefile.csv"),
                Paths.get("D:/Java-Day-5/Ex1/src/out")
        );
        Future<ProcessingResult> fut2 = engine.processFile(
                Paths.get("D:/Java-Day-5/Ex1/src/data.json.gz"),
                Paths.get("D:/Java-Day-5/Ex1/src/out")
        );
        Future<ProcessingResult> fut3 = engine.processFile(
                Paths.get("D:/Java-Day-5/Ex1/src/data.xml"),
                Paths.get("D:/Java-Day-5/Ex1/src/out")
        );

        // Báo cáo kết quả
        System.out.println("Kết quả CSV: " + fut1.get().getMetadata());
        System.out.println("Kết quả JSON GZ: " + fut2.get().getMetadata());
        System.out.println("Kết quả XML: " + fut3.get().getMetadata());

        engine.shutdown();
    }
}
