package mss.kanban.boardsservices.application.port.out;

import mss.kanban.event.board.BoardInvitationCreatedEvent;

public interface BoardEventPublisherPort {
    void publishBoardUpdated(String boardId, String updatedBy, String changeType);
    void publishBoardInvitationCreated(BoardInvitationCreatedEvent event);
}

