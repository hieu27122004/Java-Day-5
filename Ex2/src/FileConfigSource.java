import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.util.*;

public class FileConfigSource implements ConfigSource {
    private final Path filePath;
    private long lastModified = 0;
    private Thread watchThread;
    private volatile boolean running = false;

    public FileConfigSource(String filename) {
        this.filePath = Paths.get(filename);
    }

    @Override
    public Map<String, Object> load() throws ConfigException {
        Properties props = new Properties();
        try (InputStream in = Files.newInputStream(filePath)) {
            props.load(in);
        } catch (IOException e) {
            throw new ConfigException("Cannot read config file: " + filePath, e);
        }
        Map<String, Object> map = new HashMap<>();
        for (String key : props.stringPropertyNames()) {
            map.put(key, props.getProperty(key));
        }
        return map;
    }

    @Override
    public void watch(ConfigChangeListener listener) throws ConfigException {
        running = true;
        watchThread = new Thread(() -> {
            lastModified = filePath.toFile().lastModified();
            while (running) {
                try {
                    Thread.sleep(2000);
                    long now = filePath.toFile().lastModified();
                    if (now != lastModified) {
                        lastModified = now;
                        Map<String, Object> newConfig = load();
                        listener.onChange(newConfig);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }, "ConfigWatchThread");
        watchThread.setDaemon(true);
        watchThread.start();
    }

    public void stop() {
        running = false;
    }
}
