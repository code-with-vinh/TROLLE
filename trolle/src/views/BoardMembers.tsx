import React, { useCallback, useEffect, useMemo, useState } from 'react';
import { Link, useParams } from '@/lib/navigation';
import { ArrowLeft, UserPlus, X, Loader2, Search, Crown, Shield, User as UserIcon } from 'lucide-react';
import {
  cancelInvitation,
  changeMemberRole,
  getBoard,
  getBoardMembers,
  getPendingInvitations,
  removeBoardMember,
} from '@/lib/api/boards';
import type { BoardInvitationResponse, BoardMemberResponse, BoardMemberRole, BoardResponse } from '@/lib/api/types';
import { InviteMembersModal } from '../components/InviteMembersModal';
import { Pagination } from '../components/ui/Pagination';
import { getPublicUser } from '@/lib/api/users';
import { useCurrentUser } from '@/hooks/useCurrentUser';

const PAGE_SIZE = 8;
const ROLE_RANK: Record<BoardMemberRole, number> = { OWNER: 0, ADMIN: 1, MEMBER: 2 };
const ROLE_BADGE: Record<BoardMemberRole, { label: string; cls: string; icon: React.ComponentType<{ className?: string }> }> = {
  OWNER: { label: 'Owner', cls: 'bg-amber-50 text-amber-700 border-amber-200', icon: Crown },
  ADMIN: { label: 'Admin', cls: 'bg-violet-50 text-violet-700 border-violet-200', icon: Shield },
  MEMBER: { label: 'Member', cls: 'bg-slate-100 text-slate-600 border-slate-200', icon: UserIcon },
};

const avatarUrl = (seed: string) =>
  `https://ui-avatars.com/api/?name=${encodeURIComponent(seed)}&background=fee2e2&color=b91c1c`;

type Profile = { name: string; email?: string; avatar?: string };

