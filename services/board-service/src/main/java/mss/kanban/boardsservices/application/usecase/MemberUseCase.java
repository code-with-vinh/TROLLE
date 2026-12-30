package mss.kanban.boardsservices.application.usecase;

import mss.kanban.boardsservices.application.command.ChangeMemberRoleCommand;
import mss.kanban.boardsservices.application.dto.BoardMemberResult;

import java.util.List;

public interface MemberUseCase {

    List<BoardMemberResult> getMembers(String currentUserId, String boardId);

    BoardMemberResult changeMemberRole(String currentUserId, String boardId, String userId, ChangeMemberRoleCommand command);

    void removeMember(String currentUserId, String boardId, String userId);

    void leaveBoard(String currentUserId, String boardId);
}
