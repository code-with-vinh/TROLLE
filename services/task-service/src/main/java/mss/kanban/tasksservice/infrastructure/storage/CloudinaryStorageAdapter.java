package mss.kanban.tasksservice.infrastructure.storage;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mss.kanban.tasksservice.application.port.out.FileStoragePort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

/**
 * Cloudinary-backed implementation of {@link FileStoragePort} for task attachments.
 * Unlike avatar upload, any file type is accepted ({@code resource_type=auto}).
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CloudinaryStorageAdapter implements FileStoragePort {

    private final Cloudinary cloudinary;

    @Value("${cloudinary.cloud-name:}")
    private String cloudName;

    @Override
    public String uploadFile(MultipartFile file, String folder) {
        if (cloudName == null || cloudName.isBlank()) {
            throw new IllegalArgumentException(
                    "Cloudinary is not configured. Set CLOUDINARY_CLOUD_NAME, CLOUDINARY_API_KEY and CLOUDINARY_API_SECRET.");
        }
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File must not be empty.");
        }
        try {
            Map<?, ?> result = cloudinary.uploader().upload(file.getBytes(),
                    ObjectUtils.asMap(
                            "folder", folder,
                            "resource_type", "auto"
                    ));
            return (String) result.get("secure_url");
        } catch (IOException e) {
            log.error("Failed to upload attachment to Cloudinary", e);
            throw new RuntimeException("Failed to upload attachment: " + e.getMessage());
        }
    }
}
