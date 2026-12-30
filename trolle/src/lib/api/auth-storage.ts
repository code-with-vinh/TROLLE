import type { AuthTokenResponse } from './types';

const ACCESS_TOKEN_KEY = 'trolle.auth.accessToken';
const REFRESH_TOKEN_KEY = 'trolle.auth.refreshToken';
const TOKEN_TYPE_KEY = 'trolle.auth.tokenType';
const ACCESS_TOKEN_EXPIRY_KEY = 'trolle.auth.accessTokenExpiresAt';
const REFRESH_TOKEN_EXPIRY_KEY = 'trolle.auth.refreshTokenExpiresAt';

const canUseStorage = () => typeof window !== 'undefined';

export function getAccessToken() {
  if (!canUseStorage()) return null;
  return window.localStorage.getItem(ACCESS_TOKEN_KEY);
}

export function getRefreshToken() {
  if (!canUseStorage()) return null;
  return window.localStorage.getItem(REFRESH_TOKEN_KEY);
}

export function saveAuthTokens(tokens: AuthTokenResponse) {
  if (!canUseStorage()) return;

  window.localStorage.setItem(ACCESS_TOKEN_KEY, tokens.accessToken);
  window.localStorage.setItem(REFRESH_TOKEN_KEY, tokens.refresh_token);
  window.localStorage.setItem(TOKEN_TYPE_KEY, tokens.tokenType);
  window.localStorage.setItem(ACCESS_TOKEN_EXPIRY_KEY, tokens.accessTokenExpiresAt);
  window.localStorage.setItem(REFRESH_TOKEN_EXPIRY_KEY, tokens.refreshTokenExpiresAt);
}

export function clearAuthTokens() {
  if (!canUseStorage()) return;

  window.localStorage.removeItem(ACCESS_TOKEN_KEY);
  window.localStorage.removeItem(REFRESH_TOKEN_KEY);
  window.localStorage.removeItem(TOKEN_TYPE_KEY);
  window.localStorage.removeItem(ACCESS_TOKEN_EXPIRY_KEY);
  window.localStorage.removeItem(REFRESH_TOKEN_EXPIRY_KEY);
}
