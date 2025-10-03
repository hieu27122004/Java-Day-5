import java.io.*;
import java.nio.file.*;

public class Tailer extends Thread {
    private final Path logDir;
    private final LogAnalysisConfig config;

    public Tailer(Path logDir, LogAnalysisConfig config) {
        this.logDir = logDir;
        this.config = config;
    }

    @Override
    public void run() {
        try {
            WatchService watcher = FileSystems.getDefault().newWatchService();
            logDir.register(watcher, StandardWatchEventKinds.ENTRY_MODIFY);

            System.out.println("Bắt đầu theo dõi thư mục: " + logDir);

            while (true) {
                WatchKey key = watcher.take();
                for (WatchEvent<?> event : key.pollEvents()) {
                    Path changed = logDir.resolve((Path) event.context());
                    if (Files.isRegularFile(changed)) {
                        System.out.println("File thay đổi: " + changed);
                        new LogProcessor().processLogFile(changed, config);
                    }
                }
                key.reset();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
