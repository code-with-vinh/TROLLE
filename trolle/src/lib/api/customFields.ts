import { apiRequest } from './client';
import type {
  CreateCustomFieldPayload,
  CustomFieldResponse,
  TaskCustomFieldValueResponse,
  UpdateCustomFieldPayload,
} from './types';

// ── Field definitions (per board) ──

export function getCustomFields(boardId: string) {
  return apiRequest<CustomFieldResponse[]>(
    `/tasks/custom-fields?${new URLSearchParams({ boardId })}`,
    { method: 'GET', auth: true },
  );
}

export function createCustomField(payload: CreateCustomFieldPayload) {
  return apiRequest<CustomFieldResponse>('/tasks/custom-fields', {
    method: 'POST',
    auth: true,
    body: payload,
  });
}

export function updateCustomField(fieldId: string, payload: UpdateCustomFieldPayload) {
  return apiRequest<CustomFieldResponse>(`/tasks/custom-fields/${encodeURIComponent(fieldId)}`, {
    method: 'PUT',
    auth: true,
    body: payload,
  });
}

export function deleteCustomField(fieldId: string) {
  return apiRequest<null>(`/tasks/custom-fields/${encodeURIComponent(fieldId)}`, {
    method: 'DELETE',
    auth: true,
  });
}

export function reorderCustomFields(boardId: string, orderedIds: string[]) {
  return apiRequest<CustomFieldResponse[]>('/tasks/custom-fields/reorder', {
    method: 'PUT',
    auth: true,
    body: { boardId, orderedIds },
  });
}

// ── Field values (per task) ──

export function getTaskCustomFields(taskId: string) {
  return apiRequest<TaskCustomFieldValueResponse[]>(
    `/tasks/${encodeURIComponent(taskId)}/custom-fields`,
    { method: 'GET', auth: true },
  );
}

export function setTaskCustomField(taskId: string, fieldId: string, value: string | null) {
  return apiRequest<TaskCustomFieldValueResponse>(
    `/tasks/${encodeURIComponent(taskId)}/custom-fields/${encodeURIComponent(fieldId)}`,
    { method: 'PUT', auth: true, body: { value } },
  );
}
