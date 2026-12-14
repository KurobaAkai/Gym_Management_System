package gym.model;

public class Account {
    private final String name;
    private final String role;
    private final int profileId;

    public Account(String name, String role, int profileId) {
        this.name = name;
        this.role = role;
        this.profileId = profileId;
    }

    public String getName() { return name; }
    public int getProfileId() { return profileId; }
    public boolean isAdmin() { return role.equals("ADMIN"); }
    public boolean isDesk() { return isAdmin() || role.equals("STAFF"); }
    public boolean isTrainer() { return role.equals("TRAINER"); }
    public boolean isCustomer() { return role.equals("CUSTOMER"); }

    public String getTitle() {
        return switch (role) {
            case "ADMIN" -> "Quản trị viên";
            case "STAFF" -> "Nhân viên";
            case "TRAINER" -> "Huấn luyện viên";
            case "CUSTOMER" -> "Hội viên";
            default -> throw new GymException("Vai trò không hợp lệ.");
        };
    }
}
