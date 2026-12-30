package mss.kanban.usersservice.domain.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

@Getter
@Setter
@NoArgsConstructor
public class UserProfile {
    private String userId;
    private String displayName;
    private String fullName;
    private String avatarUrl;
    private String bio;
    private String jobTitle;
    private String phoneNumber;
    private String timezone = "Asia/Ho_Chi_Minh";
    private String locale = "vi";
    private OffsetDateTime onboardedAt;
    private OffsetDateTime updatedAt;

    public static UserProfile createDefault(String userId, String displayName) {
        UserProfile profile = new UserProfile();
        profile.setUserId(userId);
        profile.setDisplayName(displayName != null ? displayName : "");
        profile.setFullName(displayName != null ? displayName : "");
        profile.setTimezone("Asia/Ho_Chi_Minh");
        profile.setLocale("vi");
        return profile;
    }
}
