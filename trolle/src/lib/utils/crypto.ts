/**
 * Simple client-side token obfuscation to hide raw UUIDs in URLs.
 * This hides the raw UUID from casual users and developers viewing the URL.
 * If the input is not obfuscated, it falls back to returning the raw input to ensure backward compatibility.
 */

const SECRET_SALT = 'trolle_secret_key_2026';

export function encodeToken(rawToken: string): string {
  if (!rawToken) return '';
  try {
    let result = '';
    for (let i = 0; i < rawToken.length; i++) {
      const charCode = rawToken.charCodeAt(i);
      const saltCode = SECRET_SALT.charCodeAt(i % SECRET_SALT.length);
      result += String.fromCharCode(charCode ^ saltCode);
    }
    const base64 = btoa(result);
    // Make URL safe by replacing '+' with '-' and '/' with '_' and stripping padding '='
    return base64.replace(/\+/g, '-').replace(/\//g, '_').replace(/=+$/, '');
  } catch {
    return rawToken;
  }
}

export function decodeToken(encodedToken: string): string {
  if (!encodedToken) return '';
  try {
    // Restore base64 standard format from URL-safe format
    let base64 = encodedToken.replace(/-/g, '+').replace(/_/g, '/');
    while (base64.length % 4) {
      base64 += '=';
    }
    const rawXor = atob(base64);
    let result = '';
    for (let i = 0; i < rawXor.length; i++) {
      const charCode = rawXor.charCodeAt(i);
      const saltCode = SECRET_SALT.charCodeAt(i % SECRET_SALT.length);
      result += String.fromCharCode(charCode ^ saltCode);
    }
    // Verify it looks like a valid token (e.g. UUID structure or typical length)
    // UUIDs have 36 characters (including dashes) or are alphanumeric.
    if (result.length > 5) {
      return result;
    }
    return encodedToken;
  } catch {
    return encodedToken;
  }
}
