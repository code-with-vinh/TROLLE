package mss.kanban.boardsservices.api.dto;

import mss.kanban.boardsservices.application.command.ChangeMemberRoleCommand;
import mss.kanban.boardsservices.application.command.CreateBoardCommand;
import mss.kanban.boardsservices.application.command.CreateColumnCommand;
import mss.kanban.boardsservices.application.command.InviteMemberCommand;
import mss.kanban.boardsservices.application.command.JoinBoardCommand;
import mss.kanban.boardsservices.application.command.MoveColumnCommand;
import mss.kanban.boardsservices.application.command.TransferOwnershipCommand;
import mss.kanban.boardsservices.application.command.UpdateBoardCommand;
import mss.kanban.boardsservices.application.command.UpdateColumnCommand;
import mss.kanban.boardsservices.application.dto.BoardInvitationResult;
import mss.kanban.boardsservices.application.dto.BoardMemberResult;
import mss.kanban.boardsservices.application.dto.BoardPermissionResult;
import mss.kanban.boardsservices.application.dto.BoardResult;
import mss.kanban.boardsservices.application.dto.ColumnResult;
import org.springframework.stereotype.Component;

/**
 * Mapper between API-layer DTOs and Application-layer commands/results.
 * Keeps the application layer free of presentation concerns.
 */
@Component
public class BoardMapper {

    // ── Request → Command ──

    public CreateBoardCommand toCommand(CreateBoardRequest request) {
        return new CreateBoardCommand(
                request.title(),
                request.description(),
                request.visibility(),
                request.backgroundType(),
                request.backgroundValue(),
                request.seedColumns()
        );
    }

    public UpdateBoardCommand toCommand(UpdateBoardRequest request) {
        return new UpdateBoardCommand(
                request.title(),
                request.description(),
                request.visibility(),
                request.backgroundType(),
                request.backgroundValue()
        );
    }

    public JoinBoardCommand toCommand(JoinBoardRequest request) {
        return new JoinBoardCommand(request.boardCode());
    }

    public TransferOwnershipCommand toCommand(TransferOwnershipRequest request) {
        return new TransferOwnershipCommand(request.newOwnerId());
    }

    public CreateColumnCommand toCommand(CreateColumnRequest request) {
        return new CreateColumnCommand(
                request.title(),
                request.color(),
                request.wipLimit(),
                request.isDoneColumn()
        );
    }

    public UpdateColumnCommand toCommand(UpdateColumnRequest request) {
        return new UpdateColumnCommand(
                request.title(),
                request.color(),
                request.wipLimit(),
                request.isDoneColumn()
        );
    }

    public MoveColumnCommand toCommand(MoveColumnRequest request) {
        return new MoveColumnCommand(request.previousColumnId(), request.nextColumnId());
    }

    public InviteMemberCommand toCommand(InviteMemberRequest request) {
        return new InviteMemberCommand(request.email(), request.role());
    }

    public ChangeMemberRoleCommand toCommand(ChangeMemberRoleRequest request) {
        return new ChangeMemberRoleCommand(request.role());
    }

    // ── Result → Response ──

    public BoardResponse toResponse(BoardResult result) {
        return new BoardResponse(
                result.id(),
                result.title(),
                result.description(),
                result.boardCode(),
                result.visibility(),
                result.ownerId(),
                result.backgroundType(),
                result.backgroundValue(),
                result.defaultAssigneeId(),
                result.archived(),
                result.archivedAt(),
                result.archivedBy(),
                result.favorite(),
                result.createdAt(),
                result.updatedAt()
        );
    }

    public BoardMemberResponse toResponse(BoardMemberResult result) {
        return new BoardMemberResponse(
                result.id(),
                result.boardId(),
                result.userId(),
                result.role(),
                result.joinMethod(),
                result.invitedBy(),
                result.joinedAt()
        );
    }

    public BoardInvitationResponse toResponse(BoardInvitationResult result) {
        return new BoardInvitationResponse(
                result.id(),
                result.boardId(),
                result.email(),
                result.role(),
                result.status(),
                result.invitedBy(),
                result.expiresAt(),
                result.createdAt(),
                result.token()
        );
    }

    public ColumnResponse toResponse(ColumnResult result) {
        return new ColumnResponse(
                result.id(),
                result.boardId(),
                result.title(),
                result.position(),
                result.color(),
                result.wipLimit(),
                result.isDoneColumn(),
                result.createdAt(),
                result.updatedAt()
        );
    }

    public PublicBoardResponse toPublicResponse(mss.kanban.boardsservices.application.dto.PublicBoardResult result) {
        return new PublicBoardResponse(
                result.board().id(),
                result.board().title(),
                result.board().description(),
                result.board().visibility(),
                result.board().backgroundType(),
                result.board().backgroundValue(),
                result.board().ownerId(),
                result.columns().stream().map(this::toResponse).toList()
        );
    }

    public BoardPermissionResponse toResponse(BoardPermissionResult result) {
        return new BoardPermissionResponse(
                result.boardId(),
                result.userId(),
                result.role(),
                result.allowed()
        );
    }
}
