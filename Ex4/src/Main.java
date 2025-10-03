import java.nio.file.Paths;
import java.util.Arrays;

public class Main {
    public static void main(String[] args) {
        try {
            DocumentStore store = new DocumentStore(Paths.get("docs_store"));

            AccessControl perms = new AccessControl();
            perms.grant("Tran", AccessControl.Permission.READ);
            perms.grant("Tran", AccessControl.Permission.WRITE);
            perms.grant("Trung", AccessControl.Permission.READ);

            // Tran tạo tài liệu
            Document doc = store.createDocument("doc1", "MyDoc", "Nội dung ban đầu", perms, "Tran");

            // Tran đọc tài liệu
            String content = store.readDocument("doc1", "Tran");
            System.out.println("Content: " + content);

            // Tran cập nhật
            store.updateDocument("doc1", "Nội dung mới cập nhật", "Tran");

            // Trung chỉ có quyền đọc, nếu Trung cố gắng ghi sẽ lỗi
            try {
                store.updateDocument("doc1", "Trung thử sửa", "Trung");
            } catch (Exception ex) {
                System.err.println("Lỗi khi Trung sửa: " + ex.getMessage());
            }

            // Hieu thử đọc tài liệu, sẽ lỗi vì không có quyền
            try {
                String c = store.readDocument("doc1", "Hieu");
                System.out.println("Hieu đọc: " + c);
            } catch (Exception ex) {
                System.err.println("Lỗi khi Hieu đọc: " + ex.getMessage());
            }

            // Chuyển tài liệu sang UPPERCASE và HTML
            store.convertDocumentToUpperCase("doc1", "Tran");
            store.convertDocumentToHtml("doc1", "Tran");

            // In ra log audit
            System.out.println("=== Audit log ===");
            for (AuditLog.Entry e : store.getAuditLog()) {
                System.out.println(e);
            }

            // Bulk xóa (Tran có quyền xóa hoặc không, nếu không có sẽ ghi log lỗi)
            perms.grant("Tran", AccessControl.Permission.DELETE);
            store.deleteDocumentsBulk(Arrays.asList("doc1", "doc2"), "Tran");

            System.out.println("Done.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
