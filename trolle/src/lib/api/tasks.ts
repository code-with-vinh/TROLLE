import { apiRequest } from './client';
import type {
  BoardAnalyticsResponse,
  CreateTaskPayload,
  SpringPageResponse,
  TaskActivityResponse,
  TaskAttachmentResponse,
  TaskChecklistResponse,
  TaskCommentResponse,
  TaskLabelResponse,
  TaskResponse,
  TaskWatcherResponse,
  UpdateTaskPayload,
} from './types';

/**
 * Hai card nam ke hai ben vi tri tha. Tha o dau cot thi previousTaskId = null,
 * tha o cuoi cot thi nextTaskId = null.
 */
export interface DropNeighbours {
  previousTaskId?: string | null;
  nextTaskId?: string | null;
}

function neighbourBody(neighbours?: DropNeighbours) {
  return {
    previousTaskId: neighbours?.previousTaskId ?? undefined,
    nextTaskId: neighbours?.nextTaskId ?? undefined,
  };
}

export function getTasksByBoard(boardId: string) {
  return apiRequest<TaskResponse[]>(`/tasks?${new URLSearchParams({ boardId })}`, {
    method: 'GET',
    auth: true,
  });
}

export function getTask(taskId: string) {
  return apiRequest<TaskResponse>(`/tasks/${encodeURIComponent(taskId)}`, {
    method: 'GET',
    auth: true,
  });
}

export function createTask(payload: CreateTaskPayload) {
  return apiRequest<TaskResponse>('/tasks', {
    method: 'POST',
    auth: true,
    body: payload,
  });
}

export function updateTask(taskId: string, payload: UpdateTaskPayload) {
  return apiRequest<TaskResponse>(`/tasks/${encodeURIComponent(taskId)}`, {
    method: 'PATCH',
    auth: true,
    body: payload,
  });
}

export function deleteTask(taskId: string) {
  return apiRequest<void>(`/tasks/${encodeURIComponent(taskId)}`, {
    method: 'DELETE',
    auth: true,
  });
}

/**
 * Chuyen task sang cot khac. Truyen kem previousTaskId/nextTaskId (id hai card ke ben
 * cho tha) de chen dung vi tri; bo trong thi task xuong cuoi cot.
 */
export function moveTask(
  taskId: string,
  columnId: string,
  neighbours?: DropNeighbours,
) {
  return apiRequest<TaskResponse>(`/tasks/${encodeURIComponent(taskId)}/move`, {
    method: 'PATCH',
    auth: true,
    body: { columnId, ...neighbourBody(neighbours) },
  });
}

export function assignTask(taskId: string, assigneeId: string, assigneeName?: string) {
  return apiRequest<TaskResponse>(`/tasks/${encodeURIComponent(taskId)}/assign`, {
    method: 'PATCH',
    auth: true,
    body: { assigneeId, assigneeName },
  });
}

export function unassignTask(taskId: string) {
  return apiRequest<TaskResponse>(`/tasks/${encodeURIComponent(taskId)}/unassign`, {
    method: 'PATCH',
    auth: true,
  });
}

export function getTaskLabels(boardId: string) {
  return apiRequest<TaskLabelResponse[]>(`/tasks/labels?${new URLSearchParams({ boardId })}`, {
    method: 'GET',
    auth: true,
  });
}

export function getTaskComments(taskId: string) {
  return apiRequest<TaskCommentResponse[]>(`/tasks/${encodeURIComponent(taskId)}/comments`, {
    method: 'GET',
    auth: true,
  });
}

/** A teammate named with "@" in a comment. Drives the mention notification. */
export type CommentMention = { userId: string; userName: string };

export function createTaskComment(
  taskId: string,
  content: string,
  authorName?: string,
  authorAvatar?: string,
  mentions?: CommentMention[],
) {
  return apiRequest<TaskCommentResponse>(`/tasks/${encodeURIComponent(taskId)}/comments`, {
    method: 'POST',
    auth: true,
    body: { content, authorName, authorAvatar, mentions },
  });
}

export function getTaskChecklist(taskId: string) {
  return apiRequest<TaskChecklistResponse[]>(`/tasks/${encodeURIComponent(taskId)}/checklists`, {
    method: 'GET',
    auth: true,
  });
}

