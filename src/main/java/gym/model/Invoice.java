package gym.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

// Bản ghi chỉ đọc, dữ liệu tại thời điểm thu được giữ nguyên khi sửa gói.
public record Invoice(int id, int memberId, String memberName, String planName,
                      LocalDate start, LocalDate end, long amount, String method,
                      String reference, LocalDateTime paidAt) {
    public String code() { return "HD%05d".formatted(id); }
}
