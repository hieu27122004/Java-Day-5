import java.util.regex.Pattern;

public class PatternAlertRule {
    private final String name;
    private final Pattern pattern;
    private final String message;

    public PatternAlertRule(String name, Pattern pattern, String message) {
        this.name = name;
        this.pattern = pattern;
        this.message = message;
    }

    public boolean matches(String line) {
        return pattern.matcher(line).find();
    }

    public String getMessage() { return message; }
    public String getName() { return name; }
}
