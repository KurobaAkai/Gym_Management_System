package gym.model;

public class Trainer extends Person {
    private final String specialty;
    private final String schedule;
    private final long salary;
    private final boolean working;

    public Trainer(int id, String name, String phone, String specialty,
                   String schedule, long salary, boolean working) {
        super(id, name, phone);
        if (specialty.isBlank() || schedule.isBlank() || specialty.length() > 80 || schedule.length() > 120) {
            throw new GymException("Nhập chuyên môn (tối đa 80 ký tự) và lịch làm việc (tối đa 120 ký tự).");
        }
        if (salary < 0 || salary > 999_999_999) throw new GymException("Lương không hợp lệ.");
        this.specialty = specialty.strip();
        this.schedule = schedule.strip();
        this.salary = salary;
        this.working = working;
    }

    @Override
    public String getCode() { return "HLV%03d".formatted(getId()); }

    public String getSpecialty() { return specialty; }
    public String getSchedule() { return schedule; }
    public long getSalary() { return salary; }
    public boolean isWorking() { return working; }
}
