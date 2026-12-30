import { describe, it, expect, vi, beforeEach } from 'vitest';
import { apiRequest, ApiError } from '../client';
import * as authStorage from '../auth-storage';

vi.mock('../auth-storage', () => ({
  getAccessToken: vi.fn(),
  getRefreshToken: vi.fn(),
  saveAuthTokens: vi.fn(),
  clearAuthTokens: vi.fn(),
}));

describe('apiRequest', () => {
  beforeEach(() => {
    vi.resetAllMocks();
    global.fetch = vi.fn();
  });

  it('should make a simple GET request and return JSON', async () => {
    const mockResponseData = { data: 'hello' };
    const mockResponse = new Response(JSON.stringify(mockResponseData), {
      status: 200,
      headers: { 'Content-Type': 'application/json' },
    });
    
    vi.mocked(fetch).mockResolvedValue(mockResponse);

    const result = await apiRequest<string>('/test');

    expect(result).toBe('hello');
    expect(fetch).toHaveBeenCalledWith(expect.stringContaining('/api/v1/test'), expect.any(Object));
  });

  it('should add Authorization header when auth=true', async () => {
    vi.mocked(authStorage.getAccessToken).mockReturnValue('mock-jwt-token');

    const mockResponse = new Response(JSON.stringify({ data: 'secure' }), { status: 200 });
    vi.mocked(fetch).mockResolvedValue(mockResponse);

    const result = await apiRequest<string>('/secure', { auth: true });

    expect(result).toBe('secure');
    const fetchCallArgs = vi.mocked(fetch).mock.calls[0];
    const headers = fetchCallArgs[1]?.headers as Headers;
    expect(headers.get('Authorization')).toBe('Bearer mock-jwt-token');
  });

  it('should throw ApiError on non-2xx response', async () => {
    const errorBody = { message: 'Internal Server Error' };
    const mockResponse = new Response(JSON.stringify(errorBody), {
      status: 500,
      statusText: 'Internal Server Error',
    });

    vi.mocked(fetch).mockResolvedValue(mockResponse);

    await expect(apiRequest('/error')).rejects.toThrow(ApiError);
  });
});
