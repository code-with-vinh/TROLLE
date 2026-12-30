package mss.kanban.boardsservices.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

@Entity
@Table(
        name = "board_members",
        uniqueConstraints = @UniqueConstraint(name = "uq_board_members", columnNames = {"board_id", "user_id"})
)
@Getter
@Setter
@NoArgsConstructor
public class BoardMemberJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(length = 36)
    private String id;

    @Column(name = "board_id", nullable = false, length = 36)
    private String boardId;

    @Column(name = "user_id", nullable = false, length = 36)
    private String userId;

    @Column(nullable = false, length = 50)
    private String role = "MEMBER";

    @Column(name = "join_method", nullable = false, length = 20)
    private String joinMethod = "INVITED";

    @Column(name = "invited_by", length = 36)
    private String invitedBy;

    @Column(name = "favorite", nullable = false)
    private boolean favorite = false;

    @Column(name = "joined_at", nullable = false, updatable = false)
    private OffsetDateTime joinedAt;

    @PrePersist
    void setJoinedAt() {
        if (joinedAt == null) {
            joinedAt = OffsetDateTime.now();
        }
    }
}
