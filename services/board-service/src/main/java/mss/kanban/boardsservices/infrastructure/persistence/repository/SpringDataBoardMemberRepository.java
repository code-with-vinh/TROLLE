package mss.kanban.boardsservices.infrastructure.persistence.repository;

import mss.kanban.boardsservices.infrastructure.persistence.entity.BoardMemberJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SpringDataBoardMemberRepository extends JpaRepository<BoardMemberJpaEntity, String> {
    List<BoardMemberJpaEntity> findAllByBoardId(String boardId);
    Optional<BoardMemberJpaEntity> findByBoardIdAndUserId(String boardId, String userId);
    boolean existsByBoardIdAndUserId(String boardId, String userId);
    void deleteByBoardIdAndUserId(String boardId, String userId);
    long countByBoardIdAndRole(String boardId, String role);
}
