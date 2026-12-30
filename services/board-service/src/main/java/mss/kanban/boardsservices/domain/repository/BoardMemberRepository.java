package mss.kanban.boardsservices.domain.repository;

import mss.kanban.boardsservices.domain.entity.BoardMember;

import java.util.List;
import java.util.Optional;

public interface BoardMemberRepository {

    BoardMember save(BoardMember member);

    List<BoardMember> findAllByBoardId(String boardId);

    Optional<BoardMember> findByBoardIdAndUserId(String boardId, String userId);

    boolean existsByBoardIdAndUserId(String boardId, String userId);

    void deleteByBoardIdAndUserId(String boardId, String userId);

    long countByBoardIdAndRole(String boardId, String role);

    void delete(BoardMember member);
}
