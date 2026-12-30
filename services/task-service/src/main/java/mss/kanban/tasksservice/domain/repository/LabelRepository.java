package mss.kanban.tasksservice.domain.repository;

import mss.kanban.tasksservice.domain.entity.Label;

import java.util.List;
import java.util.Optional;

public interface LabelRepository {

    Label save(Label label);

    List<Label> findByBoardIdOrderByNameAsc(String boardId);

    Optional<Label> findById(String id);

    Optional<Label> findByIdAndBoardId(String id, String boardId);

    List<Label> findAllById(List<String> ids);

    void delete(Label label);
}
