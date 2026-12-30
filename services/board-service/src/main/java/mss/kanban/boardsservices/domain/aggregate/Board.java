package mss.kanban.boardsservices.domain.aggregate;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import mss.kanban.boardsservices.domain.vo.BackgroundType;
import mss.kanban.boardsservices.domain.vo.Visibility;

import java.time.OffsetDateTime;

@Getter
@Setter
@NoArgsConstructor
public class Board {

    private String id;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
    private String title;
    private String description;
    private String boardCode;
    private String visibility = Visibility.PRIVATE.name();
    private String ownerId;
    private String backgroundType = BackgroundType.COLOR.name();
    private String backgroundValue;
    private String defaultAssigneeId;
    private boolean archived = false;
    private OffsetDateTime archivedAt;
    private String archivedBy;

    // ── Factory Method ──

    public static Board create(String title, String description, String visibility,
                               String ownerId, String backgroundType, String backgroundValue,
                               String boardCode) {
        Board board = new Board();
        board.setTitle(title.trim());
        board.setDescription(description);
        board.setVisibility(resolveVisibility(visibility));
        board.setOwnerId(ownerId);
        board.setBackgroundType(resolveBackgroundType(backgroundType));
        board.setBackgroundValue(backgroundValue);
        board.setBoardCode(boardCode);
        return board;
    }

    // ── Domain Behavior ──

    public void updateDetails(String title, String description, String visibility,
                              String backgroundType, String backgroundValue) {
        if (title != null && !title.isBlank()) {
            this.title = title.trim();
        }
        if (description != null) {
            this.description = description;
        }
        if (visibility != null && !visibility.isBlank()) {
            this.visibility = resolveVisibility(visibility);
        }
        if (backgroundType != null && !backgroundType.isBlank()) {
            this.backgroundType = resolveBackgroundType(backgroundType);
        }
        if (backgroundValue != null) {
            this.backgroundValue = backgroundValue;
        }
    }

    public void archive(String userId) {
        if (this.archived) {
            throw new IllegalArgumentException("Board is already archived.");
        }
        this.archived = true;
        this.archivedAt = OffsetDateTime.now();
        this.archivedBy = userId;
    }

    public void unarchive() {
        if (!this.archived) {
            throw new IllegalArgumentException("Board is not archived.");
        }
        this.archived = false;
        this.archivedAt = null;
        this.archivedBy = null;
    }

    public void transferOwnership(String newOwnerId) {
        if (this.ownerId.equals(newOwnerId)) {
            throw new IllegalArgumentException("Cannot transfer ownership to yourself.");
        }
        this.ownerId = newOwnerId;
    }

    public void regenerateCode(String newCode) {
        this.boardCode = newCode;
    }

    public boolean allowsJoinByCode() {
        return Visibility.LINK.name().equals(this.visibility);
    }

    // ── Private Helpers ──

    private static String resolveVisibility(String value) {
        return (value == null || value.isBlank())
                ? Visibility.PRIVATE.name()
                : Visibility.fromString(value).name();
    }

    private static String resolveBackgroundType(String value) {
        return (value == null || value.isBlank())
                ? BackgroundType.COLOR.name()
                : BackgroundType.fromString(value).name();
    }
}
