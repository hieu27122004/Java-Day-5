public class ProgressTracker {
    private final long total;
    private long current = 0;
    private int lastPercent = -1;
    public ProgressTracker(long total) { this.total = total; }
    public void increment(long delta) {
        current += delta;
        int percent = (int)((current * 100) / (total > 0 ? total : 1));
        if (percent != lastPercent && percent % 10 == 0) {
            System.out.println("Progress: " + percent + "%");
            lastPercent = percent;
        }
    }
}
