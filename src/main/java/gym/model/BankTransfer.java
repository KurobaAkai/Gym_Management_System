package gym.model;

import java.util.Locale;

public class BankTransfer implements PaymentMethod {
    private final String reference;

    public BankTransfer(String reference) { this.reference = reference; }

    @Override
    public String getName() { return "Chuyển khoản"; }

    @Override
    public String validate(long price) {
        if (reference == null || !reference.strip().matches("[A-Za-z0-9_-]{4,40}")) {
            throw new GymException("Nhập mã giao dịch dài 4–40 ký tự, dùng chữ, số, _ hoặc -.");
        }
        return reference.strip().toUpperCase(Locale.ROOT);
    }
}
