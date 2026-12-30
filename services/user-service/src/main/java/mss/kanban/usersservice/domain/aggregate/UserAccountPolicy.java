package mss.kanban.usersservice.domain.aggregate;

import org.springframework.util.StringUtils;

import java.util.Locale;

public final class UserAccountPolicy {

    private UserAccountPolicy() {
    }

    public static String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    public static String resolveDisplayName(String displayName, String email) {
        if (StringUtils.hasText(displayName)) {
            return displayName.trim();
        }
        int atIndex = email.indexOf('@');
        return atIndex > 0 ? email.substring(0, atIndex) : email;
    }
}
