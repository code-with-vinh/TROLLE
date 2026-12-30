package mss.kanban.boardsservices.domain.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import mss.kanban.boardsservices.domain.vo.JoinMethod;
import mss.kanban.boardsservices.domain.vo.MemberRole;

import java.time.OffsetDateTime;

@Getter
@Setter
@NoArgsConstructor
public class BoardMember {

    private String id;
    private String boardId;
    private String userId;
    private String role = MemberRole.MEMBER.name();
    private String joinMethod = JoinMethod.INVITED.name();
    private String invitedBy;
    private boolean favorite = false;
    private OffsetDateTime joinedAt;

    // ── Factory Methods ──

    public static BoardMember createOwner(String boardId, String userId) {
        BoardMember member = new BoardMember();
        member.setBoardId(boardId);
        member.setUserId(userId);
        member.setRole(MemberRole.OWNER.name());
        member.setJoinMethod(JoinMethod.OWNER.name());
        return member;
    }

    public static BoardMember createMember(String boardId, String userId, JoinMethod joinMethod) {
        BoardMember member = new BoardMember();
        member.setBoardId(boardId);
        member.setUserId(userId);
        member.setRole(MemberRole.MEMBER.name());
        member.setJoinMethod(joinMethod.name());
        return member;
    }

    public static BoardMember createWithRole(String boardId, String userId, MemberRole role, JoinMethod joinMethod, String invitedBy) {
        BoardMember member = new BoardMember();
        member.setBoardId(boardId);
        member.setUserId(userId);
        member.setRole(role.name());
        member.setJoinMethod(joinMethod.name());
        member.setInvitedBy(invitedBy);
        return member;
    }

    // ── Domain Behavior ──

    public boolean isAdmin() {
        return MemberRole.fromString(this.role).isAdmin();
    }

    public boolean isOwner() {
        return MemberRole.fromString(this.role).isOwner();
    }

    public void changeRole(MemberRole newRole) {
        if (this.isOwner()) {
            throw new IllegalArgumentException("Cannot change the owner's role. Transfer ownership instead.");
        }
        this.role = newRole.name();
    }

    public void promoteToOwner() {
        this.role = MemberRole.OWNER.name();
        this.joinMethod = JoinMethod.OWNER.name();
    }

    public void demoteToAdmin() {
        this.role = MemberRole.ADMIN.name();
    }
}
