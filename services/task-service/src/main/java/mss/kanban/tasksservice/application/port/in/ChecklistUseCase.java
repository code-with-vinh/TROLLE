package mss.kanban.tasksservice.application.port.in;

import mss.kanban.tasksservice.dto.request.CreateChecklistRequest;
import mss.kanban.tasksservice.dto.request.ReorderChecklistRequest;
import mss.kanban.tasksservice.dto.request.UpdateChecklistRequest;
import mss.kanban.tasksservice.dto.response.ChecklistResponse;

import java.util.List;

public interface ChecklistUseCase {
    List<ChecklistResponse> getChecklist(String taskId, String actorId);
    ChecklistResponse createChecklist(String taskId, CreateChecklistRequest request, String actorId, String actorName);
    ChecklistResponse updateChecklist(String taskId, String itemId, UpdateChecklistRequest request, String actorId, String actorName);
    void deleteChecklist(String taskId, String itemId, String actorId, String actorName);
    ChecklistResponse reorderChecklist(String taskId, String itemId, ReorderChecklistRequest request, String actorId, String actorName);
}
