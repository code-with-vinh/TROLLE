package mss.kanban.boardsservices.domain.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import mss.kanban.boardsservices.domain.vo.InvitationStatus;
import mss.kanban.boardsservices.domain.vo.MemberRole;

import java.time.OffsetDateTime;

@Getter
@Setter
@NoArgsConstructor
public class BoardInvitation {

    private String id;
    private String boardId;
    private String email;
    private String role = MemberRole.MEMBER.name();
    private String tokenHash;
    private String invitedBy;
    private String status = InvitationStatus.PENDING.name();
    private OffsetDateTime expiresAt;
    private OffsetDateTime respondedAt;
    private OffsetDateTime createdAt;

    // ── Factory Method ──

    public static BoardInvitation create(String boardId, String email, String role,
                                         String tokenHash, String invitedBy, OffsetDateTime expiresAt) {
        BoardInvitation invitation = new BoardInvitation();
        invitation.setBoardId(boardId);
        invitation.setEmail(email.trim().toLowerCase());
        invitation.setRole(resolveRole(role));
        invitation.setTokenHash(tokenHash);
        invitation.setInvitedBy(invitedBy);
        invitation.setExpiresAt(expiresAt);
        invitation.setStatus(InvitationStatus.PENDING.name());
        return invitation;
    }

    // ── Domain Behavior ──

    public boolean isPending() {
        return InvitationStatus.PENDING.name().equals(this.status);
    }

    public boolean isExpired() {
        return this.expiresAt != null && this.expiresAt.isBefore(OffsetDateTime.now());
    }

    public void accept() {
        validateCanRespond();
        if (isExpired()) {
            this.status = InvitationStatus.EXPIRED.name();
            throw new IllegalArgumentException("Invitation has expired.");
        }
        this.status = InvitationStatus.ACCEPTED.name();
        this.respondedAt = OffsetDateTime.now();
    }

    public void decline() {
        validateCanRespond();
        this.status = InvitationStatus.DECLINED.name();
        this.respondedAt = OffsetDateTime.now();
    }

    public void markExpired() {
        this.status = InvitationStatus.EXPIRED.name();
    }

    public MemberRole getInvitedRole() {
        return MemberRole.fromString(this.role);
    }

    // ── Private Helpers ──

    private void validateCanRespond() {
        if (!isPending()) {
            throw new IllegalArgumentException("Invitation is not pending.");
        }
    }

    private static String resolveRole(String role) {
        if (role == null || role.isBlank()) {
            return MemberRole.MEMBER.name();
        }
        String normalized = role.trim().toUpperCase();
        if (!("ADMIN".equals(normalized) || "MEMBER".equals(normalized))) {
            throw new IllegalArgumentException("Invalid role. Allowed: ADMIN, MEMBER.");
        }
        return normalized;
    }
}
