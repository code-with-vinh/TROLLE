package mss.kanban.boardsservices.domain.repository;

import mss.kanban.boardsservices.domain.entity.BoardInvitation;

import java.util.List;
import java.util.Optional;

public interface BoardInvitationRepository {

    BoardInvitation save(BoardInvitation invitation);

    Optional<BoardInvitation> findById(String id);

    Optional<BoardInvitation> findByTokenHashAndStatus(String tokenHash, String status);

    Optional<BoardInvitation> findByTokenHash(String tokenHash);

    List<BoardInvitation> findAllByBoardIdAndStatus(String boardId, String status);


    boolean existsByBoardIdAndEmailIgnoreCaseAndStatus(String boardId, String email, String status);

    void delete(BoardInvitation invitation);
}
