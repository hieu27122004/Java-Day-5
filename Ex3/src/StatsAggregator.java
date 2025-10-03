public class StatsAggregator {
    private int total = 0;
    private int errors = 0;

    public void update(LogEntry e) {
        total++;
        if ("ERROR".equalsIgnoreCase(e.getLevel())) errors++;
    }

    public void printReport() {
        System.out.println("===== Thống kê =====");
        System.out.println("Tổng log: " + total);
        System.out.println("Số lỗi: " + errors);
        if (total > 0) {
            System.out.printf("Tỷ lệ lỗi: %.2f%%%n", 100.0 * errors / total);
        }
    }
}
