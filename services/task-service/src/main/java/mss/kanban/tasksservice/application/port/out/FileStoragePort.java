package mss.kanban.tasksservice.application.port.out;

import org.springframework.web.multipart.MultipartFile;

/**
 * Outbound port for storing uploaded files (e.g. task attachments).
 * Returns the publicly accessible URL of the stored file.
 */
public interface FileStoragePort {

    String uploadFile(MultipartFile file, String folder);
}
