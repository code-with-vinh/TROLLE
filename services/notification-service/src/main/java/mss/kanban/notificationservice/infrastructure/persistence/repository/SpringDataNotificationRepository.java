package mss.kanban.notificationservice.infrastructure.persistence.repository;

import mss.kanban.notificationservice.infrastructure.persistence.entity.NotificationJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SpringDataNotificationRepository extends JpaRepository<NotificationJpaEntity, String> {
    long countByRecipientIdAndReadFalse(String recipientId);
    Optional<NotificationJpaEntity> findByIdAndRecipientId(String id, String recipientId);
    List<NotificationJpaEntity> findByRecipientIdAndReadFalse(String recipientId);
    boolean existsByDedupKey(String dedupKey);

    /**
     * N-01: danh sách thông báo của recipient với các filter tùy chọn.
     * Mỗi param null nghĩa là "bỏ qua filter đó" (isRead/boardId/type).
     */
    @Query("""
            SELECT n FROM NotificationJpaEntity n
            WHERE n.recipientId = :recipientId
              AND (:isRead IS NULL OR n.read = :isRead)
              AND (:boardId IS NULL OR n.refBoardId = :boardId)
              AND (:type IS NULL OR n.type = :type)
            """)
    Page<NotificationJpaEntity> findByRecipientFiltered(
            @Param("recipientId") String recipientId,
            @Param("isRead") Boolean isRead,
            @Param("boardId") String boardId,
            @Param("type") String type,
            Pageable pageable);
}
