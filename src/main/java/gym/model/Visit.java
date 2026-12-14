package gym.model;

import java.time.LocalDateTime;

public record Visit(int id, int memberId, String memberName,
                    LocalDateTime entered, LocalDateTime left) {
    public boolean isOpen() { return left == null; }
}
