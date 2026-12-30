package mss.kanban.tasksservice.application.port.in;

import mss.kanban.tasksservice.dto.request.CreateCustomFieldRequest;
import mss.kanban.tasksservice.dto.request.ReorderCustomFieldsRequest;
import mss.kanban.tasksservice.dto.request.SetCustomFieldValueRequest;
import mss.kanban.tasksservice.dto.request.UpdateCustomFieldRequest;
import mss.kanban.tasksservice.dto.response.CustomFieldResponse;
import mss.kanban.tasksservice.dto.response.TaskCustomFieldValueResponse;

import java.util.List;

public interface CustomFieldUseCase {

    CustomFieldResponse createField(CreateCustomFieldRequest request, String actorId);

    List<CustomFieldResponse> getFields(String boardId, String actorId);

    CustomFieldResponse updateField(String fieldId, UpdateCustomFieldRequest request, String actorId);

    void deleteField(String fieldId, String actorId);

    List<CustomFieldResponse> reorderFields(ReorderCustomFieldsRequest request, String actorId);

    List<TaskCustomFieldValueResponse> getTaskFieldValues(String taskId, String actorId);

    TaskCustomFieldValueResponse setTaskFieldValue(String taskId, String fieldId, SetCustomFieldValueRequest request, String actorId);
}
