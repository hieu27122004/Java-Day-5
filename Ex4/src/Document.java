import java.io.Serializable;
import java.time.Instant;
import java.util.*;

public class Document implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private String name;
    private String content;
    private Map<String, Object> metadata;
    private List<String> tags;
    private AccessControl permissions;
    private NavigableMap<Integer, Version> versionHistory;
    private int currentVersion;

    public Document(String id, String name, String content, AccessControl permissions) {
        this.id = id;
        this.name = name;
        this.content = content;
        this.permissions = permissions;
        this.metadata = new HashMap<>();
        this.tags = new ArrayList<>();
        this.versionHistory = new TreeMap<>();
        this.currentVersion = 0;
        this.saveVersion("Initial version");
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getContent() { return content; }
    public Map<String, Object> getMetadata() { return metadata; }
    public List<String> getTags() { return tags; }
    public AccessControl getPermissions() { return permissions; }

    public void setName(String name) { this.name = name; }
    public void setContent(String content) { this.content = content; }
    public void setPermissions(AccessControl perms) { this.permissions = perms; }

    public void putMetadata(String key, Object value) { metadata.put(key, value); }
    public void addTag(String tag) { tags.add(tag); }
    public void removeTag(String tag) { tags.remove(tag); }

    public void saveVersion(String comment) {
        currentVersion++;
        Version v = new Version(currentVersion, content, new HashMap<>(metadata), comment, Instant.now());
        this.versionHistory.put(currentVersion, v);
    }
    public Version getVersion(int versionNumber) {
        return versionHistory.get(versionNumber);
    }
    public int getCurrentVersion() { return currentVersion; }
    public Collection<Version> getAllVersions() { return versionHistory.values(); }

    public static class Version implements Serializable {
        private static final long serialVersionUID = 1L;
        private final int versionNumber;
        private final String contentSnapshot;
        private final Map<String, Object> metadataSnapshot;
        private final String comment;
        private final Instant timestamp;

        public Version(int versionNumber, String contentSnapshot, Map<String, Object> metadataSnapshot, String comment, Instant timestamp) {
            this.versionNumber = versionNumber;
            this.contentSnapshot = contentSnapshot;
            this.metadataSnapshot = metadataSnapshot;
            this.comment = comment;
            this.timestamp = timestamp;
        }
        public int getVersionNumber() { return versionNumber; }
        public String getContentSnapshot() { return contentSnapshot; }
        public Map<String, Object> getMetadataSnapshot() { return metadataSnapshot; }
        public String getComment() { return comment; }
        public Instant getTimestamp() { return timestamp; }
    }
}
