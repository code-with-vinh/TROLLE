package mss.kanban.tasksservice.application.port.in;

import mss.kanban.tasksservice.dto.request.CreateAttachmentRequest;
import mss.kanban.tasksservice.dto.response.AttachmentResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface AttachmentUseCase {
    AttachmentResponse createAttachment(String taskId, CreateAttachmentRequest request, String actorId);
    AttachmentResponse uploadAttachment(String taskId, MultipartFile file, String actorId);
    List<AttachmentResponse> getAttachments(String taskId, String actorId);
    void deleteAttachment(String taskId, String attachmentId, String actorId);
}
