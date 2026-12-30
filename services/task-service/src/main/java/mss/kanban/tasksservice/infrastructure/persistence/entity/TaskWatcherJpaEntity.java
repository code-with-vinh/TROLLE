package mss.kanban.tasksservice.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

@Entity
@Table(name = "task_watchers")
@Getter
@Setter
@NoArgsConstructor
public class TaskWatcherJpaEntity {

    @EmbeddedId
    private TaskWatcherJpaId id;

    @Column(name = "watched_at", nullable = false, updatable = false)
    private OffsetDateTime watchedAt;

    @PrePersist
    void prePersist() {
        if (watchedAt == null) {
            watchedAt = OffsetDateTime.now();
        }
    }
}
