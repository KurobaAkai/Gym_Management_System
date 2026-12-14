package gym.model;

import java.time.LocalDateTime;

// Một buổi có thể gồm nhiều bài được hẹn cùng thời điểm.
public record Workout(int id, int memberId, int trainerId, LocalDateTime scheduled,
                      String exercise, String volume, String guidance, boolean completed, String feedback) {
    public Workout {
        exercise = exercise.strip();
        volume = volume.strip();
        guidance = guidance.strip();
        if (scheduled == null || exercise.isEmpty() || exercise.length() > 100)
            throw new GymException("Chọn thời gian và nhập tên bài tập từ 1 đến 100 ký tự.");
        if (volume.isEmpty() || volume.length() > 80)
            throw new GymException("Nhập số hiệp, số lần hoặc thời lượng (tối đa 80 ký tự).");
        if (guidance.length() > 250) throw new GymException("Hướng dẫn tối đa 250 ký tự.");
    }

    public String status() { return completed ? "Đã hoàn thành" : "Chưa tập"; }
}
