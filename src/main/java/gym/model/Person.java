package gym.model;

public abstract class Person {
    private final int id;
    private final String name;
    private final String phone;

    protected Person(int id, String name, String phone) {
        if (name == null || name.isBlank() || name.strip().length() > 80) {
            throw new GymException("Họ tên phải có từ 1 đến 80 ký tự.");
        }
        if (phone == null || !phone.strip().matches("0[0-9]{9}")) {
            throw new GymException("Điện thoại cần 10 chữ số, bắt đầu bằng 0.");
        }
        this.id = id;
        this.name = name.strip();
        this.phone = phone.strip();
    }

    public abstract String getCode();

    public int getId() { return id; }
    public String getName() { return name; }
    public String getPhone() { return phone; }

    @Override
    public String toString() {
        return getCode() + " · " + name;
    }
}
