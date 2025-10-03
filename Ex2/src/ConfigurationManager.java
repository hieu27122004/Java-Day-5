import java.util.*;

public class ConfigurationManager {
    private final List<ConfigSource> sources = new ArrayList<>();
    private final Configuration config = new Configuration();

    public void addSource(ConfigSource src) { sources.add(src); }
    public Configuration getConfiguration() { return config; }

    public void start() throws ConfigException, ConfigValidationException {
        reloadAll();
        for (ConfigSource src : sources) {
            try {
                src.watch(newCfg -> {
                    try {
                        reloadAll();
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                });
            } catch (ConfigException e) {
                e.printStackTrace();
            }
        }
    }

    private void reloadAll() throws ConfigException, ConfigValidationException {
        Map<String, Object> merged = new HashMap<>();
        for (ConfigSource src : sources) {
            Map<String, Object> part = src.load();
            merged.putAll(part);
        }
        config.updateConfig(merged);
    }
}
