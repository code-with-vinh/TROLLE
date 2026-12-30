package mss.kanban.notificationservice.application.port;

import java.util.Optional;

/**
 * Outbound port phân giải địa chỉ email của recipient theo userId.
 *
 * <p>Event task.* không mang email, nên notification cần lấy email từ nơi khác.
 * Theo README (§Ma trận phụ thuộc) cho phép gọi internal API user-service để
 * <i>enrich user profile</i> — đó là cách hiện thực thật của port này.
 * Hiện tại dùng adapter stub (trả empty) cho tới khi client user-service được wire.
 */
public interface RecipientEmailPort {

    Optional<String> resolveEmail(String userId);
}
