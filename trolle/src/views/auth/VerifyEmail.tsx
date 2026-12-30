import React, { useEffect, useState } from 'react';
import { Link, useSearchParams } from '@/lib/navigation';
import { AuthLayout } from '../../components/layouts/AuthLayout';
import { AlertCircle, CheckCircle2, Loader2 } from 'lucide-react';
import { verifyChangeEmail, verifyEmail } from '@/lib/api/auth';

export function VerifyEmail() {
  const [searchParams] = useSearchParams();
  const token = searchParams.get('token') ?? '';
  const isChangeEmail = searchParams.get('type') === 'change-email';
  const [status, setStatus] = useState<'loading' | 'success' | 'error'>(token ? 'loading' : 'error');
  const [message, setMessage] = useState(token ? 'Verifying your email...' : 'Verification token is missing.');

  useEffect(() => {
    if (!token) return;

    let cancelled = false;
    const verificationRequest = isChangeEmail ? verifyChangeEmail(token) : verifyEmail(token);
    verificationRequest
      .then((response) => {
        if (!cancelled) {
          setStatus('success');
          setMessage(response?.message ?? 'Your email address has been successfully verified.');
        }
      })
      .catch((err: Error) => {
        if (!cancelled) {
          setStatus('error');
          setMessage(err.message);
        }
      });

    return () => {
      cancelled = true;
    };
  }, [isChangeEmail, token]);

  return (
    <AuthLayout>
      <div className="text-center">
        <div className="mx-auto flex items-center justify-center h-16 w-16 rounded-full bg-emerald-100 mb-6">
          {status === 'loading' ?
          <Loader2 className="h-8 w-8 text-slate-500 animate-spin" /> :
          status === 'success' ?
          <CheckCircle2 className="h-8 w-8 text-emerald-600" /> :
          <AlertCircle className="h-8 w-8 text-rose-600" />
          }
        </div>
        <h2 className="text-2xl font-bold text-slate-900">
          {status === 'loading' ? 'Verifying email' : status === 'success' ? isChangeEmail ? 'Email changed!' : 'Email verified!' : 'Verification failed'}
        </h2>
        <p className="mt-2 text-sm text-slate-600 mb-8">
          {message}
        </p>
        <Link
          to="/login"
          className="w-full flex justify-center py-2.5 px-4 border border-transparent rounded-md shadow-sm text-sm font-medium text-white bg-red-600 hover:bg-red-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-red-500 transition-colors">
          Continue to login
        </Link>
      </div>
    </AuthLayout>);
}
