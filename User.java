package inventorysystem.model;

public class User {
    private final int userId;
    private String username;
    private String passwordHash;
    private Role role;
    private boolean active;

    public User(int userId, String username, String passwordHash, Role role, boolean active) {
        this.userId = userId;
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
        this.active = active;
    }

    public int getUserId() { return userId; }
    public String getCode() { return String.format("UD%04d", userId); }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public String getStatusLabel() { return active ? "Active" : "Inactive"; }

    @Override
    public String toString() { return username; }
}
