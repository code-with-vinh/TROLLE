package mss.kanban.realtime.application.usecase;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mss.kanban.event.task.TaskAssignedEvent;
import mss.kanban.event.task.TaskCreatedEvent;
import mss.kanban.event.task.TaskMentionedEvent;
import mss.kanban.event.task.TaskMovedEvent;
import mss.kanban.realtime.application.port.out.RealtimeMessagePublisher;
import mss.kanban.realtime.domain.model.RealtimeEventType;
import mss.kanban.realtime.domain.model.RealtimeMessage;
import mss.kanban.realtime.domain.service.RealtimeEventPolicy;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class RealtimeEventUseCaseService implements RealtimeEventUseCase {

    private final RealtimeMessagePublisher realtimeMessagePublisher;

    @Override
    public void publishTaskCreated(TaskCreatedEvent event) {
        String boardId = RealtimeEventPolicy.normalizeId(event.getBoardId());
        if (!RealtimeEventPolicy.hasBoardRoute(boardId)) {
            log.warn("Skip TASK_CREATED realtime event because boardId is missing. taskId={}", event.getTaskId());
            return;
        }

        realtimeMessagePublisher.broadcastToBoard(boardId, new RealtimeMessage(
                RealtimeEventType.TASK_CREATED,
                boardId,
                null,
                event,
                event.getOccurredAt()
        ));
    }

    @Override
    public void publishTaskMoved(TaskMovedEvent event) {
        String boardId = RealtimeEventPolicy.normalizeId(event.getBoardId());
        if (!RealtimeEventPolicy.hasBoardRoute(boardId)) {
            log.warn("Skip TASK_MOVED realtime event because boardId is missing. taskId={}", event.getTaskId());
            return;
        }

        realtimeMessagePublisher.broadcastToBoard(boardId, new RealtimeMessage(
                RealtimeEventType.TASK_MOVED,
                boardId,
                null,
                event,
                event.getOccurredAt()
        ));
    }

    @Override
    public void publishTaskAssigned(TaskAssignedEvent event) {
        String boardId = RealtimeEventPolicy.normalizeId(event.getBoardId());
        String assigneeId = RealtimeEventPolicy.normalizeId(event.getAssigneeId());
        if (!RealtimeEventPolicy.hasBoardRoute(boardId)) {
            log.warn("Skip TASK_ASSIGNED board broadcast because boardId is missing. taskId={}", event.getTaskId());
        } else {
            realtimeMessagePublisher.broadcastToBoard(boardId, new RealtimeMessage(
                    RealtimeEventType.TASK_ASSIGNED,
                    boardId,
                    assigneeId,
                    event,
                    event.getOccurredAt()
            ));
        }

        if (RealtimeEventPolicy.hasUserRoute(assigneeId)) {
            realtimeMessagePublisher.sendToUser(assigneeId, new RealtimeMessage(
                    RealtimeEventType.TASK_ASSIGNED,
                    boardId,
                    assigneeId,
                    event,
                    event.getOccurredAt()
            ));
        }
    }

    @Override
    public void publishTaskMentioned(TaskMentionedEvent event) {
        String boardId = RealtimeEventPolicy.normalizeId(event.getBoardId());
        String mentionedUserId = RealtimeEventPolicy.normalizeId(event.getMentionedUserId());
        if (!RealtimeEventPolicy.hasBoardRoute(boardId)) {
            log.warn("Skip USER_MENTIONED board broadcast because boardId is missing. taskId={}", event.getTaskId());
        } else {
            realtimeMessagePublisher.broadcastToBoard(boardId, new RealtimeMessage(
                    RealtimeEventType.USER_MENTIONED,
                    boardId,
                    mentionedUserId,
                    event,
                    event.getOccurredAt()
            ));
        }

        if (RealtimeEventPolicy.hasUserRoute(mentionedUserId)) {
            realtimeMessagePublisher.sendToUser(mentionedUserId, new RealtimeMessage(
                    RealtimeEventType.USER_MENTIONED,
                    boardId,
                    mentionedUserId,
                    event,
                    event.getOccurredAt()
            ));
        }
    }

    @Override
    public void publishBoardUpdated(mss.kanban.event.board.BoardUpdatedEvent event) {
        String boardId = RealtimeEventPolicy.normalizeId(event.boardId());
        if (!RealtimeEventPolicy.hasBoardRoute(boardId)) {
            log.warn("Skip BOARD_UPDATED realtime event because boardId is missing. boardId={}", event.boardId());
            return;
        }

        realtimeMessagePublisher.broadcastToBoard(boardId, new RealtimeMessage(
                RealtimeEventType.BOARD_UPDATED,
                boardId,
                null,
                event,
                event.occurredAt() != null ? event.occurredAt().toLocalDateTime() : null
        ));
    }

}
