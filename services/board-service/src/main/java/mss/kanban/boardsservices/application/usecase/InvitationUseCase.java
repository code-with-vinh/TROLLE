package mss.kanban.boardsservices.application.usecase;

import mss.kanban.boardsservices.application.command.InviteMemberCommand;
import mss.kanban.boardsservices.application.dto.BoardInvitationResult;

import java.util.List;

public interface InvitationUseCase {

    BoardInvitationResult inviteMember(String currentUserId, String boardId, InviteMemberCommand command);

    BoardInvitationResult acceptInvitation(String token, String currentUserId);

    String declineInvitation(String token);

    List<BoardInvitationResult> getPendingInvitations(String currentUserId, String boardId);

    void cancelInvitation(String currentUserId, String boardId, String invitationId);

    BoardInvitationResult getInvitation(String token);
}

