import java.io.Serializable;
import java.time.Instant;
import java.util.*;

public class AuditLog implements Serializable {
    private static final long serialVersionUID = 1L;
    public static class Entry implements Serializable {
        private static final long serialVersionUID = 1L;
        private final String documentId;
        private final String user;
        private final String action;
        private final Instant timestamp;
        private final String details;

        public Entry(String documentId, String user, String action, Instant timestamp, String details) {
            this.documentId = documentId;
            this.user = user;
            this.action = action;
            this.timestamp = timestamp;
            this.details = details;
        }
        public String getDocumentId() { return documentId; }
        public String getUser() { return user; }
        public String getAction() { return action; }
        public Instant getTimestamp() { return timestamp; }
        public String getDetails() { return details; }

        @Override
        public String toString() {
            return String.format("[%s] user=%s doc=%s action=%s details=%s", timestamp, user, documentId, action, details);
        }
    }

    private final List<Entry> entries = new ArrayList<>();

    public synchronized void log(String documentId, String user, String action, String details) {
        Entry e = new Entry(documentId, user, action, Instant.now(), details);
        entries.add(e);
    }

    public synchronized List<Entry> getAllEntries() {
        return new ArrayList<>(entries);
    }
    public synchronized List<Entry> getEntriesForDoc(String docId) {
        List<Entry> result = new ArrayList<>();
        for (Entry e : entries) {
            if (e.getDocumentId().equals(docId)) {
                result.add(e);
            }
        }
        return result;
    }
}
