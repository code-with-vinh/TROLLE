package mss.kanban.boardsservices.domain.repository;

import mss.kanban.boardsservices.domain.aggregate.Board;

import java.util.List;
import java.util.Optional;

public interface BoardRepository {

    Board save(Board board);

    Optional<Board> findById(String id);

    boolean existsById(String id);

    void delete(Board board);

    Optional<Board> findByBoardCode(String boardCode);

    boolean existsByBoardCode(String boardCode);

    List<Board> findAllByMemberUserId(String userId);
}
