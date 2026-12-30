import { apiRequest } from './client';
import type {
  BoardInvitationResponse,
  BoardMemberResponse,
  BoardResponse,
  ColumnResponse,
  CreateBoardPayload,
  CreateColumnPayload,
  MoveColumnPayload,
  UpdateBoardPayload,
  UpdateColumnPayload,
} from './types';

// ── Boards ──

export function getMyBoards() {
  return apiRequest<BoardResponse[]>('/boards', {
    method: 'GET',
    auth: true,
  });
}

export function getBoard(boardId: string) {
  return apiRequest<BoardResponse>(`/boards/${encodeURIComponent(boardId)}`, {
    method: 'GET',
    auth: true,
  });
}

export function createBoard(payload: CreateBoardPayload) {
  return apiRequest<BoardResponse>('/boards', {
    method: 'POST',
    auth: true,
    body: payload,
  });
}

export function setBoardFavorite(boardId: string, favorite: boolean) {
  return apiRequest<BoardResponse>(`/boards/${encodeURIComponent(boardId)}/favorite`, {
    method: 'PUT',
    auth: true,
    body: { favorite },
  });
}

export function updateBoard(boardId: string, payload: UpdateBoardPayload) {
  return apiRequest<BoardResponse>(`/boards/${encodeURIComponent(boardId)}`, {
    method: 'PUT',
    auth: true,
    body: payload,
  });
}

export function archiveBoard(boardId: string) {
  return apiRequest<{ message: string }>(`/boards/${encodeURIComponent(boardId)}/archive`, {
    method: 'PUT',
    auth: true,
  });
}

export function unarchiveBoard(boardId: string) {
  return apiRequest<{ message: string }>(`/boards/${encodeURIComponent(boardId)}/unarchive`, {
    method: 'PUT',
    auth: true,
  });
}

export function deleteBoard(boardId: string) {
  return apiRequest<void>(`/boards/${encodeURIComponent(boardId)}`, {
    method: 'DELETE',
    auth: true,
  });
}

export function joinBoardByCode(boardCode: string) {
  return apiRequest<BoardResponse>('/boards/join', {
    method: 'POST',
    auth: true,
    body: { boardCode },
  });
}

export function regenerateBoardCode(boardId: string) {
  return apiRequest<BoardResponse>(`/boards/${encodeURIComponent(boardId)}/regenerate-code`, {
    method: 'POST',
    auth: true,
  });
}

export function transferBoardOwnership(boardId: string, newOwnerId: string) {
  return apiRequest<{ message: string }>(`/boards/${encodeURIComponent(boardId)}/owner`, {
    method: 'PUT',
    auth: true,
    body: { newOwnerId },
  });
}

// ── Columns ──

export function getColumns(boardId: string) {
  return apiRequest<ColumnResponse[]>(`/boards/${encodeURIComponent(boardId)}/columns`, {
    method: 'GET',
    auth: true,
  });
}

export function createColumn(boardId: string, payload: CreateColumnPayload) {
  return apiRequest<ColumnResponse>(`/boards/${encodeURIComponent(boardId)}/columns`, {
    method: 'POST',
    auth: true,
    body: payload,
  });
}

export function updateColumn(boardId: string, columnId: string, payload: UpdateColumnPayload) {
  return apiRequest<ColumnResponse>(
    `/boards/${encodeURIComponent(boardId)}/columns/${encodeURIComponent(columnId)}`,
    {
      method: 'PUT',
      auth: true,
      body: payload,
    },
  );
}

export function moveColumn(boardId: string, columnId: string, payload: MoveColumnPayload) {
  return apiRequest<ColumnResponse>(
    `/boards/${encodeURIComponent(boardId)}/columns/${encodeURIComponent(columnId)}/position`,
    {
      method: 'PUT',
      auth: true,
      body: payload,
    },
  );
}

export function deleteColumn(boardId: string, columnId: string) {
  return apiRequest<void>(
    `/boards/${encodeURIComponent(boardId)}/columns/${encodeURIComponent(columnId)}`,
    {
      method: 'DELETE',
      auth: true,
    },
  );
}

// ── Members ──

export function getBoardMembers(boardId: string) {
  return apiRequest<BoardMemberResponse[]>(`/boards/${encodeURIComponent(boardId)}/members`, {
    method: 'GET',
    auth: true,
  });
}

export function changeMemberRole(boardId: string, userId: string, role: string) {
  return apiRequest<BoardMemberResponse>(
    `/boards/${encodeURIComponent(boardId)}/members/${encodeURIComponent(userId)}/role`,
    {
      method: 'PUT',
      auth: true,
      body: { role },
    },
  );
}

export function removeBoardMember(boardId: string, userId: string) {
  return apiRequest<void>(
    `/boards/${encodeURIComponent(boardId)}/members/${encodeURIComponent(userId)}`,
    {
      method: 'DELETE',
      auth: true,
    },
  );
}

export function leaveBoard(boardId: string) {
  return apiRequest<void>(`/boards/${encodeURIComponent(boardId)}/members/me`, {
    method: 'DELETE',
    auth: true,
  });
}

// ── Invitations ──

export function getPendingInvitations(boardId: string) {
  return apiRequest<BoardInvitationResponse[]>(`/boards/${encodeURIComponent(boardId)}/invitations`, {
    method: 'GET',
    auth: true,
  });
}

export function inviteMember(boardId: string, email: string, role?: string) {
  return apiRequest<BoardInvitationResponse>(`/boards/${encodeURIComponent(boardId)}/invitations`, {
    method: 'POST',
    auth: true,
    body: { email, role },
  });
}

export function cancelInvitation(boardId: string, invitationId: string) {
  return apiRequest<void>(
    `/boards/${encodeURIComponent(boardId)}/invitations/${encodeURIComponent(invitationId)}`,
    {
      method: 'DELETE',
      auth: true,
    },
  );
}

/** Accept requires an authenticated user (gateway injects X-User-Id). */
export function acceptInvitation(token: string) {
  return apiRequest<BoardInvitationResponse>(
    `/boards/invitations/accept?${new URLSearchParams({ token })}`,
    {
      method: 'POST',
      auth: true,
    },
  );
}

/** Decline only needs the token (public route). */
export function declineInvitation(token: string) {
  return apiRequest<{ message: string }>(
    `/boards/invitations/decline?${new URLSearchParams({ token })}`,
    {
      method: 'POST',
    },
  );
}

export function getInvitationStatus(token: string) {
  return apiRequest<BoardInvitationResponse>(
    `/boards/invitations/status?${new URLSearchParams({ token })}`,
    {
      method: 'GET',
    },
  );
}

