package mss.kanban.tasksservice.infrastructure.persistence;

import lombok.RequiredArgsConstructor;
import mss.kanban.tasksservice.domain.entity.Label;
import mss.kanban.tasksservice.domain.repository.LabelRepository;
import mss.kanban.tasksservice.infrastructure.persistence.repository.SpringDataLabelRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class LabelRepositoryImpl implements LabelRepository {

    private final SpringDataLabelRepository delegate;
    private final TaskPersistenceMapper mapper;

    @Override
    public Label save(Label label) {
        return mapper.toDomain(delegate.save(mapper.toJpa(label)));
    }

    @Override
    public List<Label> findByBoardIdOrderByNameAsc(String boardId) {
        return delegate.findByBoardIdOrderByNameAsc(boardId).stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<Label> findById(String id) {
        return delegate.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<Label> findByIdAndBoardId(String id, String boardId) {
        return delegate.findByIdAndBoardId(id, boardId).map(mapper::toDomain);
    }

    @Override
    public List<Label> findAllById(List<String> ids) {
        return delegate.findAllById(ids).stream().map(mapper::toDomain).toList();
    }

    @Override
    public void delete(Label label) {
        delegate.delete(mapper.toJpa(label));
    }
}
