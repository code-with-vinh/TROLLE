import { clearAuthTokens, getAccessToken, getRefreshToken, saveAuthTokens } from './auth-storage';
import type { ApiResponse, AuthTokenResponse } from './types';

type ApiRequestOptions = Omit<RequestInit, 'body'> & {
  auth?: boolean;
  body?: BodyInit | Record<string, unknown> | null;
  retryOnUnauthorized?: boolean;
};

const API_BASE_URL = (process.env.NEXT_PUBLIC_API_BASE_URL ?? '').replace(/\/$/, '');
const API_PREFIX = '/api/v1';

export class ApiError extends Error {
  status: number;
  payload?: unknown;

  constructor(message: string, status: number, payload?: unknown) {
    super(message);
    this.name = 'ApiError';
    this.status = status;
    this.payload = payload;
  }
}

function buildUrl(path: string) {
  const normalizedPath = path.startsWith('/') ? path : `/${path}`;
  const apiPath = normalizedPath.startsWith(API_PREFIX) ? normalizedPath : `${API_PREFIX}${normalizedPath}`;
  return `${API_BASE_URL}${apiPath}`;
}

function isJsonBody(body: ApiRequestOptions['body']) {
  return body != null && !(body instanceof FormData) && !(body instanceof Blob);
}

async function parseResponse<T>(response: Response): Promise<T> {
  const text = await response.text();
  const parsed = text ? JSON.parse(text) as ApiResponse<T> | T : null;

  if (!response.ok) {
    const message =
      parsed && typeof parsed === 'object' && 'message' in parsed && typeof parsed.message === 'string'
        ? parsed.message
        : `Request failed with status ${response.status}`;
    throw new ApiError(message, response.status, parsed);
  }

  if (parsed && typeof parsed === 'object' && 'data' in parsed) {
    return (parsed as ApiResponse<T>).data as T;
  }

  return parsed as T;
}

async function refreshAccessToken() {
  const refreshToken = getRefreshToken();
  if (!refreshToken) return false;

  try {
    const response = await fetch(buildUrl('/auth/refresh'), {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify({ refreshToken }),
    });
    const tokens = await parseResponse<AuthTokenResponse>(response);
    saveAuthTokens(tokens);
    return true;
  } catch {
    clearAuthTokens();
    return false;
  }
}

export async function apiRequest<T>(path: string, options: ApiRequestOptions = {}): Promise<T> {
  const { auth = false, body, headers, retryOnUnauthorized = true, ...init } = options;
  const requestHeaders = new Headers(headers);

  if (isJsonBody(body) && !requestHeaders.has('Content-Type')) {
    requestHeaders.set('Content-Type', 'application/json');
  }

  if (auth) {
    const accessToken = getAccessToken();
    if (accessToken) {
      requestHeaders.set('Authorization', `Bearer ${accessToken}`);
    }
  }

  const response = await fetch(buildUrl(path), {
    ...init,
    cache: 'no-store',
    headers: requestHeaders,
    body: isJsonBody(body) ? JSON.stringify(body) : body as BodyInit | null | undefined,
  });

  if (response.status === 401 && auth) {
    if (retryOnUnauthorized && await refreshAccessToken()) {
      return apiRequest<T>(path, { ...options, retryOnUnauthorized: false });
    }
    clearAuthTokens();
    if (typeof window !== 'undefined') {
      window.location.href = `/login?redirect=${encodeURIComponent(window.location.pathname + window.location.search)}`;
    }
  }

  return parseResponse<T>(response);
}
