import React, { useEffect, useState } from 'react';
import { Link, useNavigate } from '@/lib/navigation';
import { AuthLayout } from '../../components/layouts/AuthLayout';
import { SquareKanban, Check, X, Loader2, AlertCircle } from 'lucide-react';
import { motion } from 'framer-motion';
import { acceptInvitation, declineInvitation, joinBoardByCode } from '@/lib/api/boards';
import { getAccessToken } from '@/lib/api/auth-storage';
import { decodeToken } from '@/lib/utils/crypto';

function tokenFromUrl(): string | null {
  if (typeof window === 'undefined') return null;
  const pathParts = window.location.pathname.split('/');
  // Path pattern: /invitations/accept/TOKEN
  if (pathParts.length >= 4 && pathParts[1] === 'invitations' && pathParts[2] === 'accept' && pathParts[3]) {
    return decodeURIComponent(pathParts[3]);
  }
  return new URLSearchParams(window.location.search).get('token');
}

export function AcceptInvitation() {
  const navigate = useNavigate();
  const [status, setStatus] = useState<'idle' | 'accepted' | 'declined'>('idle');
  const [busy, setBusy] = useState<'accept' | 'decline' | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [token, setToken] = useState<string | null>(null);
  const [boardId, setBoardId] = useState<string | null>(null);

  useEffect(() => {
    setToken(tokenFromUrl());
  }, []);

  const handleAccept = async () => {
    if (!token) {
      setError('Invitation token is missing.');
      return;
    }
    if (!getAccessToken()) {
      // Must be logged in for the gateway to inject X-User-Id.
      navigate(`/login?redirect=${encodeURIComponent(`/invitations/accept/${token}`)}`);
      return;
    }
    setBusy('accept');
    setError(null);
    try {
      const decoded = decodeToken(token);
      let boardIdResult: string | null = null;
      
      if (decoded.startsWith('join:')) {
        const boardCode = decoded.substring(5);
        const board = await joinBoardByCode(boardCode);
        boardIdResult = board.id;
      } else {
        const invitation = await acceptInvitation(decoded);
        boardIdResult = invitation?.boardId || null;
      }

      setBoardId(boardIdResult);
      setStatus('accepted');
      setTimeout(() => {
        if (boardIdResult) {
          navigate(`/boards/${boardIdResult}`);
        } else {
          navigate('/boards');
        }
      }, 1500);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to accept invitation.');
    } finally {
      setBusy(null);
    }
  };

  const handleDecline = async () => {
    if (!token) {
      setError('Invitation token is missing.');
      return;
    }
    setBusy('decline');
    setError(null);
    try {
      const decoded = decodeToken(token);
      if (decoded.startsWith('join:')) {
        // No action needed for declining a public code link
      } else {
        await declineInvitation(decoded);
      }
      setStatus('declined');
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to decline invitation.');
    } finally {
      setBusy(null);
    }
  };

  if (status === 'accepted') {
    return (
      <AuthLayout>
        <motion.div initial={{ opacity: 0, scale: 0.95 }} animate={{ opacity: 1, scale: 1 }} className="text-center">
          <div className="mx-auto flex items-center justify-center h-14 w-14 rounded-full bg-emerald-100 mb-4">
            <Check className="h-7 w-7 text-emerald-600" />
          </div>
          <h2 className="text-2xl font-bold text-slate-900">Welcome aboard!</h2>
          <p className="mt-2 text-sm text-slate-600 mb-6 font-medium">Redirecting you to the board...</p>
          <button
            onClick={() => navigate(boardId ? `/boards/${boardId}` : '/boards')}
            className="w-full flex justify-center py-2.5 px-4 border border-transparent rounded-md shadow-sm text-sm font-medium text-white bg-red-600 hover:bg-red-700 transition-colors">
            Go to the board
          </button>
        </motion.div>
      </AuthLayout>);
  }

  if (status === 'declined') {
    return (
      <AuthLayout>
        <div className="text-center">
          <div className="mx-auto flex items-center justify-center h-14 w-14 rounded-full bg-slate-100 mb-4">
            <X className="h-7 w-7 text-slate-500" />
          </div>
          <h2 className="text-2xl font-bold text-slate-900">Invitation declined</h2>
          <p className="mt-2 text-sm text-slate-600 mb-6">No worries — the invitation has been declined.</p>
          <Link to="/boards" className="text-sm font-medium text-red-600 hover:text-red-500">
            Return to your boards
          </Link>
        </div>
      </AuthLayout>);
  }

  return (
    <AuthLayout>
      <div>
        <div className="bg-slate-50 border border-slate-200 rounded-xl p-5 mb-6">
          <div className="flex items-center gap-3 mb-3">
            <div className="w-10 h-10 bg-red-500 rounded-lg flex items-center justify-center text-white shadow-sm">
              <SquareKanban className="w-5 h-5" />
            </div>
            <div>
              <h3 className="font-semibold text-slate-900">Board invitation</h3>
              <p className="text-xs text-slate-500">You&apos;ve been invited to collaborate.</p>
            </div>
          </div>
        </div>

        {error &&
        <div className="mb-4 flex items-center gap-2 rounded-md border border-rose-200 bg-rose-50 px-3 py-2 text-sm text-rose-700">
          <AlertCircle className="w-4 h-4" /> {error}
        </div>
        }

        {!token &&
        <div className="mb-4 text-sm text-amber-700">No invitation token found in the link.</div>
        }

        <div className="space-y-3">
          <button
            onClick={handleAccept}
            disabled={busy !== null || !token}
            className="w-full flex justify-center items-center gap-2 py-2.5 px-4 border border-transparent rounded-md shadow-sm text-sm font-medium text-white bg-red-600 hover:bg-red-700 disabled:bg-red-300 transition-colors">
            {busy === 'accept' && <Loader2 className="w-4 h-4 animate-spin" />}
            Accept invitation
          </button>
          <button
            onClick={handleDecline}
            disabled={busy !== null || !token}
            className="w-full flex justify-center items-center gap-2 py-2.5 px-4 border border-slate-300 rounded-md text-sm font-medium text-slate-700 bg-white hover:bg-slate-50 disabled:opacity-50 transition-colors">
            {busy === 'decline' && <Loader2 className="w-4 h-4 animate-spin" />}
            Decline
          </button>
        </div>
      </div>
    </AuthLayout>);
}
