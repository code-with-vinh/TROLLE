package mss.kanban.usersservice.application.port.out;

import org.springframework.web.multipart.MultipartFile;

/**
 * Outbound port for storing uploaded files (e.g. avatars).
 */
public interface FileStoragePort {

    String uploadFile(MultipartFile file, String folder);
}
