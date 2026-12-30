import React, { useEffect, useState } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import { X, KeyRound, Loader2 } from 'lucide-react';
import { joinBoardByCode, acceptInvitation, getBoard } from '@/lib/api/boards';
import type { BoardResponse } from '@/lib/api/types';
import { ApiError } from '@/lib/api/client';
import { decodeToken } from '@/lib/utils/crypto';

interface JoinBoardModalProps {
  open: boolean;
  onClose: () => void;
  onJoined?: (board: BoardResponse) => void;
}

export function JoinBoardModal({ open, onClose, onJoined }: JoinBoardModalProps) {
  const [code, setCode] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (!open) {
      setTimeout(() => {
        setCode('');
        setSubmitting(false);
        setError(null);
      }, 200);
    }
  }, [open]);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!code.trim() || submitting) return;

    setSubmitting(true);
    setError(null);

    try {
      let inputVal = code.trim();
      let boardCode = inputVal;

      if (inputVal.includes('/invitations/accept/')) {
        const parts = inputVal.split('/invitations/accept/');
        if (parts[1]) {
          inputVal = parts[1].split('?')[0];
        }
      } else if (inputVal.includes('token=')) {
        const token = new URLSearchParams(inputVal.split('?')[1]).get('token');
        if (token) {
          inputVal = token;
        }
      }

      const decoded = decodeToken(inputVal);
      if (decoded.startsWith('join:')) {
        boardCode = decoded.substring(5);
      } else if (decoded.length === 36 || decoded.includes('-')) {
        const invitation = await acceptInvitation(decoded);
        if (invitation?.boardId) {
          const board = await getBoard(invitation.boardId);
          onJoined?.(board);
          onClose();
          return;
        }
      }

      const board = await joinBoardByCode(boardCode);
      onJoined?.(board);
      onClose();
    } catch (err) {
      setError(err instanceof ApiError ? err.message : 'Failed to join board. Please check the code and try again.');
      setSubmitting(false);
    }
  };

  return (
    <AnimatePresence>
      {open && (
        <motion.div
          initial={{ opacity: 0 }}
          animate={{ opacity: 1 }}
          exit={{ opacity: 0 }}
          transition={{ duration: 0.15 }}
          className="fixed inset-0 bg-slate-900/20 backdrop-blur-sm z-50 flex items-center justify-center p-4"
          onClick={onClose}
        >
          <motion.div
            initial={{ opacity: 0, scale: 0.95, y: 10 }}
            animate={{ opacity: 1, scale: 1, y: 0 }}
            exit={{ opacity: 0, scale: 0.95, y: 10 }}
            transition={{ type: 'spring', damping: 25, stiffness: 300 }}
            className="bg-white rounded-xl shadow-2xl w-full max-w-md overflow-hidden flex flex-col"
            onClick={(e) => e.stopPropagation()}
          >
            {/* Header */}
            <div className="relative px-6 py-5 border-b border-slate-100 flex items-center justify-between">
              <div className="flex items-center gap-2">
                <KeyRound className="w-5 h-5 text-red-600" />
                <h2 className="text-lg font-semibold text-slate-900">Join a board</h2>
              </div>
              <button
                onClick={onClose}
                className="p-1.5 text-slate-400 hover:text-slate-600 hover:bg-slate-100 rounded-md transition-colors"
              >
                <X className="w-5 h-5" />
              </button>
            </div>

            {/* Body */}
            <form onSubmit={handleSubmit} className="p-6 space-y-4">
              <div>
                <label className="block text-xs font-semibold text-slate-500 uppercase tracking-wider mb-2">
                  Board Code
                </label>
                <input
                  type="text"
                  value={code}
                  onChange={(e) => setCode(e.target.value)}
                  placeholder="e.g. Q6WSHC"
                  autoFocus
                  className="w-full px-3 py-2 text-base font-semibold text-slate-900 bg-slate-50 border border-slate-200 rounded-lg focus:bg-white focus:border-red-500 focus:ring-1 focus:ring-red-500 transition-all uppercase tracking-wider text-center"
                />
                <p className="text-xs text-slate-400 mt-2 leading-relaxed">
                  Enter the 6-character code shared by the board owner or administrator.
                </p>
              </div>

              {error && (
                <div className="rounded-lg border border-rose-200 bg-rose-50 px-4 py-2.5 text-xs font-medium text-rose-700">
                  {error}
                </div>
              )}

              {/* Footer */}
              <div className="pt-2 flex items-center justify-end gap-3">
                <button
                  type="button"
                  onClick={onClose}
                  className="px-4 py-2 text-sm font-medium text-slate-600 hover:text-slate-900 hover:bg-slate-100 rounded-lg transition-colors"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  disabled={!code.trim() || submitting}
                  className="px-4 py-2 text-sm font-medium text-white bg-red-600 hover:bg-red-700 disabled:bg-red-300 disabled:cursor-not-allowed rounded-lg transition-colors shadow-sm flex items-center gap-2"
                >
                  {submitting && <Loader2 className="w-4 h-4 animate-spin" />}
                  {submitting ? 'Joining…' : 'Join board'}
                </button>
              </div>
            </form>
          </motion.div>
        </motion.div>
      )}
    </AnimatePresence>
  );
}
