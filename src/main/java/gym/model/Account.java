package gym.model;

public class Account {
    private final String name;
    private final String role;

    public Account(String name, String role) {
        this.name = name;
        this.role = role;
    }

    public String getName() { return name; }
    public boolean isAdmin() { return role.equals("ADMIN"); }
    public String getTitle() { return isAdmin() ? "Quản trị viên" : "Nhân viên"; }
}