export function createTaskChecklistItem(taskId: string, title: string) {
  return apiRequest<TaskChecklistResponse>(`/tasks/${encodeURIComponent(taskId)}/checklists`, {
    method: 'POST',
    auth: true,
    body: { title },
  });
}

export function updateTaskChecklistItem(taskId: string, itemId: string, payload: Partial<{ title: string; done: boolean }>) {
  return apiRequest<TaskChecklistResponse>(`/tasks/${encodeURIComponent(taskId)}/checklists/${encodeURIComponent(itemId)}`, {
    method: 'PUT',
    auth: true,
    body: payload,
  });
}

// ── Tasks: extra operations ──

export function restoreTask(taskId: string) {
  return apiRequest<TaskResponse>(`/tasks/${encodeURIComponent(taskId)}/restore`, {
    method: 'PUT',
    auth: true,
  });
}

/**
 * Sap xep lai task trong cung mot cot. Server tu tinh rank tu hai card ke ben,
 * frontend khong tu sinh position de tranh trung gia tri.
 */
export function reorderTask(taskId: string, neighbours: DropNeighbours) {
  return apiRequest<TaskResponse>(`/tasks/${encodeURIComponent(taskId)}/position`, {
    method: 'PATCH',
    auth: true,
    body: neighbourBody(neighbours),
  });
}

export function getTasksByColumn(columnId: string) {
  return apiRequest<TaskResponse[]>(`/tasks?${new URLSearchParams({ columnId })}`, {
    method: 'GET',
    auth: true,
  });
}

export function searchTasks(params: {
  boardId: string;
  keyword?: string;
  assigneeId?: string;
  priority?: string;
  labelId?: string;
  dueFrom?: string;
  dueTo?: string;
  isBlocked?: boolean;
  page?: number;
  size?: number;
}) {
  const search = new URLSearchParams({ boardId: params.boardId });
  if (params.keyword) search.set('keyword', params.keyword);
  if (params.assigneeId) search.set('assigneeId', params.assigneeId);
  if (params.priority) search.set('priority', params.priority);
  if (params.labelId) search.set('labelId', params.labelId);
  if (params.dueFrom) search.set('dueFrom', params.dueFrom);
  if (params.dueTo) search.set('dueTo', params.dueTo);
  if (params.isBlocked != null) search.set('isBlocked', String(params.isBlocked));
  if (params.page != null) search.set('page', String(params.page));
  if (params.size != null) search.set('size', String(params.size));

  return apiRequest<SpringPageResponse<TaskResponse>>(`/tasks/search?${search}`, {
    method: 'GET',
    auth: true,
  });
}

export function getBoardAnalytics(boardId: string) {
  return apiRequest<BoardAnalyticsResponse>(`/tasks/analytics?${new URLSearchParams({ boardId })}`, {
    method: 'GET',
    auth: true,
  });
}

export function getDeletedTasks(params: { boardId: string; page?: number; size?: number }) {
  const search = new URLSearchParams({ boardId: params.boardId });
  if (params.page != null) search.set('page', String(params.page));
  if (params.size != null) search.set('size', String(params.size));

  return apiRequest<SpringPageResponse<TaskResponse>>(`/tasks/trash?${search}`, {
    method: 'GET',
    auth: true,
  });
}

// ── Labels ──

export function createLabel(boardId: string, name: string, color?: string) {
  return apiRequest<TaskLabelResponse>('/tasks/labels', {
    method: 'POST',
    auth: true,
    body: { boardId, name, color },
  });
}

export function updateLabel(labelId: string, payload: Partial<{ name: string; color: string }>) {
  return apiRequest<TaskLabelResponse>(`/tasks/labels/${encodeURIComponent(labelId)}`, {
    method: 'PUT',
    auth: true,
    body: payload,
  });
}

export function deleteLabel(labelId: string) {
  return apiRequest<void>(`/tasks/labels/${encodeURIComponent(labelId)}`, {
    method: 'DELETE',
    auth: true,
  });
}

export function addLabelToTask(taskId: string, labelId: string) {
  return apiRequest<TaskResponse>(
    `/tasks/${encodeURIComponent(taskId)}/labels/${encodeURIComponent(labelId)}`,
    {
      method: 'POST',
      auth: true,
    },
  );
}

