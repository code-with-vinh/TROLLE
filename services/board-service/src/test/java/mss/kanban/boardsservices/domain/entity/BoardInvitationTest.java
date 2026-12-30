package mss.kanban.boardsservices.domain.entity;

import mss.kanban.boardsservices.domain.vo.InvitationStatus;
import mss.kanban.boardsservices.domain.vo.MemberRole;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BoardInvitationTest {

    private BoardInvitation pending() {
        return BoardInvitation.create("board-1", "User@Example.com", "ADMIN",
                "hash", "inviter-1", OffsetDateTime.now().plusDays(7));
    }

    @Test
    void create_normalizesEmailAndKeepsRole() {
        BoardInvitation inv = pending();
        assertThat(inv.getEmail()).isEqualTo("user@example.com");
        assertThat(inv.getInvitedRole()).isEqualTo(MemberRole.ADMIN);
        assertThat(inv.isPending()).isTrue();
    }

    @Test
    void create_invalidRole_throws() {
        assertThatThrownBy(() -> BoardInvitation.create("b", "e@e.com", "OWNER",
                "h", "i", OffsetDateTime.now().plusDays(1)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void accept_marksAccepted() {
        BoardInvitation inv = pending();
        inv.accept();
        assertThat(inv.getStatus()).isEqualTo(InvitationStatus.ACCEPTED.name());
        assertThat(inv.getRespondedAt()).isNotNull();
    }

    @Test
    void accept_whenExpired_throwsAndMarksExpired() {
        BoardInvitation inv = BoardInvitation.create("b", "e@e.com", "MEMBER",
                "h", "i", OffsetDateTime.now().minusDays(1));
        assertThatThrownBy(inv::accept).isInstanceOf(IllegalArgumentException.class);
        assertThat(inv.getStatus()).isEqualTo(InvitationStatus.EXPIRED.name());
    }

    @Test
    void decline_marksDeclined() {
        BoardInvitation inv = pending();
        inv.decline();
        assertThat(inv.getStatus()).isEqualTo(InvitationStatus.DECLINED.name());
    }

    @Test
    void accept_whenNotPending_throws() {
        BoardInvitation inv = pending();
        inv.decline();
        assertThatThrownBy(inv::accept).isInstanceOf(IllegalArgumentException.class);
    }
}
