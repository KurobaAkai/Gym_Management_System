package gym.model;

import java.time.LocalDate;

public class Member extends Person {
    private final int trainerId;
    private final LocalDate expiry;

    // Hồ sơ vừa tạo chưa có mã do database cấp và chưa đăng ký gói.
    public Member(String name, String phone, int trainerId) {
        this(0, name, phone, trainerId, null);
    }

    public Member(int id, String name, String phone, int trainerId, LocalDate expiry) {
        super(id, name, phone);
        this.trainerId = trainerId;
        this.expiry = expiry;
    }

    @Override
    public String getCode() { return "HV%04d".formatted(getId()); }

    public int getTrainerId() { return trainerId; }
    public LocalDate getExpiry() { return expiry; }

    public boolean isActive(LocalDate today) {
        return expiry != null && !expiry.isBefore(today);
    }

    public String status(LocalDate today) {
        if (expiry == null) return "Chưa đăng ký";
        if (!isActive(today)) return "Hết hạn";
        if (expiry.isBefore(today.plusDays(7))) return "Sắp hết hạn";
        return "Đang tập";
    }

    public LocalDate nextStart(LocalDate today) {
        if (isActive(today)) return expiry.plusDays(1);
        return today;
    }
}
