import React, { ComponentType, useEffect, useMemo, useState } from 'react';
import { Link, useParams } from '@/lib/navigation';
import { motion } from 'framer-motion';
import {
  ArrowLeft,
  ArrowRight,
  Tag,
  MessageSquare,
  UserPlus,
  PlusCircle,
  Edit3,
  Paperclip,
  CheckSquare,
  Loader2,
  Lock,
  Search,
  X,
  Activity as ActivityIcon,
} from 'lucide-react';
import { getBoardActivities } from '@/lib/api/tasks';
import { getPublicUser } from '@/lib/api/users';
import { useCurrentUser } from '@/hooks/useCurrentUser';
import { useBoardMembers } from '@/hooks/useBoardData';
import { Pagination } from '../components/ui/Pagination';
import type { TaskActivityResponse } from '@/lib/api/types';

type IconConfig = { icon: ComponentType<{ className?: string }>; color: string; bg: string };
type ActorProfile = { name: string; email?: string; avatar?: string };

// Coarse action categories, used both for the icon and the type filter.
const CATEGORIES = [
  { key: 'created', label: 'Created' },
  { key: 'updated', label: 'Updated' },
  { key: 'moved', label: 'Moved' },
  { key: 'assigned', label: 'Assigned' },
  { key: 'comment', label: 'Comments' },
  { key: 'label', label: 'Labels' },
  { key: 'checklist', label: 'Checklist' },
] as const;

function categoryOf(action: string): string {
  const a = action.toUpperCase();
  if (a.includes('COMMENT')) return 'comment';
  if (a.includes('CREATED')) return 'created';
  if (a.includes('MOVED') || a.includes('REORDER')) return 'moved';
  if (a.includes('ASSIGN')) return 'assigned';
  if (a.includes('LABEL')) return 'label';
  if (a.includes('CHECKLIST')) return 'checklist';
  if (a.includes('UPDATE') || a.includes('EDIT')) return 'updated';
  return 'other';
}

function configForCategory(category: string): IconConfig {
  switch (category) {
    case 'comment':
      return { icon: MessageSquare, color: 'text-amber-600', bg: 'bg-amber-50' };
    case 'created':
      return { icon: PlusCircle, color: 'text-emerald-600', bg: 'bg-emerald-50' };
    case 'moved':
      return { icon: ArrowRight, color: 'text-red-600', bg: 'bg-red-50' };
    case 'assigned':
      return { icon: UserPlus, color: 'text-violet-600', bg: 'bg-violet-50' };
    case 'label':
      return { icon: Tag, color: 'text-sky-600', bg: 'bg-sky-50' };
    case 'checklist':
      return { icon: CheckSquare, color: 'text-emerald-600', bg: 'bg-emerald-50' };
    case 'updated':
      return { icon: Edit3, color: 'text-slate-600', bg: 'bg-slate-100' };
    default:
      return { icon: ActivityIcon, color: 'text-slate-600', bg: 'bg-slate-100' };
  }
}

const PAGE_SIZE = 12;

const humanizeAction = (action: string) => action.toLowerCase().replace(/_/g, ' ');
const avatarUrl = (name: string) =>
  `https://ui-avatars.com/api/?name=${encodeURIComponent(name)}&background=fee2e2&color=b91c1c`;

function formatDay(date: string) {
  const d = new Date(date);
  const today = new Date();
  const yesterday = new Date(today.getTime() - 24 * 60 * 60 * 1000);
  if (d.toDateString() === today.toDateString()) return 'Today';
  if (d.toDateString() === yesterday.toDateString()) return 'Yesterday';
  return d.toLocaleDateString('en-US', { weekday: 'long', month: 'short', day: 'numeric' });
}

