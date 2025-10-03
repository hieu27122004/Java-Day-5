import java.util.*;
import java.util.function.Predicate;

public class Configuration {
    private Map<String, Object> cfg = new HashMap<>();
    private final List<ConfigChangeListener> listeners = new ArrayList<>();
    private final Map<String, Predicate<Object>> validators = new HashMap<>();

    void updateConfig(Map<String, Object> newCfg) throws ConfigValidationException {
        Map<String, Object> old = new HashMap<>(cfg);
        this.cfg = new HashMap<>(newCfg);
        validate();
        AuditLog.recordChange(old, newCfg);
        for (ConfigChangeListener l : listeners) {
            l.onChange(Collections.unmodifiableMap(cfg));
        }
    }

    public <T> T get(String key, Class<T> type) {
        Object val = cfg.get(key);
        if (val == null) return null;
        if (type.isInstance(val)) return type.cast(val);
        if (val instanceof String) {
            String s = (String) val;
            if (type == Integer.class) return type.cast(Integer.valueOf(s));
            if (type == Long.class)    return type.cast(Long.valueOf(s));
            if (type == Boolean.class) return type.cast(Boolean.valueOf(s));
            if (type == Double.class)  return type.cast(Double.valueOf(s));
        }
        throw new ClassCastException("Cannot cast config value for key " + key +
                " to type " + type.getSimpleName());
    }

    public <T> T get(String key, Class<T> type, T defaultValue) {
        T v = get(key, type);
        return (v != null) ? v : defaultValue;
    }

    public void addChangeListener(ConfigChangeListener listener) {
        listeners.add(listener);
    }

    public void addValidator(String key, Predicate<Object> rule) {
        validators.put(key, rule);
    }

    public void validate() throws ConfigValidationException {
        for (Map.Entry<String, Predicate<Object>> en : validators.entrySet()) {
            String key = en.getKey();
            Predicate<Object> rule = en.getValue();
            Object val = cfg.get(key);
            if (!rule.test(val)) {
                throw new ConfigValidationException(
                        "Validation failed for key " + key + ", value=" + val);
            }
        }
    }
}
