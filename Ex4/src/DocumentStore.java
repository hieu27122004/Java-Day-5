import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;

public class DocumentStore implements Serializable {
    private static final long serialVersionUID = 1L;
    private final Path baseDir;
    private final Map<String, Document> docMap;
    private final AuditLog auditLog;

    public DocumentStore(Path baseDir) throws IOException {
        this.baseDir = baseDir;
        this.docMap = new HashMap<>();
        this.auditLog = new AuditLog();
        if (!Files.exists(baseDir)) {
            Files.createDirectories(baseDir);
        }
        loadDocuments();
    }

    // Tạo mới tài liệu
    public Document createDocument(String id, String name, String content, AccessControl perms, String user) throws IOException {
        if (docMap.containsKey(id)) {
            throw new IllegalArgumentException("Document with id already exists: " + id);
        }
        Document doc = new Document(id, name, content, perms);
        docMap.put(id, doc);
        writeDocumentToFile(doc);
        auditLog.log(id, user, "CREATE", "name=" + name);
        saveDocuments();
        return doc;
    }

    public String readDocument(String id, String user) throws IOException {
        Document doc = getDocumentOrThrow(id);
        if (!doc.getPermissions().hasPermission(user, AccessControl.Permission.READ)) {
            throw new SecurityException("User “" + user + "” không có quyền READ tài liệu " + id);
        }
        Path p = pathForDocument(doc);
        String content = Files.readString(p, StandardCharsets.UTF_8);
        auditLog.log(id, user, "READ", null);
        return content;
    }

    public void updateDocument(String id, String newContent, String user) throws IOException {
        Document doc = getDocumentOrThrow(id);
        if (!doc.getPermissions().hasPermission(user, AccessControl.Permission.WRITE)) {
            throw new SecurityException("No WRITE permission for user " + user + " on doc " + id);
        }
        doc.setContent(newContent);
        doc.saveVersion("Changed by " + user);
        writeDocumentToFile(doc);
        auditLog.log(id, user, "UPDATE", "newContent length=" + newContent.length());
        saveDocuments();
    }

    public void deleteDocument(String id, String user) throws IOException {
        Document doc = getDocumentOrThrow(id);
        if (!doc.getPermissions().hasPermission(user, AccessControl.Permission.DELETE)) {
            throw new SecurityException("No DELETE permission for user " + user + " on doc " + id);
        }
        Files.deleteIfExists(pathForDocument(doc));
        docMap.remove(id);
        auditLog.log(id, user, "DELETE", null);
        saveDocuments();
    }

    public List<Document> searchByNameOrMetadata(String keyword) {
        return docMap.values().stream()
                .filter(doc -> doc.getName().contains(keyword)
                        || doc.getMetadata().entrySet().stream()
                        .anyMatch(e -> e.getKey().contains(keyword)
                                || String.valueOf(e.getValue()).contains(keyword)))
                .collect(Collectors.toList());
    }

    public void deleteDocumentsBulk(List<String> ids, String user) throws IOException {
        for (String id : ids) {
            try {
                deleteDocument(id, user);
            } catch (Exception e) {
                auditLog.log(id, user, "BULK_DELETE_FAILED", e.getMessage());
            }
        }
    }

    public List<AuditLog.Entry> getAuditLog() {
        return auditLog.getAllEntries();
    }
    public Document getDocumentOrThrow(String id) {
        Document doc = docMap.get(id);
        if (doc == null) {
            throw new NoSuchElementException("Document not found: " + id);
        }
        return doc;
    }

    private void writeDocumentToFile(Document doc) throws IOException {
        Path p = pathForDocument(doc);
        if (!Files.exists(p.getParent())) {
            Files.createDirectories(p.getParent());
        }
        Files.writeString(p, doc.getContent(), StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        Path metaPath = p.getParent().resolve(doc.getId() + ".meta");
        try (ObjectOutputStream oos = new ObjectOutputStream(Files.newOutputStream(metaPath))) {
            oos.writeObject(doc.getMetadata());
        }
    }
    private Path pathForDocument(Document doc) {
        return baseDir.resolve(doc.getId() + ".txt");
    }

    // Lưu/Load trạng thái toàn bộ DocumentStore
    private void saveDocuments() throws IOException {
        Path stateFile = baseDir.resolve("docstore.ser");
        try (ObjectOutputStream oos = new ObjectOutputStream(Files.newOutputStream(stateFile))) {
            oos.writeObject(docMap);
        }
    }
    @SuppressWarnings("unchecked")
    private void loadDocuments() throws IOException {
        Path stateFile = baseDir.resolve("docstore.ser");
        if (Files.exists(stateFile)) {
            try (ObjectInputStream ois = new ObjectInputStream(Files.newInputStream(stateFile))) {
                Map<String, Document> loaded = (Map<String, Document>) ois.readObject();
                docMap.putAll(loaded);
            } catch (Exception ignored) {}
        }
    }

    // Chuyển tài liệu sang chữ hoa và lưu thành file mới
    public void convertDocumentToUpperCase(String id, String user) throws IOException {
        Document doc = getDocumentOrThrow(id);
        if (!doc.getPermissions().hasPermission(user, AccessControl.Permission.READ)) {
            throw new SecurityException("No READ permission for user " + user + " on doc " + id);
        }
        String upperContent = doc.getContent().toUpperCase();
        Path p = baseDir.resolve(doc.getId() + "_UPPER.txt");
        Files.writeString(p, upperContent, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        auditLog.log(id, user, "CONVERT", "Converted to UPPERCASE as " + p.getFileName());
    }

    // Chuyển nội dung TXT thành file HTML cơ bản
    public void convertDocumentToHtml(String id, String user) throws IOException {
        Document doc = getDocumentOrThrow(id);
        if (!doc.getPermissions().hasPermission(user, AccessControl.Permission.READ)) {
            throw new SecurityException("No READ permission for user " + user + " on doc " + id);
        }
        String html = "<html><body><pre>" + escapeHtml(doc.getContent()) + "</pre></body></html>";
        Path p = baseDir.resolve(doc.getId() + ".html");
        Files.writeString(p, html, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        auditLog.log(id, user, "CONVERT", "Converted to HTML as " + p.getFileName());
    }

    // Hàm phụ trợ: escape các ký tự HTML đặc biệt
    private String escapeHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }
}