export function BoardActivity({ embedded = false }: { embedded?: boolean } = {}) {
  const { id } = useParams();
  const boardId = typeof id === 'string' ? id : '';

  // --- Access control: activity log is admin/owner only ----------------------
  const { user: currentUser } = useCurrentUser();
  const { data: members, isLoading: membersLoading } = useBoardMembers(boardId);
  const myRole = useMemo(
    () => members?.find((m) => m.userId === currentUser?.id)?.role,
    [members, currentUser?.id],
  );
  const isAdmin = myRole === 'OWNER' || myRole === 'ADMIN';
  const resolvingAccess = !currentUser || membersLoading || members === undefined;

  const [items, setItems] = useState<TaskActivityResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [actorProfiles, setActorProfiles] = useState<Record<string, ActorProfile>>({});

  // Filters
  const [actorFilter, setActorFilter] = useState('');
  const [typeFilter, setTypeFilter] = useState('');
  const [search, setSearch] = useState('');
  const [page, setPage] = useState(1);

  useEffect(() => {
    if (!boardId || !isAdmin) return;
    let cancelled = false;
    setLoading(true);
    getBoardActivities(boardId, 0, 200)
      .then(async (page) => {
        if (cancelled) return;
        setItems(page.content);
        setError(null);

        const actorIds = Array.from(new Set(page.content.map((a) => a.actorId).filter(Boolean))) as string[];
        const profiles: Record<string, ActorProfile> = {};
        await Promise.all(
          actorIds.map(async (actorId) => {
            try {
              const u = await getPublicUser(actorId);
              const name = u.displayName || u.fullName || `User ${actorId.slice(0, 6)}`;
              profiles[actorId] = { name, email: u.email || undefined, avatar: u.avatarUrl || avatarUrl(name) };
            } catch {
              /* leave unresolved; falls back to actorName */
            }
          }),
        );
        if (!cancelled) setActorProfiles((prev) => ({ ...prev, ...profiles }));
      })
      .catch((err: Error) => !cancelled && setError(err.message))
      .finally(() => !cancelled && setLoading(false));

    return () => {
      cancelled = true;
    };
  }, [boardId, isAdmin]);

  const nameFor = (entry: TaskActivityResponse) =>
    actorProfiles[entry.actorId]?.name || entry.actorName || entry.actorId || 'Someone';

  // Distinct actors present in the feed, for the "who" filter.
  const actorOptions = useMemo(() => {
    const seen = new Map<string, string>();
    for (const it of items) {
      if (it.actorId && !seen.has(it.actorId)) seen.set(it.actorId, nameFor(it));
    }
    return Array.from(seen, ([actorId, name]) => ({ actorId, name }));
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [items, actorProfiles]);

  const filtered = useMemo(() => {
    const q = search.trim().toLowerCase();
    return items.filter((it) => {
      if (actorFilter && it.actorId !== actorFilter) return false;
      if (typeFilter && categoryOf(it.action) !== typeFilter) return false;
      if (q) {
        const hay = `${nameFor(it)} ${humanizeAction(it.action)}`.toLowerCase();
        if (!hay.includes(q)) return false;
      }
      return true;
    });
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [items, actorFilter, typeFilter, search, actorProfiles]);

  // Reset to the first page whenever the filter set changes.
  useEffect(() => {
    setPage(1);
  }, [actorFilter, typeFilter, search]);

  const pageCount = Math.max(1, Math.ceil(filtered.length / PAGE_SIZE));
  const currentPage = Math.min(page, pageCount);
  const paged = useMemo(
    () => filtered.slice((currentPage - 1) * PAGE_SIZE, currentPage * PAGE_SIZE),
    [filtered, currentPage],
  );

  // Group only the current page's items (already newest-first from the server).
  const grouped = useMemo(() => {
    return paged.reduce((acc, item) => {
      const day = formatDay(item.occurredAt ?? new Date().toISOString());
      (acc[day] ||= []).push(item);
      return acc;
    }, {} as Record<string, TaskActivityResponse[]>);
  }, [paged]);

  const hasFilter = actorFilter !== '' || typeFilter !== '' || search !== '';

  const header = (
    <div className="mb-6">
      {!embedded && (
        <Link
          to={`/boards/${boardId}`}
          className="inline-flex items-center gap-2 text-sm font-medium text-slate-500 hover:text-slate-900 transition-colors mb-4">
          <ArrowLeft className="w-4 h-4" /> Back to board
        </Link>
      )}
      <h1 className="text-2xl font-bold text-slate-900 flex items-center gap-3">
        <ActivityIcon className="w-7 h-7 text-red-600" />
        Activity feed
      </h1>
      <p className="text-slate-500 mt-1 ml-10">Everything that&apos;s happened on this board.</p>
    </div>
  );

  // --- Gates -----------------------------------------------------------------
  if (resolvingAccess) {
    return (
      <div className="max-w-6xl mx-auto p-8">
        {header}
        <div className="flex items-center justify-center gap-2 p-12 text-slate-500">
          <Loader2 className="w-5 h-5 animate-spin" /> Checking access…
        </div>
      </div>
    );
  }

  if (!isAdmin) {
    return (
      <div className="max-w-6xl mx-auto p-8">
        {header}
        <div className="bg-white border border-slate-200 rounded-xl p-12 text-center">
          <div className="w-14 h-14 rounded-full bg-slate-100 flex items-center justify-center mx-auto mb-4">
            <Lock className="w-6 h-6 text-slate-400" />
          </div>
          <h3 className="text-base font-semibold text-slate-800">Admins only</h3>
          <p className="text-sm text-slate-500 mt-1 max-w-sm mx-auto">
            The activity log is visible to board owners and admins. Ask a board admin if you need access.
          </p>
        </div>
      </div>
    );
  }

  return (
    <div className="max-w-6xl mx-auto p-8">
      {header}

      {/* Filter bar */}
      <div className="mb-6 flex flex-wrap items-center gap-2">
        <div className="relative flex-1 min-w-[180px]">
          <Search className="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-slate-400" />
          <input
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            placeholder="Search activity…"
            className="w-full pl-9 pr-3 py-2 text-sm bg-white border border-slate-200 rounded-lg focus:outline-none focus:border-red-400 focus:ring-1 focus:ring-red-200"
          />
        </div>
        <select
          value={actorFilter}
          onChange={(e) => setActorFilter(e.target.value)}
          className="text-sm bg-white border border-slate-200 rounded-lg px-3 py-2 text-slate-700 focus:outline-none focus:border-red-400 focus:ring-1 focus:ring-red-200">
          <option value="">Everyone</option>
          {actorOptions.map((a) => (
            <option key={a.actorId} value={a.actorId}>
              {a.name}
            </option>
          ))}
        </select>
        <select
          value={typeFilter}
          onChange={(e) => setTypeFilter(e.target.value)}
          className="text-sm bg-white border border-slate-200 rounded-lg px-3 py-2 text-slate-700 focus:outline-none focus:border-red-400 focus:ring-1 focus:ring-red-200">
          <option value="">All actions</option>
          {CATEGORIES.map((c) => (
            <option key={c.key} value={c.key}>
              {c.label}
            </option>
          ))}
        </select>
        {hasFilter && (
          <button
            onClick={() => {
              setActorFilter('');
              setTypeFilter('');
              setSearch('');
            }}
            className="inline-flex items-center gap-1 text-xs font-medium text-slate-500 hover:text-red-600 px-2 py-2">
            <X className="w-3.5 h-3.5" /> Clear
          </button>
        )}
      </div>

      {error && (
        <div className="mb-4 rounded-lg border border-rose-200 bg-rose-50 px-4 py-2 text-sm font-medium text-rose-700">
          {error}
        </div>
      )}

      {loading ? (
        <div className="flex items-center justify-center gap-2 p-12 text-slate-500">
          <Loader2 className="w-5 h-5 animate-spin" /> Loading activity…
        </div>
      ) : filtered.length === 0 ? (
        <div className="bg-white border border-slate-200 rounded-xl p-12 text-center text-slate-400">
          {hasFilter ? 'No activity matches these filters.' : 'No activity recorded yet.'}
        </div>
      ) : (
        <div className="space-y-8">
          {Object.entries(grouped).map(([day, entries]) => (
            <div key={day}>
              <div className="sticky top-0 bg-slate-50 py-2 mb-3 z-10 flex items-center justify-between">
                <h3 className="text-xs font-semibold text-slate-500 uppercase tracking-wider">{day}</h3>
                <span className="text-xs text-slate-400">{entries.length}</span>
              </div>
              <div className="bg-white border border-slate-200 rounded-xl shadow-sm overflow-hidden">
                {entries.map((entry, idx) => {
                  const category = categoryOf(entry.action);
                  const config = configForCategory(category);
                  const Icon = config.icon;
                  const profile = actorProfiles[entry.actorId];
                  const name = nameFor(entry);
                  return (
                    <motion.div
                      key={entry.id}
                      initial={{ opacity: 0, x: -10 }}
                      animate={{ opacity: 1, x: 0 }}
                      transition={{ delay: Math.min(idx * 0.03, 0.25) }}
                      className="flex gap-4 p-4 border-b border-slate-100 last:border-b-0 hover:bg-slate-50/50 transition-colors">
                      <div className="relative">
                        <img
                          src={profile?.avatar || avatarUrl(name)}
                          alt={name}
                          className="h-9 w-9 rounded-full object-cover bg-slate-100"
                        />
                        <div className={`absolute -bottom-1 -right-1 ${config.bg} rounded-full p-1 border border-white shadow-sm`}>
                          <Icon className={`w-3 h-3 ${config.color}`} />
                        </div>
                      </div>
                      <div className="flex-1 min-w-0">
                        <p className="text-sm text-slate-800 leading-snug">
                          <span className="font-semibold text-slate-900">{name}</span>{' '}
                          {profile?.email && <span className="text-xs text-slate-500 font-normal">({profile.email})</span>}{' '}
                          <span className="text-slate-600">{humanizeAction(entry.action)}</span>
                        </p>
                        <p className="text-xs text-slate-400 mt-1">
                          {entry.occurredAt
                            ? new Date(entry.occurredAt).toLocaleTimeString('en-US', { hour: 'numeric', minute: '2-digit' })
                            : ''}
                        </p>
                      </div>
                    </motion.div>
                  );
                })}
              </div>
            </div>
          ))}
        </div>
      )}

      {!loading && (
        <Pagination page={currentPage} pageCount={pageCount} total={filtered.length} pageSize={PAGE_SIZE} onChange={setPage} />
      )}
    </div>
  );
}
