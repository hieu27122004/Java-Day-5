import java.nio.file.*;
import java.time.Duration;
import java.util.*;
import java.util.regex.Pattern;

public class LogAnalyzer {
    public static void main(String[] args) {
        Map<String, String> cli = parseArgs(args);

        String mode = cli.getOrDefault("mode", "file");
        String path = Objects.requireNonNull(cli.get("path"), "Thiếu đối số path");
        String format = cli.getOrDefault("format", "apache");
        String export = cli.getOrDefault("export", "csv");
        String out = cli.getOrDefault("out", "analysis." + ("json".equalsIgnoreCase(export) ? "json" : "csv"));

        LogParser parser = switch (format.toLowerCase()) {
            case "nginx" -> new NginxLogParser();
            case "app"   -> new AppLogParser();
            default      -> new ApacheLogParser();
        };

        Exporter exporter = "json".equalsIgnoreCase(export) ? new JsonExporter(out) : new CsvExporter(out);
        AlertDispatcher dispatcher = new AlertDispatcher();

        List<PatternAlertRule> rules = List.of(
                new PatternAlertRule("HTTP5xx", Pattern.compile("\\s5\\d\\d\\s"), "Gặp mã trạng thái 5xx"),
                new PatternAlertRule("TIMEOUT", Pattern.compile("(?i)timeout"), "Phát hiện từ khóa TIMEOUT")
        );

        LogAnalysisConfig config = LogAnalysisConfig.builder()
                .parser(parser)
                .exporter(exporter)
                .alertRules(rules)
                .alertDispatcher(dispatcher)
                .maxInMemorySamples(5000)
                .realtimePollInterval(Duration.ofSeconds(1))
                .build();

        LogProcessor processor = new LogProcessor();

        try {
            if (mode.equalsIgnoreCase("file")) {
                processor.processLogFile(Paths.get(path), config);
            } else if (mode.equalsIgnoreCase("realtime")) {
                processor.startRealtimeMonitoring(Paths.get(path), config);
            } else {
                throw new IllegalArgumentException("mode không hợp lệ: " + mode);
            }
        } catch (Exception e) {
            System.err.println("[FATAL] " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }

    private static Map<String, String> parseArgs(String[] args) {
        Map<String, String> m = new HashMap<>();
        for (String a : args) {
            int i = a.indexOf('=');
            if (i > 0) m.put(a.substring(0, i).trim(), a.substring(i + 1).trim());
        }
        return m;
    }
}
