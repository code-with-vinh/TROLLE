package mss.kanban.notificationservice.application.usecase;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mss.kanban.notificationservice.application.event.BoardInvitationNotificationEvent;
import mss.kanban.notificationservice.application.event.TaskAssignedNotificationEvent;
import mss.kanban.notificationservice.application.event.TaskMentionedNotificationEvent;
import mss.kanban.notificationservice.domain.aggregate.Notification;
import mss.kanban.notificationservice.domain.aggregate.NotificationFactory;
import mss.kanban.notificationservice.domain.aggregate.NotificationPolicy;
import mss.kanban.notificationservice.domain.repository.NotificationPersistencePort;
import mss.kanban.notificationservice.domain.repository.NotificationPreferencePort;
import mss.kanban.notificationservice.infrastructure.feign.BatchUsersRequest;
import mss.kanban.notificationservice.infrastructure.feign.UserServiceClient;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Biến sự kiện nghiệp vụ thành thông báo.
 *
 * <p><strong>Không đặt {@code @Transactional} ở tầng này.</strong> Mỗi thao tác ghi đã tự
 * nguyên tử ở tầng repository, trong khi các handler còn gọi Feign và gửi email — bọc
 * transaction quanh chúng sẽ giữ connection DB suốt thời gian chờ mạng. Email được đẩy
 * sang {@link NotificationEmailDispatcher} chạy bất đồng bộ, nên thread của listener AMQP
 * được trả về ngay.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationEventService {

    private static final String INVITATION_TYPE = "BOARD_INVITATION";
    private static final String UNKNOWN_INVITER = "Someone";
    private static final String ACCEPT_URL = "http://localhost:3000/invitations/accept?token=";

    private final NotificationFactory notificationFactory;
    private final NotificationPersistencePort notificationPort;
    private final NotificationPreferencePort preferencePort;
    private final NotificationEmailDispatcher emailDispatcher;
    private final UserServiceClient userServiceClient;

    public void onTaskAssigned(TaskAssignedNotificationEvent event) {
        // Giao lại lần sau là một thông báo mới, nên occurredAt nằm trong khoá chống trùng.
        deliver(notificationFactory.fromTaskAssigned(
                        event.assigneeId(),
                        event.assignedById(),
                        event.assignedByName(),
                        event.taskTitle(),
                        event.taskId(),
                        event.boardId()),
                dedupKey("TASK_ASSIGNED", event.taskId(), event.assigneeId(), String.valueOf(event.occurredAt())));
    }

    public void onTaskMentioned(TaskMentionedNotificationEvent event) {
        // Một bình luận chỉ viết một lần, nên commentId + người nhận đã đủ định danh.
        deliver(notificationFactory.fromTaskMentioned(
                        event.mentionedUserId(),
                        event.mentionedByUserId(),
                        event.mentionedByUserName(),
                        event.taskTitle(),
                        event.commentId(),
                        event.commentContent(),
                        event.boardId()),
                dedupKey("USER_MENTIONED", event.commentId(), event.mentionedUserId()));
    }

    public void onBoardInvitationCreated(BoardInvitationNotificationEvent event) {
        log.info("Processing board invitation: boardId={}, email={}", event.boardId(), event.email());

        String dedupKey = dedupKey(INVITATION_TYPE, event.invitationId(), event.email());
        if (notificationPort.existsByDedupKey(dedupKey)) {
            log.info("Duplicate invitation event ignored: {}", dedupKey);
            return;
        }

        String recipientId = lookupUserIdByEmail(event.email());
        String inviterName = lookupDisplayName(event.invitedBy());

        // Người được mời có thể chưa có tài khoản — khi đó chỉ gửi email, không có in-app.
        Notification saved = recipientId == null
                ? null
                : persistInvitation(event, recipientId, inviterName, dedupKey);

        String body = """
                Hello,

                %s has invited you to collaborate on the Kanban board '%s' as a %s.

                Click the link below to accept the invitation:
                %s

                This invitation will expire in 7 days.

                Best regards,
                Kanban PM Team""".formatted(
                inviterName, event.boardTitle(), event.role(), ACCEPT_URL + event.inviteToken());

        emailDispatcher.dispatchToAddress(
                event.email(),
                "Invitation to join board '" + event.boardTitle() + "'",
                body,
                saved == null ? null : saved.getId());
    }

    // ── internals ──────────────────────────────────────────────────────────────

    private void deliver(Notification notification, String dedupKey) {
        if (skip(notification)) {
            return;
        }
        // RabbitMQ giao at-least-once, nên cùng một sự kiện có thể đến hai lần (retry
        // sau lỗi tạm thời, hoặc redeliver). Unique index trên dedup_key mới là bảo đảm
        // cứng; kiểm tra ở đây chỉ để đường đi thường không phải ném exception.
        if (notificationPort.existsByDedupKey(dedupKey)) {
            log.info("Duplicate event ignored: {}", dedupKey);
            return;
        }
        notification.setDedupKey(dedupKey);

        Set<NotificationPolicy.Channel> channels = NotificationPolicy.channelsFor(
                preferencePort.find(notification.getRecipientId(), notification.getType()).orElse(null));

        Notification saved = null;
        if (channels.contains(NotificationPolicy.Channel.IN_APP)) {
            NotificationPolicy.validate(notification);
            saved = notificationPort.saveNotification(notification);
            log.info("Notification persisted: type={} recipient={}", saved.getType(), saved.getRecipientId());
        } else {
            log.info("In-app disabled (recipient={}, type={}) - skip persist",
                    notification.getRecipientId(), notification.getType());
        }

        if (channels.contains(NotificationPolicy.Channel.EMAIL)) {
            emailDispatcher.dispatchToRecipient(
                    notification.getRecipientId(),
                    notification.getTitle(),
                    buildEmailBody(saved == null ? notification : saved),
                    saved == null ? null : saved.getId());
        }
    }

    private Notification persistInvitation(BoardInvitationNotificationEvent event,
                                           String recipientId,
                                           String inviterName,
                                           String dedupKey) {
        Notification notification = new Notification();
        notification.setRecipientId(recipientId);
        notification.setActorId(event.invitedBy());
        notification.setActorName(inviterName);
        notification.setType(INVITATION_TYPE);
        notification.setTitle(inviterName + " invited you to join the board '" + event.boardTitle() + "'");
        notification.setRefType("BOARD");
        notification.setRefId(event.boardId());
        notification.setRefBoardId(event.boardId());
        notification.setDedupKey(dedupKey);
        if (StringUtils.hasText(event.inviteToken())) {
            notification.setMetadata(Map.of("inviteToken", event.inviteToken()));
        }
        try {
            NotificationPolicy.validate(notification);
            Notification saved = notificationPort.saveNotification(notification);
            log.info("In-app notification saved for invitation: recipientId={}", recipientId);
            return saved;
        } catch (Exception e) {
            // Email vẫn phải gửi dù không ghi được in-app.
            log.error("Failed to save in-app notification for invitation: {}", e.getMessage());
            return null;
        }
    }

    private String lookupUserIdByEmail(String email) {
        try {
            var response = userServiceClient.getUserByEmail(email);
            return response != null && response.getData() != null ? response.getData().id() : null;
        } catch (Exception e) {
            log.warn("Failed to lookup user by email {}: {}", email, e.getMessage());
            return null;
        }
    }

    private String lookupDisplayName(String userId) {
        try {
            var response = userServiceClient.getUsersBatch(new BatchUsersRequest(List.of(userId)));
            if (response != null && response.getData() != null && !response.getData().isEmpty()) {
                return response.getData().get(0).displayName();
            }
        } catch (Exception e) {
            log.warn("Failed to lookup inviter {}: {}", userId, e.getMessage());
        }
        return UNKNOWN_INVITER;
    }

    private static String dedupKey(String... parts) {
        return String.join("|", parts);
    }

    private boolean skip(Notification notification) {
        if (!StringUtils.hasText(notification.getRecipientId())) {
            log.warn("Skip event {}: missing recipientId", notification.getType());
            return true;
        }
        if (notification.getRecipientId().equals(notification.getActorId())) {
            log.debug("Skip event {}: recipient == actor ({})",
                    notification.getType(), notification.getRecipientId());
            return true;
        }
        return false;
    }

    private static String buildEmailBody(Notification notification) {
        return StringUtils.hasText(notification.getMessage())
                ? notification.getTitle() + "\n\n" + notification.getMessage()
                : notification.getTitle();
    }
}
