import { apiRequest } from './client';
import type {
  NotificationPageResponse,
  NotificationPreferenceResponse,
  NotificationResponse,
  UpdateNotificationPreferencesPayload,
} from './types';

export function getNotifications(
  params: { isRead?: boolean; boardId?: string; type?: string; page?: number; size?: number } = {},
) {
  const search = new URLSearchParams();
  if (params.isRead != null) search.set('isRead', String(params.isRead));
  if (params.boardId) search.set('boardId', params.boardId);
  if (params.type) search.set('type', params.type);
  if (params.page != null) search.set('page', String(params.page));
  if (params.size != null) search.set('size', String(params.size));
  const query = search.toString();

  return apiRequest<NotificationPageResponse>(`/notifications${query ? `?${query}` : ''}`, {
    method: 'GET',
    auth: true,
  });
}

export function getUnreadCount() {
  return apiRequest<{ unreadCount: number }>('/notifications/unread-count', {
    method: 'GET',
    auth: true,
  });
}

export function markNotificationRead(notificationId: string) {
  return apiRequest<NotificationResponse>(
    `/notifications/${encodeURIComponent(notificationId)}/read`,
    {
      method: 'PATCH',
      auth: true,
    },
  );
}

export function markNotificationUnread(notificationId: string) {
  return apiRequest<NotificationResponse>(
    `/notifications/${encodeURIComponent(notificationId)}/unread`,
    {
      method: 'PATCH',
      auth: true,
    },
  );
}

export function markAllNotificationsRead() {
  return apiRequest<{ updated: number }>('/notifications/read-all', {
    method: 'PATCH',
    auth: true,
  });
}

export function deleteNotification(notificationId: string) {
  return apiRequest<void>(`/notifications/${encodeURIComponent(notificationId)}`, {
    method: 'DELETE',
    auth: true,
  });
}

export function getNotificationPreferences() {
  return apiRequest<NotificationPreferenceResponse[]>('/notifications/preferences', {
    method: 'GET',
    auth: true,
  });
}

export function updateNotificationPreferences(payload: UpdateNotificationPreferencesPayload) {
  return apiRequest<NotificationPreferenceResponse[]>('/notifications/preferences', {
    method: 'PUT',
    auth: true,
    body: payload,
  });
}
