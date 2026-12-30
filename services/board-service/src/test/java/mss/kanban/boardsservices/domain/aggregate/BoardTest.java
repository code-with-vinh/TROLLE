package mss.kanban.boardsservices.domain.aggregate;

import mss.kanban.boardsservices.domain.vo.Visibility;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BoardTest {

    private Board newBoard() {
        return Board.create("My Board", "desc", "PRIVATE", "owner-1", "COLOR", "#fff", "ABC123");
    }

    @Test
    void create_setsDefaultsAndTrimsTitle() {
        Board board = Board.create("  Title  ", null, null, "owner-1", null, null, "CODE01");
        assertThat(board.getTitle()).isEqualTo("Title");
        assertThat(board.getVisibility()).isEqualTo(Visibility.PRIVATE.name());
        assertThat(board.getOwnerId()).isEqualTo("owner-1");
        assertThat(board.isArchived()).isFalse();
    }

    @Test
    void archive_setsArchivedFields() {
        Board board = newBoard();
        board.archive("owner-1");
        assertThat(board.isArchived()).isTrue();
        assertThat(board.getArchivedBy()).isEqualTo("owner-1");
        assertThat(board.getArchivedAt()).isNotNull();
    }

    @Test
    void archive_whenAlreadyArchived_throws() {
        Board board = newBoard();
        board.archive("owner-1");
        assertThatThrownBy(() -> board.archive("owner-1"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void unarchive_clearsArchivedFields() {
        Board board = newBoard();
        board.archive("owner-1");
        board.unarchive();
        assertThat(board.isArchived()).isFalse();
        assertThat(board.getArchivedAt()).isNull();
        assertThat(board.getArchivedBy()).isNull();
    }

    @Test
    void unarchive_whenNotArchived_throws() {
        Board board = newBoard();
        assertThatThrownBy(board::unarchive).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void transferOwnership_toSelf_throws() {
        Board board = newBoard();
        assertThatThrownBy(() -> board.transferOwnership("owner-1"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void transferOwnership_changesOwner() {
        Board board = newBoard();
        board.transferOwnership("owner-2");
        assertThat(board.getOwnerId()).isEqualTo("owner-2");
    }

    @Test
    void allowsJoinByCode_onlyWhenLinkVisibility() {
        Board board = newBoard();
        assertThat(board.allowsJoinByCode()).isFalse();
        board.updateDetails(null, null, "LINK", null, null);
        assertThat(board.allowsJoinByCode()).isTrue();
    }

    @Test
    void updateDetails_invalidVisibility_throws() {
        Board board = newBoard();
        assertThatThrownBy(() -> board.updateDetails(null, null, "WEIRD", null, null))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
