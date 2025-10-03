import java.util.Map;

public interface ConfigChangeListener {
    void onChange(Map<String, Object> newConfig);
}