export function BoardMembers({ embedded = false }: { embedded?: boolean } = {}) {
  const params = useParams();
  const boardId = typeof params.id === 'string' ? params.id : '';
  const { user: currentUser } = useCurrentUser();

  const [activeTab, setActiveTab] = useState<'Members' | 'Invitations'>('Members');
  const [isInviteModalOpen, setIsInviteModalOpen] = useState(false);
  const [board, setBoard] = useState<BoardResponse | null>(null);
  const [members, setMembers] = useState<BoardMemberResponse[]>([]);
  const [invitations, setInvitations] = useState<BoardInvitationResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [memberProfiles, setMemberProfiles] = useState<Record<string, Profile>>({});

  // Filters + pagination
  const [search, setSearch] = useState('');
  const [roleFilter, setRoleFilter] = useState<'' | BoardMemberRole>('');
  const [page, setPage] = useState(1);

  const isOwner = !!(board && currentUser && board.ownerId === currentUser.id);

  const loadMembers = useCallback(() => {
    if (!boardId) return;
    return getBoardMembers(boardId)
      .then(async (mList) => {
        setMembers(mList);
        const profiles: Record<string, Profile> = {};
        await Promise.all(
          mList.map(async (member) => {
            try {
              const u = await getPublicUser(member.userId);
              const name = u.displayName || u.fullName || `User ${member.userId.slice(0, 6)}`;
              profiles[member.userId] = { name, email: u.email || undefined, avatar: u.avatarUrl || avatarUrl(name) };
            } catch (err) {
              console.error('Failed to load profile for user:', member.userId, err);
            }
          }),
        );
        setMemberProfiles((prev) => ({ ...prev, ...profiles }));
      })
      .catch((err: Error) => setError(err.message));
  }, [boardId]);

  const loadInvitations = useCallback(() => {
    if (!boardId) return;
    return getPendingInvitations(boardId).then(setInvitations).catch(() => undefined);
  }, [boardId]);

  useEffect(() => {
    if (!boardId) return;
    setLoading(true);
    Promise.all([
      getBoard(boardId).then(setBoard).catch(() => undefined),
      loadMembers(),
      loadInvitations(),
    ]).finally(() => setLoading(false));
  }, [boardId, loadMembers, loadInvitations]);

  // Reset to page 1 when the view or filters change.
  useEffect(() => {
    setPage(1);
  }, [activeTab, search, roleFilter]);

  const handleRoleChange = async (member: BoardMemberResponse, role: string) => {
    const snapshot = members;
    setMembers((prev) => prev.map((m) => (m.userId === member.userId ? { ...m, role: role as BoardMemberRole } : m)));
    try {
      await changeMemberRole(boardId, member.userId, role);
    } catch {
      setMembers(snapshot);
    }
  };

  const handleRemove = async (member: BoardMemberResponse) => {
    const snapshot = members;
    setMembers((prev) => prev.filter((m) => m.userId !== member.userId));
    try {
      await removeBoardMember(boardId, member.userId);
    } catch (err) {
      setMembers(snapshot);
      setError(err instanceof Error ? err.message : 'Failed to remove member.');
    }
  };

  const handleCancelInvite = async (inv: BoardInvitationResponse) => {
    const snapshot = invitations;
    setInvitations((prev) => prev.filter((i) => i.id !== inv.id));
    try {
      await cancelInvitation(boardId, inv.id);
    } catch (err) {
      setInvitations(snapshot);
      setError(err instanceof Error ? err.message : 'Failed to cancel invitation.');
    }
  };

  const memberEmails = useMemo(
    () => new Set(Object.values(memberProfiles).map((p) => p.email?.toLowerCase()).filter(Boolean)),
    [memberProfiles],
  );
  const pendingInvitations = useMemo(
    () => invitations.filter((inv) => !memberEmails.has(inv.email.toLowerCase())),
    [invitations, memberEmails],
  );

  // Role breakdown for the summary line.
  const roleCounts = useMemo(() => {
    const c = { OWNER: 0, ADMIN: 0, MEMBER: 0 } as Record<BoardMemberRole, number>;
    for (const m of members) c[m.role] = (c[m.role] ?? 0) + 1;
    return c;
  }, [members]);

  const filteredMembers = useMemo(() => {
    const q = search.trim().toLowerCase();
    return members
      .filter((m) => {
        if (roleFilter && m.role !== roleFilter) return false;
        if (q) {
          const p = memberProfiles[m.userId];
          const hay = `${p?.name ?? ''} ${p?.email ?? ''} ${m.userId}`.toLowerCase();
          if (!hay.includes(q)) return false;
        }
        return true;
      })
      .sort((a, b) => {
        const byRole = ROLE_RANK[a.role] - ROLE_RANK[b.role];
        if (byRole !== 0) return byRole;
        return (memberProfiles[a.userId]?.name ?? '').localeCompare(memberProfiles[b.userId]?.name ?? '');
      });
  }, [members, roleFilter, search, memberProfiles]);

  const filteredInvitations = useMemo(() => {
    const q = search.trim().toLowerCase();
    return q ? pendingInvitations.filter((inv) => inv.email.toLowerCase().includes(q)) : pendingInvitations;
  }, [pendingInvitations, search]);

  const onMembersTab = activeTab === 'Members' || !isOwner;
  const activeList = onMembersTab ? filteredMembers : filteredInvitations;
  const pageCount = Math.max(1, Math.ceil(activeList.length / PAGE_SIZE));
  const currentPage = Math.min(page, pageCount);
  const pagedMembers = filteredMembers.slice((currentPage - 1) * PAGE_SIZE, currentPage * PAGE_SIZE);
  const pagedInvitations = filteredInvitations.slice((currentPage - 1) * PAGE_SIZE, currentPage * PAGE_SIZE);

  return (
    <div className="max-w-5xl mx-auto p-8">
      <div className="mb-6">
        {!embedded && (
          <Link
            to={`/boards/${boardId}`}
            className="inline-flex items-center gap-2 text-sm font-medium text-slate-500 hover:text-slate-900 transition-colors mb-4">
            <ArrowLeft className="w-4 h-4" /> Back to board
          </Link>
        )}
        <div className="flex items-center justify-between flex-wrap gap-3">
          <div>
            <h1 className="text-2xl font-bold text-slate-900">{board?.title ?? 'Board'} Members</h1>
            <p className="text-slate-500 mt-1 text-sm">
              {members.length} {members.length === 1 ? 'member' : 'members'}
              {roleCounts.ADMIN > 0 && ` · ${roleCounts.ADMIN} admin${roleCounts.ADMIN > 1 ? 's' : ''}`}
              {pendingInvitations.length > 0 && ` · ${pendingInvitations.length} pending`}
            </p>
          </div>
          {isOwner && (
            <button
              onClick={() => setIsInviteModalOpen(true)}
              className="flex items-center gap-2 bg-red-600 hover:bg-red-700 text-white px-4 py-2 rounded-lg font-medium transition-colors shadow-sm">
              <UserPlus className="w-4 h-4" />
              Invite members
            </button>
          )}
        </div>
      </div>

      {error && (
        <div className="mb-4 rounded-lg border border-rose-200 bg-rose-50 px-4 py-2 text-sm font-medium text-rose-700">{error}</div>
      )}

      <div className="bg-white border border-slate-200 rounded-xl shadow-sm overflow-hidden">
        {/* Tabs */}
        <div className="flex border-b border-slate-200 px-4">
          <button
            onClick={() => setActiveTab('Members')}
            className={`px-4 py-3 text-sm font-medium border-b-2 transition-colors ${activeTab === 'Members' ? 'border-red-600 text-red-600' : 'border-transparent text-slate-500 hover:text-slate-700'}`}>
            Members ({members.length})
          </button>
          {isOwner && (
            <button
              onClick={() => setActiveTab('Invitations')}
              className={`px-4 py-3 text-sm font-medium border-b-2 transition-colors ${activeTab === 'Invitations' ? 'border-red-600 text-red-600' : 'border-transparent text-slate-500 hover:text-slate-700'}`}>
              Pending invitations ({pendingInvitations.length})
            </button>
          )}
        </div>

        {/* Filter bar */}
        <div className="flex flex-wrap items-center gap-2 px-4 py-3 border-b border-slate-100">
          <div className="relative flex-1 min-w-[200px]">
            <Search className="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-slate-400" />
            <input
              value={search}
              onChange={(e) => setSearch(e.target.value)}
              placeholder={onMembersTab ? 'Search members…' : 'Search invitations…'}
              className="w-full pl-9 pr-3 py-2 text-sm bg-white border border-slate-200 rounded-lg focus:outline-none focus:border-red-400 focus:ring-1 focus:ring-red-200"
            />
          </div>
          {onMembersTab && (
            <select
              value={roleFilter}
              onChange={(e) => setRoleFilter(e.target.value as '' | BoardMemberRole)}
              className="text-sm bg-white border border-slate-200 rounded-lg px-3 py-2 text-slate-700 focus:outline-none focus:border-red-400 focus:ring-1 focus:ring-red-200">
              <option value="">All roles</option>
              <option value="OWNER">Owner</option>
              <option value="ADMIN">Admin</option>
              <option value="MEMBER">Member</option>
            </select>
          )}
        </div>

        {loading ? (
          <div className="flex items-center justify-center gap-2 p-10 text-slate-500">
            <Loader2 className="w-5 h-5 animate-spin" /> Loading…
          </div>
        ) : onMembersTab ? (
          <table className="w-full text-sm text-left">
            <thead className="bg-slate-50 border-b border-slate-200 text-slate-500 font-medium">
              <tr>
                <th className="px-6 py-3">User</th>
                <th className="px-6 py-3">Role</th>
                <th className="px-6 py-3">Joined</th>
                <th className="px-6 py-3 text-right">Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-200">
              {pagedMembers.map((member) => {
                const profile = memberProfiles[member.userId];
                const isYou = currentUser?.id === member.userId;
                const badge = ROLE_BADGE[member.role];
                const editable = isOwner && member.role !== 'OWNER';
                return (
                  <tr key={member.id} className="hover:bg-slate-50">
                    <td className="px-6 py-4">
                      <div className="flex items-center gap-3">
                        <img
                          src={profile?.avatar || avatarUrl(profile?.name || member.userId)}
                          alt={profile?.name || member.userId}
                          className="h-9 w-9 rounded-full object-cover bg-slate-100"
                        />
                        <div className="min-w-0">
                          <div className="font-semibold text-slate-900 flex items-center gap-1.5">
                            {profile?.name || `User ${member.userId.slice(0, 6)}`}
                            {isYou && <span className="text-[10px] font-semibold text-red-600 bg-red-50 px-1.5 py-0.5 rounded">You</span>}
                          </div>
                          {profile?.email && <div className="text-xs text-slate-500 font-medium truncate">{profile.email}</div>}
                        </div>
                      </div>
                    </td>
                    <td className="px-6 py-4">
                      {editable ? (
                        <select
                          value={member.role}
                          onChange={(e) => handleRoleChange(member, e.target.value)}
                          className="text-xs font-medium bg-slate-100 border-transparent rounded-md py-1 pl-2 pr-6 focus:ring-red-500 focus:border-red-500">
                          <option value="MEMBER">Member</option>
                          <option value="ADMIN">Admin</option>
                        </select>
                      ) : (
                        <span className={`inline-flex items-center gap-1 px-2 py-0.5 rounded-md border text-xs font-medium ${badge.cls}`}>
                          <badge.icon className="w-3 h-3" />
                          {badge.label}
                        </span>
                      )}
                    </td>
                    <td className="px-6 py-4 text-slate-500">
                      {member.joinedAt ? new Date(member.joinedAt).toLocaleDateString() : '—'}
                    </td>
                    <td className="px-6 py-4 text-right">
                      {isOwner && member.role !== 'OWNER' && (
                        <button
                          onClick={() => handleRemove(member)}
                          title="Remove member"
                          className="text-slate-400 hover:text-rose-600 transition-colors p-1">
                          <X className="w-4 h-4" />
                        </button>
                      )}
                    </td>
                  </tr>
                );
              })}
              {filteredMembers.length === 0 && (
                <tr>
                  <td colSpan={4} className="px-6 py-8 text-center text-slate-400">
                    {search || roleFilter ? 'No members match your filters.' : 'No members yet.'}
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        ) : (
          <table className="w-full text-sm text-left">
            <thead className="bg-slate-50 border-b border-slate-200 text-slate-500 font-medium">
              <tr>
                <th className="px-6 py-3">Email</th>
                <th className="px-6 py-3">Status</th>
                <th className="px-6 py-3">Expires</th>
                <th className="px-6 py-3 text-right">Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-200">
              {pagedInvitations.map((inv) => (
                <tr key={inv.id} className="hover:bg-slate-50">
                  <td className="px-6 py-4">
                    <div className="font-medium text-slate-900">{inv.email}</div>
                    <div className="text-xs text-slate-500">Role: {inv.role}</div>
                  </td>
                  <td className="px-6 py-4">
                    <span className="inline-flex items-center px-2 py-0.5 rounded text-xs font-medium bg-amber-100 text-amber-800">{inv.status}</span>
                  </td>
                  <td className="px-6 py-4 text-slate-500">{inv.expiresAt ? new Date(inv.expiresAt).toLocaleDateString() : '—'}</td>
                  <td className="px-6 py-4 text-right">
                    <button onClick={() => handleCancelInvite(inv)} className="text-rose-600 hover:text-rose-900 font-medium">
                      Cancel
                    </button>
                  </td>
                </tr>
              ))}
              {filteredInvitations.length === 0 && (
                <tr>
                  <td colSpan={4} className="px-6 py-8 text-center text-slate-400">
                    {search ? 'No invitations match your search.' : 'No pending invitations.'}
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        )}
      </div>

      {!loading && (
        <Pagination page={currentPage} pageCount={pageCount} total={activeList.length} pageSize={PAGE_SIZE} onChange={setPage} />
      )}

      <InviteMembersModal
        open={isInviteModalOpen}
        boardName={board?.title}
        boardId={boardId}
        onClose={() => setIsInviteModalOpen(false)}
        onInvited={() => {
          setActiveTab('Invitations');
          loadInvitations();
        }}
      />
    </div>
  );
}
