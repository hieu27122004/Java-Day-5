import java.time.Duration;
import java.util.List;

public class LogAnalysisConfig {
    final LogParser parser;
    final Exporter exporter;
    final List<PatternAlertRule> alertRules;
    final AlertDispatcher alertDispatcher;
    final int maxInMemorySamples;
    final Duration realtimePollInterval;

    private LogAnalysisConfig(Builder b) {
        this.parser = b.parser;
        this.exporter = b.exporter;
        this.alertRules = b.alertRules;
        this.alertDispatcher = b.alertDispatcher;
        this.maxInMemorySamples = b.maxInMemorySamples;
        this.realtimePollInterval = b.realtimePollInterval;
    }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private LogParser parser;
        private Exporter exporter;
        private List<PatternAlertRule> alertRules;
        private AlertDispatcher alertDispatcher;
        private int maxInMemorySamples = 1000;
        private Duration realtimePollInterval = Duration.ofSeconds(2);

        public Builder parser(LogParser p) { this.parser = p; return this; }
        public Builder exporter(Exporter e) { this.exporter = e; return this; }
        public Builder alertRules(List<PatternAlertRule> r) { this.alertRules = r; return this; }
        public Builder alertDispatcher(AlertDispatcher d) { this.alertDispatcher = d; return this; }
        public Builder maxInMemorySamples(int n) { this.maxInMemorySamples = n; return this; }
        public Builder realtimePollInterval(Duration d) { this.realtimePollInterval = d; return this; }

        public LogAnalysisConfig build() { return new LogAnalysisConfig(this); }
    }
}
