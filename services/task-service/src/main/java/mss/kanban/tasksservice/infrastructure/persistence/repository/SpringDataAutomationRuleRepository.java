package mss.kanban.tasksservice.infrastructure.persistence.repository;

import mss.kanban.tasksservice.infrastructure.persistence.entity.AutomationRuleJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SpringDataAutomationRuleRepository extends JpaRepository<AutomationRuleJpaEntity, String> {

    List<AutomationRuleJpaEntity> findByBoardIdOrderByCreatedAtAsc(String boardId);

    List<AutomationRuleJpaEntity> findByBoardIdAndTriggerTypeAndActiveIsTrue(String boardId, String triggerType);
}
