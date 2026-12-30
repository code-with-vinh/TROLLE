import { apiRequest } from './client';
import type {
  AuthMessageResponse,
  PublicUserResponse,
  UpdateUserProfilePayload,
  UserResponse,
  UserSearchResponse,
} from './types';

export function getCurrentUser() {
  return apiRequest<UserResponse>('/users/me', {
    method: 'GET',
    auth: true,
  });
}

export function getPublicUser(userId: string) {
  return apiRequest<PublicUserResponse>(`/users/${encodeURIComponent(userId)}`, {
    method: 'GET',
    auth: true,
  });
}

export function searchUsers(query: string) {
  return apiRequest<UserSearchResponse[]>(`/users/search?${new URLSearchParams({ q: query })}`, {
    method: 'GET',
    auth: true,
  });
}

export function completeOnboarding() {
  return apiRequest<UserResponse>('/users/me/onboarding/complete', {
    method: 'POST',
    auth: true,
  });
}

export function updateUserProfile(payload: UpdateUserProfilePayload) {
  return apiRequest<UserResponse>('/users/me/profile', {
    method: 'PUT',
    auth: true,
    body: payload,
  });
}

export function uploadAvatar(file: File) {
  const formData = new FormData();
  formData.set('file', file);

  return apiRequest<UserResponse>('/users/me/avatar', {
    method: 'POST',
    auth: true,
    body: formData,
  });
}

export function changePassword(payload: { oldPassword: string; newPassword: string }) {
  return apiRequest<void>('/users/me/password', {
    method: 'PUT',
    auth: true,
    body: payload,
  });
}

export function changeEmail(newEmail: string) {
  return apiRequest<AuthMessageResponse>('/users/me/email', {
    method: 'PUT',
    auth: true,
    body: { newEmail },
  });
}

export function deactivateCurrentUser() {
  return apiRequest<AuthMessageResponse>('/users/me', {
    method: 'DELETE',
    auth: true,
  });
}
