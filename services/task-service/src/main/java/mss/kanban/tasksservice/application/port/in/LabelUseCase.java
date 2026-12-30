package mss.kanban.tasksservice.application.port.in;

import mss.kanban.tasksservice.dto.request.CreateLabelRequest;
import mss.kanban.tasksservice.dto.request.UpdateLabelRequest;
import mss.kanban.tasksservice.dto.response.LabelResponse;
import mss.kanban.tasksservice.dto.response.TaskResponse;

import java.util.List;

public interface LabelUseCase {
    LabelResponse createLabel(CreateLabelRequest request, String actorId);
    List<LabelResponse> getLabels(String boardId, String actorId);
    LabelResponse updateLabel(String labelId, UpdateLabelRequest request, String actorId);
    void deleteLabel(String labelId, String actorId);
    TaskResponse addLabelToTask(String taskId, String labelId, String actorId, String actorName);
    TaskResponse removeLabelFromTask(String taskId, String labelId, String actorId, String actorName);
}
