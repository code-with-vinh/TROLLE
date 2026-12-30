package mss.kanban.tasksservice.domain.aggregate;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TaskTest {

    private Task newTask() {
        return Task.create("board-1", "col-1", "  My Task  ", " desc ", "HIGH",
                null, null, null, null, " user-2 ", "creator-1",
                (short) 3, true, "  waiting  ", "0|a:");
    }

    @Test
    void create_trimsAndNormalizes() {
        Task task = newTask();
        assertThat(task.getTitle()).isEqualTo("My Task");
        assertThat(task.getDescription()).isEqualTo("desc");
        assertThat(task.getPriority()).isEqualTo("HIGH");
        assertThat(task.getAssigneeId()).isEqualTo("user-2");
        assertThat(task.isBlocked()).isTrue();
        assertThat(task.getBlockedReason()).isEqualTo("waiting");
    }

    @Test
    void create_blankRequiredField_throws() {
        assertThatThrownBy(() -> Task.create("board-1", " ", "title", null, "MEDIUM",
                null, null, null, null, null, "creator-1",
                null, false, null, "0|a:"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void unblock_clearsBlockedReason() {
        Task task = newTask();
        task.updateDetails(null, null, null, null, null, null, null, null, false, null);
        assertThat(task.isBlocked()).isFalse();
        assertThat(task.getBlockedReason()).isNull();
    }

    @Test
    void moveTo_changesColumnAndPosition() {
        Task task = newTask();
        task.moveTo("col-2", "0|b:");
        assertThat(task.getColumnId()).isEqualTo("col-2");
        assertThat(task.getPosition()).isEqualTo("0|b:");
    }

    @Test
    void assignAndUnassign() {
        Task task = newTask();
        task.assignTo("user-9");
        assertThat(task.getAssigneeId()).isEqualTo("user-9");
        task.unassign();
        assertThat(task.getAssigneeId()).isNull();
    }

    @Test
    void softDeleteThenRestore() {
        Task task = newTask();
        task.softDelete(null);
        assertThat(task.getDeletedAt()).isNotNull();
        task.restore("0|z:");
        assertThat(task.getDeletedAt()).isNull();
    }

    @Test
    void block_withNoReason_shouldThrow() {
        assertThatThrownBy(() -> Task.create("board-1", "col-1", "title", null, "MEDIUM",
                null, null, null, null, null, "creator-1",
                null, true, null, "0|a:"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("blockedReason is required");
    }

    @Test
    void updateDetails_blockWithNoReason_shouldThrow() {
        Task task = newTask();
        assertThatThrownBy(() -> task.updateDetails(null, null, null, null, null, null, null, null, true, ""))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("blockedReason is required");
    }
}
