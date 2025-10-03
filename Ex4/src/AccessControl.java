import java.io.Serializable;
import java.util.*;

public class AccessControl implements Serializable {
    private static final long serialVersionUID = 1L;
    public enum Permission { READ, WRITE, DELETE }

    private Map<String, Set<Permission>> permissionMap;

    public AccessControl() {
        this.permissionMap = new HashMap<>();
    }

    public void grant(String userOrRole, Permission perm) {
        permissionMap.computeIfAbsent(userOrRole, k -> new HashSet<>()).add(perm);
    }
    public void revoke(String userOrRole, Permission perm) {
        Set<Permission> perms = permissionMap.get(userOrRole);
        if (perms != null) {
            perms.remove(perm);
            if (perms.isEmpty()) {
                permissionMap.remove(userOrRole);
            }
        }
    }
    public boolean hasPermission(String userOrRole, Permission perm) {
        Set<Permission> perms = permissionMap.get(userOrRole);
        return perms != null && perms.contains(perm);
    }
    public Map<String, Set<Permission>> getPermissionMap() {
        return Collections.unmodifiableMap(permissionMap);
    }
}
