package mss.kanban.tasksservice.application.usecase;

/**
 * Sinh va doc chuoi position cua task theo dinh dang "0|<base36>:".
 *
 * Cot tasks.position duoc sap xep bang ORDER BY tren KIEU CHUOI, nen phan base36
 * bat buoc phai co DO DAI CO DINH va zero-pad. Neu de do dai thay doi thi thu tu
 * chuoi khac thu tu so: "1jk" (2000) < "rs" (1000), khien danh sach hien sai thu tu
 * va ham lay max position tra ve nham gia tri.
 */
final class TaskPositions {

    /** Khoang cach mac dinh giua hai task lien tiep. */
    static final long STEP = 1000L;

    /** 36^7 > 78 ty, du cho moi kich thuoc board thuc te. */
    private static final int WIDTH = 7;
    private static final int RADIX = 36;

    private TaskPositions() {
    }

    static String encode(long rank) {
        if (rank < 0) {
            throw new IllegalArgumentException("Task rank must not be negative: " + rank);
        }
        String digits = Long.toString(rank, RADIX);
        if (digits.length() > WIDTH) {
            throw new IllegalStateException("Task rank overflowed the position width: " + rank);
        }
        return "0|" + "0".repeat(WIDTH - digits.length()) + digits + ":";
    }

    static long decode(String position) {
        int start = position.indexOf('|') + 1;
        int end = position.lastIndexOf(':');
        if (start <= 0 || end <= start) {
            throw new IllegalArgumentException("Malformed task position: " + position);
        }
        return Long.parseLong(position.substring(start, end), RADIX);
    }

    /** Rank dung giua hai moc; tra ve -1 khi khong con khe trong de chen. */
    static long midpoint(long lower, long upper) {
        long mid = lower + (upper - lower) / 2;
        return (mid > lower && mid < upper) ? mid : -1L;
    }
}
