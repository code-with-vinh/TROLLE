package mss.kanban.tasksservice.domain.repository;

import mss.kanban.tasksservice.domain.entity.AutomationRule;

import java.util.List;
import java.util.Optional;

public interface AutomationRuleRepository {

    AutomationRule save(AutomationRule rule);

    List<AutomationRule> findByBoardIdOrderByCreatedAtAsc(String boardId);

    List<AutomationRule> findByBoardIdAndTriggerTypeAndActiveIsTrue(String boardId, String triggerType);

    Optional<AutomationRule> findById(String id);

    void delete(AutomationRule rule);
}
