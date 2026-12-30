import { apiRequest } from './client';
import type {
  AuthMessageResponse,
  TwoFactorRecoveryCodesResponse,
  TwoFactorSetupResponse,
  TwoFactorStatusResponse,
} from './types';

/** Whether 2FA is currently enabled for the signed-in user. */
export function getTwoFactorStatus() {
  return apiRequest<TwoFactorStatusResponse>('/auth/2fa', {
    method: 'GET',
    auth: true,
  });
}

/** Begin enrollment: returns a pending secret + QR code to scan. */
export function setupTwoFactor() {
  return apiRequest<TwoFactorSetupResponse>('/auth/2fa/setup', {
    method: 'POST',
    auth: true,
  });
}

/** Confirm enrollment with a TOTP code; returns one-time recovery codes. */
export function enableTwoFactor(code: string) {
  return apiRequest<TwoFactorRecoveryCodesResponse>('/auth/2fa/enable', {
    method: 'POST',
    auth: true,
    body: { code },
  });
}

/** Disable 2FA after verifying a TOTP or recovery code. */
export function disableTwoFactor(code: string) {
  return apiRequest<AuthMessageResponse>('/auth/2fa/disable', {
    method: 'POST',
    auth: true,
    body: { code },
  });
}

/** Replace recovery codes after verifying a TOTP or recovery code. */
export function regenerateRecoveryCodes(code: string) {
  return apiRequest<TwoFactorRecoveryCodesResponse>('/auth/2fa/recovery-codes', {
    method: 'POST',
    auth: true,
    body: { code },
  });
}
