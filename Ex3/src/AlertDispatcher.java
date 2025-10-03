public class AlertDispatcher {
    public void dispatch(PatternAlertRule rule, LogEntry entry) {
        System.out.printf("[ALERT] %s: %s (log=%s)%n",
                rule.getName(), rule.getMessage(), entry.getMessage());
    }
}
