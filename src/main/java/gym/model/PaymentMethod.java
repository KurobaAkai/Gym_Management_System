package gym.model;

// Strategy: mỗi hình thức thu tiền có quy tắc xác nhận riêng.
public interface PaymentMethod {
    String getName();
    String validate(long price);
}
