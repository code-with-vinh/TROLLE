package mss.kanban.tasksservice.infrastructure.persistence;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import mss.kanban.tasksservice.domain.entity.CustomFieldDefinition;
import mss.kanban.tasksservice.domain.repository.CustomFieldDefinitionRepository;
import mss.kanban.tasksservice.infrastructure.persistence.entity.CustomFieldDefinitionJpaEntity;
import mss.kanban.tasksservice.infrastructure.persistence.repository.SpringDataCustomFieldDefinitionRepository;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class CustomFieldDefinitionRepositoryImpl implements CustomFieldDefinitionRepository {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private static final TypeReference<List<String>> STRING_LIST = new TypeReference<>() {
    };

    private final SpringDataCustomFieldDefinitionRepository delegate;

    @Override
    public CustomFieldDefinition save(CustomFieldDefinition definition) {
        return toDomain(delegate.save(toJpa(definition)));
    }

    @Override
    public List<CustomFieldDefinition> findByBoardIdOrderByPositionAscNameAsc(String boardId) {
        return delegate.findByBoardIdOrderByPositionAscNameAsc(boardId).stream().map(this::toDomain).toList();
    }

    @Override
    public Optional<CustomFieldDefinition> findById(String id) {
        return delegate.findById(id).map(this::toDomain);
    }

    @Override
    public boolean existsByBoardIdAndLowerName(String boardId, String name) {
        return delegate.existsByBoardIdAndNameIgnoreCase(boardId, name);
    }

    @Override
    public int maxPositionForBoard(String boardId) {
        return delegate.findMaxPosition(boardId);
    }

    @Override
    public void delete(CustomFieldDefinition definition) {
        delegate.deleteById(definition.getId());
    }

    private CustomFieldDefinitionJpaEntity toJpa(CustomFieldDefinition source) {
        CustomFieldDefinitionJpaEntity target = new CustomFieldDefinitionJpaEntity();
        target.setId(source.getId());
        target.setBoardId(source.getBoardId());
        target.setName(source.getName());
        target.setFieldType(source.getFieldType());
        target.setOptions(writeOptions(source.getOptions()));
        target.setShowOnCard(source.isShowOnCard());
        target.setPosition(source.getPosition());
        target.setCreatedAt(source.getCreatedAt());
        target.setUpdatedAt(source.getUpdatedAt());
        return target;
    }

    private CustomFieldDefinition toDomain(CustomFieldDefinitionJpaEntity source) {
        CustomFieldDefinition target = new CustomFieldDefinition();
        target.setId(source.getId());
        target.setBoardId(source.getBoardId());
        target.setName(source.getName());
        target.setFieldType(source.getFieldType());
        target.setOptions(readOptions(source.getOptions()));
        target.setShowOnCard(source.isShowOnCard());
        target.setPosition(source.getPosition());
        target.setCreatedAt(source.getCreatedAt());
        target.setUpdatedAt(source.getUpdatedAt());
        return target;
    }

    private String writeOptions(List<String> options) {
        if (options == null || options.isEmpty()) {
            return null;
        }
        try {
            return OBJECT_MAPPER.writeValueAsString(options);
        } catch (Exception ex) {
            throw new IllegalArgumentException("Invalid custom field options.", ex);
        }
    }

    private List<String> readOptions(String json) {
        if (!StringUtils.hasText(json)) {
            return List.of();
        }
        try {
            return OBJECT_MAPPER.readValue(json, STRING_LIST);
        } catch (Exception ex) {
            return List.of();
        }
    }
}
