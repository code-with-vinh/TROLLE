package mss.kanban.boardsservices.infrastructure.persistence;

import mss.kanban.boardsservices.domain.aggregate.Board;
import mss.kanban.boardsservices.domain.entity.BoardInvitation;
import mss.kanban.boardsservices.domain.entity.BoardMember;
import mss.kanban.boardsservices.domain.entity.KanbanColumn;
import mss.kanban.boardsservices.infrastructure.persistence.entity.BoardInvitationJpaEntity;
import mss.kanban.boardsservices.infrastructure.persistence.entity.BoardJpaEntity;
import mss.kanban.boardsservices.infrastructure.persistence.entity.BoardMemberJpaEntity;
import mss.kanban.boardsservices.infrastructure.persistence.entity.KanbanColumnJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class BoardPersistenceMapper {

    public Board toDomain(BoardJpaEntity source) {
        Board target = new Board();
        target.setId(source.getId());
        target.setCreatedAt(source.getCreatedAt());
        target.setUpdatedAt(source.getUpdatedAt());
        target.setTitle(source.getTitle());
        target.setDescription(source.getDescription());
        target.setBoardCode(source.getBoardCode());
        target.setVisibility(source.getVisibility());
        target.setOwnerId(source.getOwnerId());
        target.setBackgroundType(source.getBackgroundType());
        target.setBackgroundValue(source.getBackgroundValue());
        target.setDefaultAssigneeId(source.getDefaultAssigneeId());
        target.setArchived(source.isArchived());
        target.setArchivedAt(source.getArchivedAt());
        target.setArchivedBy(source.getArchivedBy());
        return target;
    }

    public BoardJpaEntity toJpa(Board source) {
        BoardJpaEntity target = new BoardJpaEntity();
        target.setId(source.getId());
        target.setCreatedAt(source.getCreatedAt());
        target.setUpdatedAt(source.getUpdatedAt());
        target.setTitle(source.getTitle());
        target.setDescription(source.getDescription());
        target.setBoardCode(source.getBoardCode());
        target.setVisibility(source.getVisibility());
        target.setOwnerId(source.getOwnerId());
        target.setBackgroundType(source.getBackgroundType());
        target.setBackgroundValue(source.getBackgroundValue());
        target.setDefaultAssigneeId(source.getDefaultAssigneeId());
        target.setArchived(source.isArchived());
        target.setArchivedAt(source.getArchivedAt());
        target.setArchivedBy(source.getArchivedBy());
        return target;
    }

    public KanbanColumn toDomain(KanbanColumnJpaEntity source) {
        KanbanColumn target = new KanbanColumn();
        target.setId(source.getId());
        target.setCreatedAt(source.getCreatedAt());
        target.setUpdatedAt(source.getUpdatedAt());
        target.setBoardId(source.getBoardId());
        target.setTitle(source.getTitle());
        target.setPosition(source.getPosition());
        target.setColor(source.getColor());
        target.setWipLimit(source.getWipLimit());
        target.setDoneColumn(source.isDoneColumn());
        return target;
    }

    public KanbanColumnJpaEntity toJpa(KanbanColumn source) {
        KanbanColumnJpaEntity target = new KanbanColumnJpaEntity();
        target.setId(source.getId());
        target.setCreatedAt(source.getCreatedAt());
        target.setUpdatedAt(source.getUpdatedAt());
        target.setBoardId(source.getBoardId());
        target.setTitle(source.getTitle());
        target.setPosition(source.getPosition());
        target.setColor(source.getColor());
        target.setWipLimit(source.getWipLimit());
        target.setDoneColumn(source.isDoneColumn());
        return target;
    }

    public BoardMember toDomain(BoardMemberJpaEntity source) {
        BoardMember target = new BoardMember();
        target.setId(source.getId());
        target.setBoardId(source.getBoardId());
        target.setUserId(source.getUserId());
        target.setRole(source.getRole());
        target.setJoinMethod(source.getJoinMethod());
        target.setInvitedBy(source.getInvitedBy());
        target.setFavorite(source.isFavorite());
        target.setJoinedAt(source.getJoinedAt());
        return target;
    }

    public BoardMemberJpaEntity toJpa(BoardMember source) {
        BoardMemberJpaEntity target = new BoardMemberJpaEntity();
        target.setId(source.getId());
        target.setBoardId(source.getBoardId());
        target.setUserId(source.getUserId());
        target.setRole(source.getRole());
        target.setJoinMethod(source.getJoinMethod());
        target.setInvitedBy(source.getInvitedBy());
        target.setFavorite(source.isFavorite());
        target.setJoinedAt(source.getJoinedAt());
        return target;
    }

    public BoardInvitation toDomain(BoardInvitationJpaEntity source) {
        BoardInvitation target = new BoardInvitation();
        target.setId(source.getId());
        target.setBoardId(source.getBoardId());
        target.setEmail(source.getEmail());
        target.setRole(source.getRole());
        target.setTokenHash(source.getTokenHash());
        target.setInvitedBy(source.getInvitedBy());
        target.setStatus(source.getStatus());
        target.setExpiresAt(source.getExpiresAt());
        target.setRespondedAt(source.getRespondedAt());
        target.setCreatedAt(source.getCreatedAt());
        return target;
    }

    public BoardInvitationJpaEntity toJpa(BoardInvitation source) {
        BoardInvitationJpaEntity target = new BoardInvitationJpaEntity();
        target.setId(source.getId());
        target.setBoardId(source.getBoardId());
        target.setEmail(source.getEmail());
        target.setRole(source.getRole());
        target.setTokenHash(source.getTokenHash());
        target.setInvitedBy(source.getInvitedBy());
        target.setStatus(source.getStatus());
        target.setExpiresAt(source.getExpiresAt());
        target.setRespondedAt(source.getRespondedAt());
        target.setCreatedAt(source.getCreatedAt());
        return target;
    }
}
