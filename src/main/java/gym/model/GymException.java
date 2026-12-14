package gym.model;

// Lỗi do quy tắc nghiệp vụ. Giao diện có thể hiển thị trực tiếp thông báo này.
public class GymException extends RuntimeException {
    public GymException(String message) {
        super(message);
    }
}
