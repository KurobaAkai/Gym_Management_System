package gym.model;

// Hội viên tự mô tả nhu cầu để HLV trao đổi và chọn bài phù hợp.
public record FitnessProfile(String goal, String experience, String preferences) {
    public FitnessProfile {
        goal = goal.strip();
        experience = experience.strip();
        preferences = preferences.strip();
        if (goal.isEmpty() || goal.length() > 100 || experience.isEmpty() || experience.length() > 60)
            throw new GymException("Nhập mục tiêu (tối đa 100 ký tự) và kinh nghiệm (tối đa 60 ký tự).");
        if (preferences.length() > 250) throw new GymException("Lưu ý tối đa 250 ký tự.");
    }
}
