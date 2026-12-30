package mss.kanban.boardsservices.infrastructure.persistence;

import lombok.RequiredArgsConstructor;
import mss.kanban.boardsservices.domain.aggregate.Board;
import mss.kanban.boardsservices.domain.repository.BoardRepository;
import mss.kanban.boardsservices.infrastructure.persistence.repository.SpringDataBoardRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class BoardRepositoryImpl implements BoardRepository {

    private final SpringDataBoardRepository delegate;
    private final BoardPersistenceMapper mapper;

    @Override
    public Board save(Board board) {
        return mapper.toDomain(delegate.save(mapper.toJpa(board)));
    }

    @Override
    public Optional<Board> findById(String id) {
        return delegate.findById(id).map(mapper::toDomain);
    }

    @Override
    public boolean existsById(String id) {
        return delegate.existsById(id);
    }

    @Override
    public void delete(Board board) {
        delegate.delete(mapper.toJpa(board));
    }

    @Override
    public Optional<Board> findByBoardCode(String boardCode) {
        return delegate.findByBoardCode(boardCode).map(mapper::toDomain);
    }

    @Override
    public boolean existsByBoardCode(String boardCode) {
        return delegate.existsByBoardCode(boardCode);
    }

    @Override
    public List<Board> findAllByMemberUserId(String userId) {
        return delegate.findAllByMemberUserId(userId).stream().map(mapper::toDomain).toList();
    }
}
