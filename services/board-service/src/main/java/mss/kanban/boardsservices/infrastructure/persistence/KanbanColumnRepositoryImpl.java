package mss.kanban.boardsservices.infrastructure.persistence;

import lombok.RequiredArgsConstructor;
import mss.kanban.boardsservices.domain.entity.KanbanColumn;
import mss.kanban.boardsservices.domain.repository.KanbanColumnRepository;
import mss.kanban.boardsservices.infrastructure.persistence.repository.SpringDataKanbanColumnRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class KanbanColumnRepositoryImpl implements KanbanColumnRepository {

    private final SpringDataKanbanColumnRepository delegate;
    private final BoardPersistenceMapper mapper;

    @Override
    public KanbanColumn save(KanbanColumn column) {
        return mapper.toDomain(delegate.save(mapper.toJpa(column)));
    }

    @Override
    public List<KanbanColumn> findAllByBoardIdOrderByPosition(String boardId) {
        return delegate.findAllByBoardIdOrderByPosition(boardId).stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<KanbanColumn> findByIdAndBoardId(String id, String boardId) {
        return delegate.findByIdAndBoardId(id, boardId).map(mapper::toDomain);
    }

    @Override
    public long countByBoardId(String boardId) {
        return delegate.countByBoardId(boardId);
    }

    @Override
    public boolean existsByBoardId(String boardId) {
        return delegate.existsByBoardId(boardId);
    }

    @Override
    public void delete(KanbanColumn column) {
        delegate.delete(mapper.toJpa(column));
    }
}
