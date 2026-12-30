import { apiRequest } from './client';
import type { ColumnResponse, TaskResponse } from './types';

export type PublicBoardResponse = {
  id: string;
  title: string;
  description?: string | null;
  visibility: string;
  backgroundType?: string | null;
  backgroundValue?: string | null;
  ownerId: string;
  columns: ColumnResponse[];
};

// Public (unauthenticated) endpoints — routed without the gateway JWT filter.
export function getPublicBoard(boardId: string) {
  return apiRequest<PublicBoardResponse>(`/public/boards/${encodeURIComponent(boardId)}`, {
    method: 'GET',
  });
}

export function getPublicTasks(boardId: string) {
  return apiRequest<TaskResponse[]>(`/public/tasks?${new URLSearchParams({ boardId })}`, {
    method: 'GET',
  });
}
