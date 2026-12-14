package gym.model;

public class CashPayment implements PaymentMethod {
    private final long received;

    public CashPayment(long received) { this.received = received; }

    @Override
    public String getName() { return "Tiền mặt"; }

    @Override
    public String validate(long price) {
        if (received < price) throw new GymException("Tiền khách đưa chưa đủ.");
        return null; // Không có mã giao dịch ngân hàng.
    }

    public long change(long price) {
        validate(price);
        return received - price;
    }
}
