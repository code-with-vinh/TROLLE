import React, { useEffect, useState } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import { X, Mail, Link2, Copy, Check, RefreshCw } from 'lucide-react';
import { MemberAvatar } from './ui/MemberAvatar';
import { searchUsers, getPublicUser } from '@/lib/api/users';
import { inviteMember, getBoardMembers, regenerateBoardCode } from '@/lib/api/boards';
import type { UserSearchResponse } from '@/lib/api/types';
import type { User } from '@/types/board';
import { encodeToken } from '@/lib/utils/crypto';

type BoardMemberView = { user: User; role: string };
interface InviteMembersModalProps {
  open: boolean;
  boardName?: string;
  boardId?: string;
  boardCode?: string;
  onClose: () => void;
  onInvited?: () => void;
}
const createInviteUrl = (boardCode?: string) => {
  if (typeof window === 'undefined') return '';
  const rawToken = boardCode ? `join:${boardCode}` : (window.crypto?.randomUUID?.() ?? Math.random().toString(36).slice(2, 14));
  const encoded = encodeToken(rawToken);
  return `${window.location.origin}/invitations/accept/${encodeURIComponent(encoded)}`;
};

export function InviteMembersModal({
  open,
  boardName = 'this board',
  boardId,
  boardCode,
  onClose,
  onInvited
}: InviteMembersModalProps) {
  type Invitee = { email: string; role: 'MEMBER' | 'ADMIN' };
  const [emailInput, setEmailInput] = useState('');
  const [invitees, setInvitees] = useState<Invitee[]>([]);

  const [copied, setCopied] = useState(false);
  const [userMatches, setUserMatches] = useState<UserSearchResponse[]>([]);
  const [searchingUsers, setSearchingUsers] = useState(false);
  const [activeMatchIndex, setActiveMatchIndex] = useState<number>(-1);

  useEffect(() => {
    setActiveMatchIndex(-1);
  }, [userMatches]);

  const [inviteUrl, setInviteUrl] = useState('');
  const [sending, setSending] = useState(false);
  const [sendError, setSendError] = useState<string | null>(null);
  const [boardMembers, setBoardMembers] = useState<BoardMemberView[]>([]);
  const [regenerating, setRegenerating] = useState(false);
  const [regenerateError, setRegenerateError] = useState<string | null>(null);

  useEffect(() => {
    if (!open || !boardId) return;
    let cancelled = false;
    getBoardMembers(boardId)
      .then(async (rows) => {
        const enriched = await Promise.all(
          rows.map(async (m): Promise<BoardMemberView> => {
            const fallbackName = `User ${m.userId.slice(0, 6)}`;
            const avatarFor = (name: string) =>
              `https://ui-avatars.com/api/?name=${encodeURIComponent(name)}&background=fee2e2&color=b91c1c`;
            try {
              const p = await getPublicUser(m.userId);
              const name = p.displayName || p.fullName || fallbackName;
              return { user: { id: m.userId, name, avatar: p.avatarUrl || avatarFor(name) }, role: m.role };
            } catch {
              return { user: { id: m.userId, name: fallbackName, avatar: avatarFor(fallbackName) }, role: m.role };
            }
          }),
        );
        if (!cancelled) setBoardMembers(enriched);
      })
      .catch(() => {
        if (!cancelled) setBoardMembers([]);
      });
    return () => {
      cancelled = true;
    };
  }, [open, boardId]);

  useEffect(() => {
    if (open && !inviteUrl) {
      setInviteUrl(createInviteUrl(boardCode));
    }

    if (!open) {
      setTimeout(() => {
        setEmailInput('');
        setInvitees([]);
      }, 200);
    }

  }, [inviteUrl, open, boardCode]);
  useEffect(() => {
    const handleKeyDown = (e: KeyboardEvent) => {
      if (!open) return;
      if (e.key === 'Escape') onClose();
    };
    document.addEventListener('keydown', handleKeyDown);
    return () => document.removeEventListener('keydown', handleKeyDown);
  }, [open, onClose]);
  useEffect(() => {
    if (!open || emailInput.trim().length < 2) {
      setUserMatches([]);
      setSearchingUsers(false);
      return;
    }

    let cancelled = false;
    const timeout = window.setTimeout(() => {
      setSearchingUsers(true);
      searchUsers(emailInput.trim())
        .then((matches) => {
          if (!cancelled) setUserMatches(matches);
        })
        .catch(() => {
          if (!cancelled) setUserMatches([]);
        })
        .finally(() => {
          if (!cancelled) setSearchingUsers(false);
        });
    }, 250);

    return () => {
      cancelled = true;
      window.clearTimeout(timeout);
    };
  }, [emailInput, open]);
  const addChip = (raw: string) => {
    const trimmed = raw.trim().replace(/,$/, '');
    if (!trimmed) return;
    // Basic email validation
    if (!/.+@.+\..+/.test(trimmed)) return;
    if (invitees.some((item) => item.email.toLowerCase() === trimmed.toLowerCase())) return;
    setInvitees([...invitees, { email: trimmed, role: 'MEMBER' }]);
  };
  const handleEmailKeyDown = (e: React.KeyboardEvent<HTMLInputElement>) => {
    if (e.key === 'Enter') {
      e.preventDefault();
      if (userMatches.length > 0) {
        const targetIndex = activeMatchIndex >= 0 && activeMatchIndex < userMatches.length ? activeMatchIndex : 0;
        handleSelectUser(userMatches[targetIndex]);
      } else {
        addChip(emailInput);
        setEmailInput('');
      }
    } else if (e.key === ',') {
      e.preventDefault();
      addChip(emailInput);
      setEmailInput('');
    } else if (e.key === 'ArrowDown') {
      if (userMatches.length > 0) {
        e.preventDefault();
        setActiveMatchIndex((prev) => (prev + 1) % userMatches.length);
      }
    } else if (e.key === 'ArrowUp') {
      if (userMatches.length > 0) {
        e.preventDefault();
        setActiveMatchIndex((prev) => (prev - 1 + userMatches.length) % userMatches.length);
      }
    } else if (e.key === 'Backspace' && !emailInput && invitees.length > 0) {
      setInvitees(invitees.slice(0, -1));
    }
  };

  const handleCopy = async () => {
    try {
      await navigator.clipboard.writeText(inviteUrl);
      setCopied(true);
      setTimeout(() => setCopied(false), 1200);
    } catch {}
  };
  // The invite link is derived from the board code, so a new link only exists
  // once the server issues a new code — rebuilding the URL client-side would
  // hand back the identical link and leave the old one working.
  const handleRegenerateLink = async () => {
    if (!boardId || regenerating) return;
    setRegenerating(true);
    setRegenerateError(null);
    try {
      const board = await regenerateBoardCode(boardId);
      setInviteUrl(createInviteUrl(board.boardCode));
      onInvited?.();
    } catch (err) {
      setRegenerateError(err instanceof Error ? err.message : 'Unable to regenerate the invite link.');
    } finally {
      setRegenerating(false);
    }
  };
  const handleSendInvites = async () => {
    if (invitees.length === 0 || sending) return;
    if (!boardId) {
      setSendError('No board selected for invitation.');
      return;
    }
    setSending(true);
    setSendError(null);
    try {
      await Promise.all(invitees.map((item) => inviteMember(boardId, item.email, item.role)));
      onInvited?.();
      onClose();
    } catch (err) {
      setSendError(err instanceof Error ? err.message : 'Failed to send invitations.');
    } finally {
      setSending(false);
    }
  };

  const handleSelectUser = (user: UserSearchResponse) => {
    addChip(user.email);
    setEmailInput('');
    setUserMatches([]);
  };
  return (
    <AnimatePresence>
      {open &&
      <motion.div
        initial={{
          opacity: 0
        }}
        animate={{
          opacity: 1
        }}
        exit={{
          opacity: 0
        }}
        transition={{
          duration: 0.15
        }}
        className="fixed inset-0 bg-slate-900/20 backdrop-blur-sm z-50 flex items-center justify-center p-4"
        onClick={onClose}>
        
          <motion.div
          initial={{
            opacity: 0,
            scale: 0.95,
            y: 10
          }}
          animate={{
            opacity: 1,
            scale: 1,
            y: 0
          }}
          exit={{
            opacity: 0,
            scale: 0.95,
            y: 10
          }}
          transition={{
            type: 'spring',
            damping: 25,
            stiffness: 300
          }}
          className="bg-white rounded-xl shadow-2xl w-full max-w-xl overflow-hidden flex flex-col max-h-[90vh]"
          onClick={(e) => e.stopPropagation()}>
          
            {/* Header */}
            <div className="flex items-center justify-between px-6 py-4 border-b border-slate-100">
              <h2 className="text-lg font-semibold text-slate-800">
                Invite to <span className="text-slate-500">{boardName}</span>
              </h2>
              <button
              onClick={onClose}
              className="p-1.5 text-slate-400 hover:text-slate-700 hover:bg-slate-100 rounded-md transition-colors">
              
                <X className="w-5 h-5" />
              </button>
            </div>

            {/* Body */}
            <div className="p-6 overflow-y-auto flex-1 space-y-6">
              {/* Email invite */}
              <div>
                <div className="flex items-center gap-2 mb-2">
                  <Mail className="w-4 h-4 text-red-600" />
                  <label className="text-sm font-semibold text-slate-700">
                    Invite by email
                  </label>
                </div>
                <div className="flex flex-wrap items-center gap-1.5 p-2 border border-slate-200 rounded-lg bg-slate-50 focus-within:bg-white focus-within:border-red-500 focus-within:ring-1 focus-within:ring-red-500 transition-all">
                  <input
                    type="text"
                    value={emailInput}
                    onChange={(e) => setEmailInput(e.target.value)}
                    onKeyDown={handleEmailKeyDown}
                    onBlur={() => {
                      if (emailInput.trim()) {
                        addChip(emailInput);
                        setEmailInput('');
                      }
                    }}
                    placeholder="email@example.com, another@example.com"
                    className="flex-1 min-w-[200px] bg-transparent outline-none text-sm text-slate-800 placeholder-slate-400 py-1 px-1" />
                </div>
                <p className="text-xs text-slate-500 mt-1.5">
                  Press Enter or comma to add. Invitees will get an email with a
                  join link.
                </p>

                {(searchingUsers || userMatches.length > 0) &&
                <div className="mt-2 border border-slate-200 rounded-lg overflow-hidden bg-white shadow-sm max-h-[160px] overflow-y-auto">
                  {searchingUsers ?
                  <div className="px-3 py-2 text-sm text-slate-500">
                    Searching...
                  </div> :
                  userMatches.map((user, index) =>
                  <button
                    key={user.id}
                    onMouseDown={(e) => {
                      e.preventDefault();
                      handleSelectUser(user);
                    }}
                    className={`w-full flex items-center gap-3 px-3 py-2 text-left hover:bg-slate-50 transition-colors ${index === activeMatchIndex ? 'bg-slate-100' : ''}`}>

                    <img
                      src={user.avatarUrl || `https://ui-avatars.com/api/?name=${encodeURIComponent(user.displayName || user.email)}&background=fee2e2&color=b91c1c`}
                      alt={user.displayName || user.email}
                      className="h-7 w-7 rounded-full object-cover bg-slate-100" />
                    <span className="min-w-0">
                      <span className="block truncate text-sm font-medium text-slate-800">
                        {user.displayName || user.fullName || user.email}
                      </span>
                      <span className="block truncate text-xs text-slate-500">
                        {user.email}
                      </span>
                    </span>
                  </button>
                  )
                  }
                </div>
                }

                {invitees.length > 0 && (
                  <div className="mt-4 border border-slate-100 rounded-lg p-3 bg-slate-50/50">
                    <p className="text-xs font-semibold text-slate-500 uppercase tracking-wider mb-2">
                      Invite List ({invitees.length})
                    </p>
                    <div className="divide-y divide-slate-100 max-h-[150px] overflow-y-auto pr-1">
                      {invitees.map((item) => (
                        <div key={item.email} className="flex items-center justify-between py-2 first:pt-0 last:pb-0">
                          <span className="text-sm font-medium text-slate-700 truncate mr-2">
                            {item.email}
                          </span>
                          <div className="flex items-center gap-2">
                            <select
                              value={item.role}
                              onChange={(e) => {
                                const newRole = e.target.value as 'MEMBER' | 'ADMIN';
                                setInvitees((prev) => prev.map((inv) => inv.email === item.email ? { ...inv, role: newRole } : inv));
                              }}
                              className="text-xs border border-slate-200 rounded-md py-1 px-1.5 bg-white text-slate-700 focus:outline-none focus:border-red-500 focus:ring-1 focus:ring-red-500"
                            >
                              <option value="MEMBER">Member</option>
                              <option value="ADMIN">Admin</option>
                            </select>
                            <button
                              onClick={() => setInvitees((prev) => prev.filter((inv) => inv.email !== item.email))}
                              className="p-1 text-slate-400 hover:text-slate-600 rounded hover:bg-slate-100 transition-colors"
                            >
                              <X className="w-3.5 h-3.5" />
                            </button>
                          </div>
                        </div>
                      ))}
                    </div>
                  </div>
                )}

                <div className="flex items-center justify-end mt-4">
                  <button
                  onClick={handleSendInvites}
                  disabled={invitees.length === 0 || sending}
                  className="px-4 py-1.5 text-sm font-medium text-white bg-red-600 hover:bg-red-700 disabled:bg-red-300 disabled:cursor-not-allowed rounded-md transition-colors shadow-sm">
                  
                    {sending ? 'Sending…' : 'Send invites'}
                  </button>
                </div>
                {sendError &&
                <p className="text-xs text-rose-600 mt-2">{sendError}</p>
                }

              </div>

              {/* Divider */}
              <div className="relative">
                <div className="absolute inset-0 flex items-center">
                  <div className="w-full border-t border-slate-200" />
                </div>
                <div className="relative flex justify-center">
                  <span className="bg-white px-3 text-xs font-medium text-slate-400 uppercase tracking-wider">
                    Or
                  </span>
                </div>
              </div>

              {/* Invite by link */}
              <div>
                <div className="flex items-center gap-2 mb-2">
                  <Link2 className="w-4 h-4 text-emerald-600" />
                  <label className="text-sm font-semibold text-slate-800">
                    Invite by link
                  </label>
                </div>
                <div className="flex items-center gap-2">
                  <input
                  type="text"
                  readOnly
                  value={inviteUrl}
                  className="flex-1 px-3 py-2 text-sm font-mono text-slate-700 bg-slate-50 border border-slate-200 rounded-md focus:outline-none" />
                
                  <button
                  onClick={handleCopy}
                  className={`p-2 border rounded-md transition-colors ${copied ? 'bg-emerald-50 border-emerald-200 text-emerald-700' : 'bg-white border-slate-200 text-slate-600 hover:bg-slate-50'}`}
                  title="Copy link">
                  
                    {copied ?
                  <Check className="w-4 h-4" /> :

                  <Copy className="w-4 h-4" />
                  }
                  </button>
                </div>

                <p className="text-xs text-slate-500 mt-2">
                  Anyone with this link joins as a Member. Regenerating issues a
                  new board code and immediately invalidates the old link.
                </p>

                <button
                onClick={handleRegenerateLink}
                disabled={regenerating || !boardId}
                className="flex items-center gap-1.5 text-xs font-medium text-slate-500 hover:text-red-600 disabled:opacity-50 mt-3 transition-colors">

                  <RefreshCw className={`w-3 h-3 ${regenerating ? 'animate-spin' : ''}`} />
                  {regenerating ? 'Regenerating…' : 'Regenerate link'}
                </button>
                {regenerateError &&
                <p className="text-xs text-rose-600 mt-2">{regenerateError}</p>
                }
              </div>

              {/* Existing members */}
              <div>
                <label className="block text-xs font-semibold text-slate-500 uppercase tracking-wider mb-2">
                  Already on this board ({boardMembers.length})
                </label>
                <div className="space-y-1.5">
                  {boardMembers.map((m) =>
                <div
                  key={m.user.id}
                  className="flex items-center gap-2.5 px-3 py-2 rounded-md hover:bg-slate-50">
                  
                      <MemberAvatar
                    user={m.user}
                    size="sm"
                    showTooltip={false} />
                  
                      <div className="flex-1 min-w-0">
                        <div className="text-sm font-medium text-slate-800 truncate">
                          {m.user.name}
                        </div>
                      </div>
                      <span
                    className={`text-[11px] font-semibold px-2 py-0.5 rounded uppercase tracking-wider ${m.role === 'OWNER' ? 'bg-amber-100 text-amber-700' : m.role === 'ADMIN' ? 'bg-red-100 text-red-700' : 'bg-slate-100 text-slate-600'}`}>
                    
                        {m.role}
                      </span>
                    </div>
                )}
                </div>
              </div>
            </div>

            {/* Footer */}
            <div className="px-6 py-4 bg-slate-50 border-t border-slate-100 flex items-center justify-end gap-3">
              <button
              onClick={onClose}
              className="px-4 py-2 text-sm font-medium text-slate-600 hover:text-slate-900 hover:bg-slate-200 rounded-lg transition-colors">
              
                Done
              </button>
            </div>
          </motion.div>
        </motion.div>
      }
    </AnimatePresence>);

}
