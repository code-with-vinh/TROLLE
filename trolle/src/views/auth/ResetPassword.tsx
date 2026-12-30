import React, { useState } from 'react';
import { Link, useNavigate, useSearchParams } from '@/lib/navigation';
import { AuthLayout } from '../../components/layouts/AuthLayout';
import { CheckCircle2, Lock } from 'lucide-react';
import { resetPassword } from '@/lib/api/auth';

export function ResetPassword() {
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();
  const token = searchParams.get('token') ?? '';
  const [submitted, setSubmitted] = useState(false);
  const [password, setPassword] = useState('');
  const [confirm, setConfirm] = useState('');
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);

    if (!token) {
      setError('Reset token is missing.');
      return;
    }

    if (password !== confirm) {
      setError("Passwords don't match.");
      return;
    }

    setLoading(true);
    try {
      await resetPassword({ token, newPassword: password });
      setSubmitted(true);
      setTimeout(() => navigate('/login'), 2000);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to reset password.');
    } finally {
      setLoading(false);
    }
  };

  const strength =
  password.length === 0 ?
  0 :
  password.length < 6 ?
  1 :
  password.length < 10 ?
  2 :
  3;
  const strengthLabels = ['', 'Weak', 'Good', 'Strong'];
  const strengthColors = [
  'bg-slate-200',
  'bg-rose-400',
  'bg-amber-400',
  'bg-emerald-500'];

  return (
    <AuthLayout>
      {submitted ?
      <div className="text-center">
        <div className="mx-auto flex items-center justify-center h-12 w-12 rounded-full bg-emerald-100 mb-4">
          <CheckCircle2 className="h-6 w-6 text-emerald-600" />
        </div>
        <h2 className="text-2xl font-bold text-slate-900">Password reset!</h2>
        <p className="mt-2 text-sm text-slate-600 mb-6">
          Your password has been updated. Redirecting you to login...
        </p>
      </div> :
      <>
        <div>
          <div className="mx-auto flex items-center justify-center h-12 w-12 rounded-full bg-red-100 mb-4">
            <Lock className="h-6 w-6 text-red-600" />
          </div>
          <h2 className="text-2xl font-bold text-slate-900">
            Set a new password
          </h2>
          <p className="mt-2 text-sm text-slate-600">
            Choose a strong password you haven't used before.
          </p>
        </div>

        <div className="mt-8">
          <form onSubmit={handleSubmit} className="space-y-5">
            <div>
              <label
                htmlFor="password"
                className="block text-sm font-medium text-slate-700">
                New password
              </label>
              <input
                id="password"
                name="password"
                type="password"
                required
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                className="mt-1 appearance-none block w-full px-3 py-2 border border-slate-300 rounded-md shadow-sm placeholder-slate-400 focus:outline-none focus:ring-red-500 focus:border-red-500 sm:text-sm" />

              {password.length > 0 &&
              <div className="mt-2 flex items-center gap-2">
                <div className="flex-1 h-1.5 bg-slate-200 rounded-full overflow-hidden">
                  <div
                    className={`h-full ${strengthColors[strength]} transition-all`}
                    style={{
                      width: `${strength / 3 * 100}%`
                    }} />
                </div>
                <span className="text-xs font-medium text-slate-500 w-12">
                  {strengthLabels[strength]}
                </span>
              </div>
              }
            </div>

            <div>
              <label
                htmlFor="confirm"
                className="block text-sm font-medium text-slate-700">
                Confirm new password
              </label>
              <input
                id="confirm"
                name="confirmPassword"
                type="password"
                required
                value={confirm}
                onChange={(e) => setConfirm(e.target.value)}
                className="mt-1 appearance-none block w-full px-3 py-2 border border-slate-300 rounded-md shadow-sm placeholder-slate-400 focus:outline-none focus:ring-red-500 focus:border-red-500 sm:text-sm" />

              {confirm.length > 0 && confirm !== password &&
              <p className="mt-1 text-xs text-rose-600">
                Passwords don't match
              </p>
              }
            </div>

            {error &&
            <p className="rounded-md bg-rose-50 px-3 py-2 text-sm font-medium text-rose-700">
              {error}
            </p>
            }

            <button
              type="submit"
              disabled={loading}
              className="w-full flex justify-center py-2.5 px-4 border border-transparent rounded-md shadow-sm text-sm font-medium text-white bg-red-600 hover:bg-red-700 disabled:bg-red-300 disabled:cursor-not-allowed focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-red-500 transition-colors">
              {loading ? 'Resetting...' : 'Reset password'}
            </button>

            <div className="text-center">
              <Link
                to="/login"
                className="text-sm font-medium text-red-600 hover:text-red-500">
                Back to sign in
              </Link>
            </div>
          </form>
        </div>
      </>
      }
    </AuthLayout>);
}
