package mss.kanban.boardsservices.infrastructure;

import mss.kanban.boardsservices.application.port.out.LexoRankPort;
import org.springframework.stereotype.Component;

/**
 * Simple LexoRank-style position generator.
 * Generates string-sortable position keys for column ordering.
 */
@Component
public class LexoRankService implements LexoRankPort {

    private static final String MID = "n";

    @Override
    public String initial() {
        return MID;
    }

    @Override
    public String after(String position) {
        return position + MID;
    }

    @Override
    public String between(String before, String after) {
        int maxLen = Math.max(before.length(), after.length());
        String a = pad(before, maxLen);
        String b = pad(after, maxLen);

        for (int i = 0; i < maxLen; i++) {
            char ca = a.charAt(i);
            char cb = b.charAt(i);
            if (cb - ca > 1) {
                return before.substring(0, i) + (char) (ca + (cb - ca) / 2);
            }
        }
        return before + MID;
    }

    private String pad(String s, int length) {
        if (s.length() >= length) return s;
        StringBuilder sb = new StringBuilder(s);
        while (sb.length() < length) {
            sb.append('a');
        }
        return sb.toString();
    }
}
