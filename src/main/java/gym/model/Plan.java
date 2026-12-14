package gym.model;

import java.time.LocalDate;

public class Plan {
    private final int id;
    private final String name;
    private final int months;
    private final long price;

    public Plan(int id, String name, int months, long price) {
        if (name == null || name.isBlank() || name.length() > 80) throw new GymException("Tên gói cần 1–80 ký tự.");
        if (months < 1 || months > 36) throw new GymException("Thời hạn phải từ 1 đến 36 tháng.");
        if (price < 1 || price > 999_999_999) throw new GymException("Giá gói phải từ 1 đến 999.999.999 đồng.");
        this.id = id;
        this.name = name.strip();
        this.months = months;
        this.price = price;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public int getMonths() { return months; }
    public long getPrice() { return price; }

    // Tính cả ngày bắt đầu, và cho phép tập đến hết ngày cuối.
    public LocalDate endDate(LocalDate start) {
        return start.plusMonths(months).minusDays(1);
    }

    @Override
    public String toString() { return name + " · " + months + " tháng"; }
}
