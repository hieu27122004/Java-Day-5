import java.time.Instant;
import java.util.Map;

public class AuditLog {
    public static void recordChange(Map<String, Object> oldCfg, Map<String, Object> newCfg) {
        Instant now = Instant.now();
        for (String key : newCfg.keySet()) {
            Object newVal = newCfg.get(key);
            Object oldVal = oldCfg.get(key);
            if (oldVal == null || !oldVal.equals(newVal)) {
                System.out.printf("[%s] CONFIG_CHANGE key=%s old=%s new=%s%n",
                        now, key, oldVal, newVal);
            }
        }
        for (String key : oldCfg.keySet()) {
            if (!newCfg.containsKey(key)) {
                System.out.printf("[%s] CONFIG_REMOVE key=%s old=%s%n",
                        now, key, oldCfg.get(key));
            }
        }
    }
}
