package mss.kanban.usersservice.infrastructure;

import mss.kanban.usersservice.application.port.out.FileStoragePort;

/**
 * Cloudinary-specific file storage abstraction.
 * Extends the application {@link FileStoragePort} so use cases depend on the port,
 * not on this infrastructure-specific interface.
 */
public interface CloudinaryService extends FileStoragePort {
}
