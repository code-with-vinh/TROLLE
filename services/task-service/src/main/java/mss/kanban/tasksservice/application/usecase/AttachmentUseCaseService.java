package mss.kanban.tasksservice.application.usecase;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import mss.kanban.common.exception.ResourceNotFoundException;
import mss.kanban.tasksservice.application.port.in.AttachmentUseCase;
import mss.kanban.tasksservice.application.port.out.FileStoragePort;
import mss.kanban.tasksservice.application.support.TaskAccessGuard;
import mss.kanban.tasksservice.application.support.TaskTextUtils;
import mss.kanban.tasksservice.domain.entity.Attachment;
import mss.kanban.tasksservice.domain.repository.AttachmentRepository;
import mss.kanban.tasksservice.dto.request.CreateAttachmentRequest;
import mss.kanban.tasksservice.dto.response.AttachmentResponse;
import mss.kanban.tasksservice.mapper.TaskMapper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AttachmentUseCaseService implements AttachmentUseCase {

    private static final String ATTACHMENT_FOLDER = "kanban/attachments";

    private final AttachmentRepository attachmentRepository;
    private final TaskAccessGuard accessGuard;
    private final TaskMapper mapper;
    private final FileStoragePort fileStorage;

    @Override
    @Transactional
    public AttachmentResponse createAttachment(String taskId, CreateAttachmentRequest request, String actorId) {
        accessGuard.findAccessibleTask(taskId, actorId);
        Attachment attachment = new Attachment();
        attachment.setTaskId(taskId);
        attachment.setFileName(TaskTextUtils.requireText(request.fileName(), "File name is required."));
        attachment.setFileUrl(TaskTextUtils.requireText(request.fileUrl(), "File URL is required."));
        attachment.setFileSize(request.fileSize());
        attachment.setUploadedBy(actorId);
        return mapper.toAttachmentResponse(attachmentRepository.save(attachment));
    }

    @Override
    @Transactional
    public AttachmentResponse uploadAttachment(String taskId, MultipartFile file, String actorId) {
        accessGuard.findAccessibleTask(taskId, actorId);
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File must not be empty.");
        }
        String url = fileStorage.uploadFile(file, ATTACHMENT_FOLDER);

        Attachment attachment = new Attachment();
        attachment.setTaskId(taskId);
        attachment.setFileName(resolveFileName(file.getOriginalFilename()));
        attachment.setFileUrl(url);
        attachment.setFileSize(file.getSize());
        attachment.setUploadedBy(actorId);
        return mapper.toAttachmentResponse(attachmentRepository.save(attachment));
    }

    private String resolveFileName(String original) {
        return (original == null || original.isBlank()) ? "attachment" : original;
    }

    @Override
    public List<AttachmentResponse> getAttachments(String taskId, String actorId) {
        accessGuard.findAccessibleTask(taskId, actorId);
        return attachmentRepository.findByTaskIdOrderByCreatedAtDesc(taskId).stream()
                .map(mapper::toAttachmentResponse)
                .toList();
    }

    @Override
    @Transactional
    public void deleteAttachment(String taskId, String attachmentId, String actorId) {
        accessGuard.findAccessibleTask(taskId, actorId);
        attachmentRepository.delete(attachmentRepository.findByIdAndTaskId(attachmentId, taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Attachment not found: " + attachmentId)));
    }
}