export function removeLabelFromTask(taskId: string, labelId: string) {
  return apiRequest<TaskResponse>(
    `/tasks/${encodeURIComponent(taskId)}/labels/${encodeURIComponent(labelId)}`,
    {
      method: 'DELETE',
      auth: true,
    },
  );
}

// ── Comments ──

export function updateTaskComment(taskId: string, commentId: string, content: string) {
  return apiRequest<TaskCommentResponse>(
    `/tasks/${encodeURIComponent(taskId)}/comments/${encodeURIComponent(commentId)}`,
    {
      method: 'PUT',
      auth: true,
      body: { content },
    },
  );
}

export function deleteTaskComment(taskId: string, commentId: string) {
  return apiRequest<void>(
    `/tasks/${encodeURIComponent(taskId)}/comments/${encodeURIComponent(commentId)}`,
    {
      method: 'DELETE',
      auth: true,
    },
  );
}

// ── Checklist ──

export function deleteTaskChecklistItem(taskId: string, itemId: string) {
  return apiRequest<void>(
    `/tasks/${encodeURIComponent(taskId)}/checklists/${encodeURIComponent(itemId)}`,
    {
      method: 'DELETE',
      auth: true,
    },
  );
}

export function reorderTaskChecklistItem(taskId: string, itemId: string, position: number) {
  return apiRequest<TaskChecklistResponse>(
    `/tasks/${encodeURIComponent(taskId)}/checklists/${encodeURIComponent(itemId)}/position`,
    {
      method: 'PATCH',
      auth: true,
      body: { position },
    },
  );
}

// ── Attachments ──

export function getTaskAttachments(taskId: string) {
  return apiRequest<TaskAttachmentResponse[]>(`/tasks/${encodeURIComponent(taskId)}/attachments`, {
    method: 'GET',
    auth: true,
  });
}

export function createTaskAttachment(
  taskId: string,
  payload: { fileName: string; fileUrl: string; fileSize?: number },
) {
  return apiRequest<TaskAttachmentResponse>(`/tasks/${encodeURIComponent(taskId)}/attachments`, {
    method: 'POST',
    auth: true,
    body: payload,
  });
}

export function uploadTaskAttachment(taskId: string, file: File) {
  const formData = new FormData();
  formData.set('file', file);
  return apiRequest<TaskAttachmentResponse>(`/tasks/${encodeURIComponent(taskId)}/attachments/upload`, {
    method: 'POST',
    auth: true,
    body: formData,
  });
}

export function deleteTaskAttachment(taskId: string, attachmentId: string) {
  return apiRequest<void>(
    `/tasks/${encodeURIComponent(taskId)}/attachments/${encodeURIComponent(attachmentId)}`,
    {
      method: 'DELETE',
      auth: true,
    },
  );
}

// ── Watchers ──

export function watchTask(taskId: string) {
  return apiRequest<TaskWatcherResponse>(`/tasks/${encodeURIComponent(taskId)}/watch`, {
    method: 'POST',
    auth: true,
  });
}

export function unwatchTask(taskId: string) {
  return apiRequest<void>(`/tasks/${encodeURIComponent(taskId)}/watch`, {
    method: 'DELETE',
    auth: true,
  });
}

export function getTaskWatchers(taskId: string) {
  return apiRequest<TaskWatcherResponse[]>(`/tasks/${encodeURIComponent(taskId)}/watchers`, {
    method: 'GET',
    auth: true,
  });
}

// ── Activities ──

export function getTaskActivities(taskId: string, page = 0, size = 20) {
  const search = new URLSearchParams({ page: String(page), size: String(size) });
  return apiRequest<SpringPageResponse<TaskActivityResponse>>(
    `/tasks/${encodeURIComponent(taskId)}/activities?${search}`,
    {
      method: 'GET',
      auth: true,
    },
  );
}

export function getBoardActivities(boardId: string, page = 0, size = 20) {
  const search = new URLSearchParams({ boardId, page: String(page), size: String(size) });
  return apiRequest<SpringPageResponse<TaskActivityResponse>>(`/tasks/activities?${search}`, {
    method: 'GET',
    auth: true,
  });
}
