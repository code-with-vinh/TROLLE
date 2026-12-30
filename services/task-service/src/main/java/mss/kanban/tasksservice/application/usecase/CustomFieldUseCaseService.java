package mss.kanban.tasksservice.application.usecase;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import mss.kanban.common.exception.ResourceNotFoundException;
import mss.kanban.tasksservice.application.port.in.CustomFieldUseCase;
import mss.kanban.tasksservice.application.support.TaskAccessGuard;
import mss.kanban.tasksservice.application.support.TaskTextUtils;
import mss.kanban.tasksservice.domain.aggregate.Task;
import mss.kanban.tasksservice.domain.entity.CustomFieldDefinition;
import mss.kanban.tasksservice.domain.entity.TaskCustomFieldValue;
import mss.kanban.tasksservice.domain.repository.CustomFieldDefinitionRepository;
import mss.kanban.tasksservice.domain.repository.TaskCustomFieldValueRepository;
import mss.kanban.tasksservice.dto.request.CreateCustomFieldRequest;
import mss.kanban.tasksservice.dto.request.ReorderCustomFieldsRequest;
import mss.kanban.tasksservice.dto.request.SetCustomFieldValueRequest;
import mss.kanban.tasksservice.dto.request.UpdateCustomFieldRequest;
import mss.kanban.tasksservice.dto.response.CustomFieldResponse;
import mss.kanban.tasksservice.dto.response.TaskCustomFieldValueResponse;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CustomFieldUseCaseService implements CustomFieldUseCase {

    private static final String DROPDOWN = "DROPDOWN";

    private final CustomFieldDefinitionRepository definitionRepository;
    private final TaskCustomFieldValueRepository valueRepository;
    private final TaskAccessGuard accessGuard;

    @Override
    @Transactional
    public CustomFieldResponse createField(CreateCustomFieldRequest request, String actorId) {
        String boardId = TaskTextUtils.trim(request.boardId());
        accessGuard.ensureBoardAccess(actorId, boardId);

        String name = TaskTextUtils.requireText(request.name(), "Field name is required.");
        if (definitionRepository.existsByBoardIdAndLowerName(boardId, name)) {
            throw new IllegalArgumentException("A custom field with this name already exists on the board.");
        }

        CustomFieldDefinition definition = new CustomFieldDefinition();
        definition.setBoardId(boardId);
        definition.setName(name);
        definition.setFieldType(request.type());
        definition.setOptions(normalizeOptions(request.type(), request.options()));
        definition.setShowOnCard(Boolean.TRUE.equals(request.showOnCard()));
        definition.setPosition(definitionRepository.maxPositionForBoard(boardId) + 1);
        return toResponse(definitionRepository.save(definition));
    }

    @Override
    public List<CustomFieldResponse> getFields(String boardId, String actorId) {
        accessGuard.ensureBoardAccess(actorId, boardId);
        return definitionRepository.findByBoardIdOrderByPositionAscNameAsc(boardId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public CustomFieldResponse updateField(String fieldId, UpdateCustomFieldRequest request, String actorId) {
        CustomFieldDefinition definition = findField(fieldId);
        accessGuard.ensureBoardAccess(actorId, definition.getBoardId());

        if (StringUtils.hasText(request.name())) {
            String name = TaskTextUtils.trim(request.name());
            if (!name.equalsIgnoreCase(definition.getName())
                    && definitionRepository.existsByBoardIdAndLowerName(definition.getBoardId(), name)) {
                throw new IllegalArgumentException("A custom field with this name already exists on the board.");
            }
            definition.setName(name);
        }
        if (StringUtils.hasText(request.type())) {
            definition.setFieldType(request.type());
        }
        if (request.options() != null) {
            definition.setOptions(normalizeOptions(definition.getFieldType(), request.options()));
        }
        if (request.showOnCard() != null) {
            definition.setShowOnCard(request.showOnCard());
        }
        return toResponse(definitionRepository.save(definition));
    }

    @Override
    @Transactional
    public void deleteField(String fieldId, String actorId) {
        CustomFieldDefinition definition = findField(fieldId);
        accessGuard.ensureBoardAccess(actorId, definition.getBoardId());
        definitionRepository.delete(definition);
    }

    @Override
    @Transactional
    public List<CustomFieldResponse> reorderFields(ReorderCustomFieldsRequest request, String actorId) {
        String boardId = TaskTextUtils.trim(request.boardId());
        accessGuard.ensureBoardAccess(actorId, boardId);

        int position = 0;
        for (String fieldId : request.orderedIds()) {
            CustomFieldDefinition definition = findField(fieldId);
            if (!Objects.equals(definition.getBoardId(), boardId)) {
                throw new IllegalArgumentException("Field does not belong to the board.");
            }
            definition.setPosition(position++);
            definitionRepository.save(definition);
        }
        return getFields(boardId, actorId);
    }

    @Override
    public List<TaskCustomFieldValueResponse> getTaskFieldValues(String taskId, String actorId) {
        Task task = accessGuard.findAccessibleTask(taskId, actorId);
        Map<String, String> valuesByField = valueRepository.findByTaskId(taskId).stream()
                .collect(Collectors.toMap(TaskCustomFieldValue::getFieldId, v -> v.getValue() == null ? "" : v.getValue()));

        return definitionRepository.findByBoardIdOrderByPositionAscNameAsc(task.getBoardId()).stream()
                .map(field -> new TaskCustomFieldValueResponse(
                        field.getId(),
                        field.getName(),
                        field.getFieldType(),
                        field.getOptions(),
                        field.isShowOnCard(),
                        valuesByField.get(field.getId())))
                .toList();
    }

    @Override
    @Transactional
    public TaskCustomFieldValueResponse setTaskFieldValue(
            String taskId, String fieldId, SetCustomFieldValueRequest request, String actorId) {
        Task task = accessGuard.findAccessibleTask(taskId, actorId);
        CustomFieldDefinition field = findField(fieldId);
        if (!Objects.equals(field.getBoardId(), task.getBoardId())) {
            throw new IllegalArgumentException("Field does not belong to the task board.");
        }

        String value = request.value() == null ? null : request.value().trim();
        if (!StringUtils.hasText(value)) {
            valueRepository.deleteByTaskIdAndFieldId(taskId, fieldId);
            return new TaskCustomFieldValueResponse(field.getId(), field.getName(), field.getFieldType(),
                    field.getOptions(), field.isShowOnCard(), null);
        }

        validateValue(field, value);
        TaskCustomFieldValue entity = new TaskCustomFieldValue();
        entity.setTaskId(taskId);
        entity.setFieldId(fieldId);
        entity.setValue(value);
        TaskCustomFieldValue saved = valueRepository.save(entity);
        return new TaskCustomFieldValueResponse(field.getId(), field.getName(), field.getFieldType(),
                field.getOptions(), field.isShowOnCard(), saved.getValue());
    }

    // ── Helpers ──

    private CustomFieldDefinition findField(String fieldId) {
        return definitionRepository.findById(fieldId)
                .orElseThrow(() -> new ResourceNotFoundException("Custom field not found: " + fieldId));
    }

    private List<String> normalizeOptions(String fieldType, List<String> options) {
        if (!DROPDOWN.equals(fieldType) || options == null) {
            return List.of();
        }
        return options.stream()
                .filter(StringUtils::hasText)
                .map(String::trim)
                .distinct()
                .toList();
    }

    private void validateValue(CustomFieldDefinition field, String value) {
        switch (field.getFieldType()) {
            case "NUMBER" -> {
                try {
                    Double.parseDouble(value);
                } catch (NumberFormatException ex) {
                    throw new IllegalArgumentException("Value must be a number.");
                }
            }
            case DROPDOWN -> {
                List<String> options = field.getOptions();
                if (options != null && !options.isEmpty() && options.stream().noneMatch(value::equals)) {
                    throw new IllegalArgumentException("Value must be one of the field options.");
                }
            }
            default -> {
                // TEXT and DATE are stored as-is.
            }
        }
    }

    private CustomFieldResponse toResponse(CustomFieldDefinition definition) {
        return new CustomFieldResponse(
                definition.getId(),
                definition.getBoardId(),
                definition.getName(),
                definition.getFieldType(),
                definition.getOptions(),
                definition.isShowOnCard(),
                definition.getPosition(),
                definition.getCreatedAt());
    }
}
