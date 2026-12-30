package mss.kanban.realtime.domain.service;

import org.springframework.util.StringUtils;

public final class RealtimeEventPolicy {

    private RealtimeEventPolicy() {
    }

    public static boolean hasBoardRoute(String boardId) {
        return StringUtils.hasText(boardId);
    }

    public static boolean hasUserRoute(String userId) {
        return StringUtils.hasText(userId);
    }

    public static String normalizeId(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
