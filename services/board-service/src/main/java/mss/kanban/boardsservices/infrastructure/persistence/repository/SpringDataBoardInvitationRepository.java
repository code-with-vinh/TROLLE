package mss.kanban.boardsservices.infrastructure.persistence.repository;

import mss.kanban.boardsservices.infrastructure.persistence.entity.BoardInvitationJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SpringDataBoardInvitationRepository extends JpaRepository<BoardInvitationJpaEntity, String> {
    Optional<BoardInvitationJpaEntity> findByTokenHashAndStatus(String tokenHash, String status);
    Optional<BoardInvitationJpaEntity> findByTokenHash(String tokenHash);
    List<BoardInvitationJpaEntity> findAllByBoardIdAndStatus(String boardId, String status);
    boolean existsByBoardIdAndEmailIgnoreCaseAndStatus(String boardId, String email, String status);

}
