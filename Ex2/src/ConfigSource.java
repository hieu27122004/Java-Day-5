import java.util.Map;

public interface ConfigSource {
    Map<String, Object> load() throws ConfigException;
    void watch(ConfigChangeListener listener) throws ConfigException;
}
