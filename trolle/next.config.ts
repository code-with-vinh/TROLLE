import type { NextConfig } from "next";

const nextConfig: NextConfig = {
  async headers() {
    // Google Sign-In opens a popup and polls `window.closed`; without this the browser
    // isolates the opener and logs "COOP policy would block the window.closed call".
    // It is required in development too, since that is where the popup is exercised.
    const alwaysOn = [
      {
        key: 'Cross-Origin-Opener-Policy',
        value: 'same-origin-allow-popups',
      },
    ];

    // Hardening that only matters for a deployed origin.
    const productionOnly =
      process.env.NODE_ENV === 'production'
        ? [
            // Do not leak the full URL (which contains the board id) to third-party
            // sites via the Referer header. Access is still enforced server-side, so
            // the id is only an identifier — this is defense-in-depth.
            {
              key: 'Referrer-Policy',
              value: 'strict-origin-when-cross-origin',
            },
            // Prevent MIME-sniffing of responses.
            {
              key: 'X-Content-Type-Options',
              value: 'nosniff',
            },
          ]
        : [];

    return [
      {
        source: '/(.*)',
        headers: [...alwaysOn, ...productionOnly],
      },
    ];
  },
  async rewrites() {
    const apiTarget = (process.env.API_PROXY_TARGET ?? process.env.NEXT_PUBLIC_API_BASE_URL ?? '').replace(/\/$/, '');

    if (!apiTarget) return [];

    return [
      {
        source: '/api/:path*',
        destination: `${apiTarget}/api/:path*`,
      },
    ];
  },
};

export default nextConfig;
