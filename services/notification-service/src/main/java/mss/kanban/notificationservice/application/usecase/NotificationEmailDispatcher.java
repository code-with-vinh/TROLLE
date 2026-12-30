package mss.kanban.notificationservice.application.usecase;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mss.kanban.notificationservice.application.port.EmailPort;
import mss.kanban.notificationservice.application.port.RecipientEmailPort;
import mss.kanban.notificationservice.config.AsyncConfig;
import mss.kanban.notificationservice.domain.repository.NotificationPersistencePort;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * Gửi email thông báo <em>ngoài</em> thread của listener AMQP và ngoài transaction DB.
 *
 * <p>Trước đây SMTP (vài giây) chạy bên trong một transaction, giữ connection DB suốt
 * thời gian đó. Ở đây phần ghi DB đã xong trước; nếu gửi thành công thì đánh dấu lại
 * cờ {@code email_sent} bằng một transaction riêng, rất ngắn.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationEmailDispatcher {

    private final EmailPort emailPort;
    private final RecipientEmailPort recipientEmailPort;
    private final NotificationPersistencePort notificationPort;

    /** Cho sự kiện task: phải hỏi user-service để lấy email của người nhận. */
    @Async(AsyncConfig.EMAIL_EXECUTOR)
    public void dispatchToRecipient(String recipientId, String subject, String body, String notificationId) {
        deliver(recipientEmailPort.resolveEmail(recipientId).orElse(null), subject, body, notificationId);
    }

    /** Cho lời mời: đã biết sẵn địa chỉ, và người nhận có thể chưa có tài khoản. */
    @Async(AsyncConfig.EMAIL_EXECUTOR)
    public void dispatchToAddress(String to, String subject, String body, String notificationId) {
        deliver(to, subject, body, notificationId);
    }

    private void deliver(String to, String subject, String body, String notificationId) {
        if (!StringUtils.hasText(to)) {
            log.warn("Skip email: no address resolved (notificationId={})", notificationId);
            return;
        }
        if (!emailPort.send(to, subject, body) || !StringUtils.hasText(notificationId)) {
            return;
        }
        try {
            // Đọc lại để lấy version mới nhất: người dùng có thể vừa bấm "đã đọc".
            notificationPort.findNotificationById(notificationId).ifPresent(notification -> {
                notification.markEmailSent();
                notificationPort.saveNotification(notification);
            });
        } catch (OptimisticLockingFailureException e) {
            log.warn("email_sent not recorded for {}: updated concurrently", notificationId);
        }
    }
}
