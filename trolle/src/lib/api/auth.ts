import { apiRequest } from './client';
import { clearAuthTokens, getRefreshToken, saveAuthTokens } from './auth-storage';
import type { AuditLogResponse, AuthMessageResponse, AuthTokenResponse, SessionResponse, UserResponse } from './types';

export async function login(payload: { email: string; password: string; twoFactorCode?: string }) {
  const tokens = await apiRequest<AuthTokenResponse>('/auth/login', {
    method: 'POST',
    body: payload,
  });
  saveAuthTokens(tokens);
  return tokens;
}

export async function googleLogin(token: string) {
  const tokens = await apiRequest<AuthTokenResponse>('/auth/google-login', {
    method: 'POST',
    body: { idToken: token },
  });
  saveAuthTokens(tokens);
  return tokens;
}

export function register(payload: { email: string; password: string; displayName: string }) {
  return apiRequest<UserResponse>('/auth/register', {
    method: 'POST',
    body: payload,
  });
}

export function forgotPassword(email: string) {
  return apiRequest<AuthMessageResponse>('/auth/forgot-password', {
    method: 'POST',
    body: { email },
  });
}

export function resetPassword(payload: { token: string; newPassword: string }) {
  return apiRequest<AuthMessageResponse>('/auth/reset-password', {
    method: 'POST',
    body: payload,
  });
}

export function verifyEmail(token: string) {
  return apiRequest<AuthMessageResponse>(`/auth/verify-email?${new URLSearchParams({ token })}`, {
    method: 'GET',
  });
}

export function verifyChangeEmail(token: string) {
  return apiRequest<AuthMessageResponse>(`/auth/verify-change-email?${new URLSearchParams({ token })}`, {
    method: 'GET',
  });
}

export function resendVerification(email: string) {
  return apiRequest<AuthMessageResponse>('/auth/resend-verification', {
    method: 'POST',
    body: { email },
  });
}

export function getAuditLog(size = 50) {
  return apiRequest<AuditLogResponse[]>(`/auth/audit-log?${new URLSearchParams({ size: String(size) })}`, {
    method: 'GET',
    auth: true,
  });
}

export function getSessions() {
  return apiRequest<SessionResponse[]>('/auth/sessions', {
    method: 'GET',
    auth: true,
  });
}

export function revokeSession(sessionId: string) {
  return apiRequest<AuthMessageResponse>(`/auth/sessions/${encodeURIComponent(sessionId)}`, {
    method: 'DELETE',
    auth: true,
  });
}

export async function logout() {
  const refreshToken = getRefreshToken();
  if (refreshToken) {
    await apiRequest<AuthMessageResponse>('/auth/logout', {
      method: 'POST',
      body: { refreshToken },
    }).catch(() => undefined);
  }
  clearAuthTokens();
}
