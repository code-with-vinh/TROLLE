import { useQuery } from '@tanstack/react-query';
import { getTasksByBoard } from '@/lib/api/tasks';
import { getColumns, getBoard, getBoardMembers, getMyBoards } from '@/lib/api/boards';

export const boardKeys = {
  all: ['boards'] as const,
  mine: ['boards', 'mine'] as const,
  tasks: (boardId: string) => ['boards', boardId, 'tasks'] as const,
  columns: (boardId: string) => ['boards', boardId, 'columns'] as const,
  detail: (boardId: string) => ['boards', boardId, 'detail'] as const,
  members: (boardId: string) => ['boards', boardId, 'members'] as const,
};

/**
 * The signed-in user's boards, shared by every screen that lists them (dashboard,
 * sidebar, pickers). Creating, archiving or deleting a board invalidates
 * {@link boardKeys.mine} so all of them refresh together — no manual reload.
 */
export function useMyBoards() {
  return useQuery({
    queryKey: boardKeys.mine,
    queryFn: getMyBoards,
  });
}

export function useBoardTasks(boardId: string) {
  return useQuery({
    queryKey: boardKeys.tasks(boardId),
    queryFn: () => getTasksByBoard(boardId),
    enabled: !!boardId,
  });
}

export function useBoardColumns(boardId: string) {
  return useQuery({
    queryKey: boardKeys.columns(boardId),
    queryFn: () => getColumns(boardId),
    enabled: !!boardId,
  });
}

export function useBoardDetails(boardId: string) {
  return useQuery({
    queryKey: boardKeys.detail(boardId),
    queryFn: () => getBoard(boardId),
    enabled: !!boardId,
  });
}

export function useBoardMembers(boardId: string) {
  return useQuery({
    queryKey: boardKeys.members(boardId),
    queryFn: () => getBoardMembers(boardId),
    enabled: !!boardId,
  });
}
