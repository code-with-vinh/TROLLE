package mss.kanban.boardsservices.infrastructure.persistence.repository;

import mss.kanban.boardsservices.infrastructure.persistence.entity.BoardJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface SpringDataBoardRepository extends JpaRepository<BoardJpaEntity, String> {
    Optional<BoardJpaEntity> findByBoardCode(String boardCode);
    boolean existsByBoardCode(String boardCode);

    @Query("SELECT b FROM BoardJpaEntity b WHERE b.id IN " +
            "(SELECT m.boardId FROM BoardMemberJpaEntity m WHERE m.userId = :userId) " +
            "ORDER BY b.createdAt DESC")
    List<BoardJpaEntity> findAllByMemberUserId(String userId);
}
