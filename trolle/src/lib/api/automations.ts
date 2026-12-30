import { apiRequest } from './client';
import type {
  AutomationRuleResponse,
  CreateAutomationRulePayload,
  UpdateAutomationRulePayload,
} from './types';

export function getAutomationRules(boardId: string) {
  return apiRequest<AutomationRuleResponse[]>(
    `/tasks/automations?${new URLSearchParams({ boardId })}`,
    { method: 'GET', auth: true },
  );
}

export function createAutomationRule(payload: CreateAutomationRulePayload) {
  return apiRequest<AutomationRuleResponse>('/tasks/automations', {
    method: 'POST',
    auth: true,
    body: payload,
  });
}

export function updateAutomationRule(ruleId: string, payload: UpdateAutomationRulePayload) {
  return apiRequest<AutomationRuleResponse>(`/tasks/automations/${encodeURIComponent(ruleId)}`, {
    method: 'PUT',
    auth: true,
    body: payload,
  });
}

export function deleteAutomationRule(ruleId: string) {
  return apiRequest<null>(`/tasks/automations/${encodeURIComponent(ruleId)}`, {
    method: 'DELETE',
    auth: true,
  });
}
