import React, { useEffect, useMemo, useState } from 'react';
import { Link } from '@/lib/navigation';
import { motion } from 'framer-motion';
import { ListChecks, Calendar, AlertCircle, Inbox, Loader2, Search, X } from 'lucide-react';
import type { Task, Priority } from '@/types/board';
import { PRIORITIES, PRIORITY_RANK } from '@/types/board';
import { LabelPill } from '../components/ui/LabelPill';
import { DueDatePill } from '../components/ui/DueDatePill';
import { PriorityBadge } from '../components/ui/PriorityBadge';
import { getMyBoards } from '@/lib/api/boards';
import { searchTasks } from '@/lib/api/tasks';
import { useCurrentUser } from '@/hooks/useCurrentUser';
import { currentUserToMember, taskFromApi } from '@/lib/task-mappers';
import type { BoardResponse } from '@/lib/api/types';

type BoardGroup = { board: BoardResponse; tasks: Task[] };
type QuickView = 'all' | 'today' | 'week' | 'overdue' | 'nodate';
type SortKey = 'dueDate' | 'priority' | 'title';

const QUICK_VIEWS: { key: QuickView; label: string }[] = [
  { key: 'all', label: 'All' },
  { key: 'today', label: 'Today' },
  { key: 'week', label: 'This week' },
  { key: 'overdue', label: 'Overdue' },
  { key: 'nodate', label: 'No date' },
];

const startOfDay = (d: Date) => new Date(d.getFullYear(), d.getMonth(), d.getDate());

export function MyTasks() {
  const { user } = useCurrentUser();
  const me = useMemo(() => currentUserToMember(user), [user]);
  const [groups, setGroups] = useState<BoardGroup[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  // Filters
  const [view, setView] = useState<QuickView>('all');
  const [search, setSearch] = useState('');
  const [boardFilter, setBoardFilter] = useState('');
  const [priorityFilter, setPriorityFilter] = useState<'' | Priority>('');
  const [sortKey, setSortKey] = useState<SortKey>('dueDate');

  useEffect(() => {
    if (!user?.id) return;
    let cancelled = false;
    setLoading(true);
    getMyBoards()
      .then(async (boards) => {
        const results = await Promise.all(
          boards
            .filter((b) => !b.archived)
            .map((board) =>
              searchTasks({ boardId: board.id, assigneeId: user.id, size: 100 })
                .then((page) => ({ board, tasks: page.content.map((t) => taskFromApi(t, me)) }))
                .catch(() => ({ board, tasks: [] as Task[] })),
            ),
        );
        if (!cancelled) {
          setGroups(results.filter((g) => g.tasks.length > 0));
          setError(null);
        }
      })
      .catch((err: Error) => {
        if (!cancelled) setError(err.message);
      })
      .finally(() => {
        if (!cancelled) setLoading(false);
      });
    return () => {
      cancelled = true;
    };
  }, [user?.id, me]);

  const allTasks = useMemo(() => groups.flatMap((g) => g.tasks), [groups]);

  // Reference dates, computed once per data change so every predicate agrees.
  const { today, weekEnd } = useMemo(() => {
    const t = startOfDay(new Date());
    const end = new Date(t);
    end.setDate(t.getDate() + 7);
    return { today: t, weekEnd: end };
  }, []);

  const stats = useMemo(() => {
    let overdue = 0;
    let week = 0;
    for (const t of allTasks) {
      if (!t.dueDate) continue;
      const due = new Date(t.dueDate);
      if (due < today) overdue += 1;
      else if (due <= weekEnd) week += 1;
    }
    return { total: allTasks.length, overdue, week };
  }, [allTasks, today, weekEnd]);

  const filteredGroups = useMemo(() => {
    const q = search.trim().toLowerCase();

    const matchesView = (t: Task) => {
      if (view === 'all') return true;
      if (view === 'nodate') return !t.dueDate;
      if (!t.dueDate) return false;
      const due = new Date(t.dueDate);
      if (view === 'overdue') return due < today;
      if (view === 'today') return startOfDay(due).getTime() === today.getTime();
      return due >= today && due <= weekEnd; // week
    };

    const compare = (a: Task, b: Task) => {
      if (sortKey === 'priority') return (PRIORITY_RANK[a.priority] ?? 99) - (PRIORITY_RANK[b.priority] ?? 99);
      if (sortKey === 'title') return (a.title || '').localeCompare(b.title || '');
      // dueDate — undated tasks sink to the bottom.
      if (!a.dueDate && !b.dueDate) return 0;
      if (!a.dueDate) return 1;
      if (!b.dueDate) return -1;
      return new Date(a.dueDate).getTime() - new Date(b.dueDate).getTime();
    };

    return groups
      .filter((g) => !boardFilter || g.board.id === boardFilter)
      .map((g) => ({
        ...g,
        tasks: g.tasks
          .filter((t) => matchesView(t))
          .filter((t) => !priorityFilter || t.priority === priorityFilter)
          .filter((t) => !q || t.title.toLowerCase().includes(q))
          .sort(compare),
      }))
      .filter((g) => g.tasks.length > 0);
  }, [groups, view, search, boardFilter, priorityFilter, sortKey, today, weekEnd]);

  const shownCount = useMemo(() => filteredGroups.reduce((n, g) => n + g.tasks.length, 0), [filteredGroups]);
  const hasFilter = view !== 'all' || search !== '' || boardFilter !== '' || priorityFilter !== '';

  const clearFilters = () => {
    setView('all');
    setSearch('');
    setBoardFilter('');
    setPriorityFilter('');
  };

  return (
    <div className="max-w-5xl mx-auto p-8">
      <div className="mb-6">
        <div className="flex items-center gap-3 mb-1">
          <ListChecks className="w-7 h-7 text-red-600" />
          <h1 className="text-2xl font-bold text-slate-900">My tasks</h1>
        </div>
        <p className="text-slate-500 mt-1 ml-10 text-sm">Everything assigned to you across your boards.</p>
      </div>

      {error && (
        <div className="mb-4 rounded-lg border border-rose-200 bg-rose-50 px-4 py-2 text-sm font-medium text-rose-700">{error}</div>
      )}

      {/* Stats */}
      <div className="grid grid-cols-1 sm:grid-cols-3 gap-4 mb-6">
        <StatTile icon={Inbox} tone="red" value={stats.total} label="Assigned to me" />
        <StatTile icon={Calendar} tone="amber" value={stats.week} label="Due this week" />
        <StatTile icon={AlertCircle} tone="rose" value={stats.overdue} label="Overdue" />
      </div>

      {/* Quick views */}
      <div className="flex items-center gap-1 bg-slate-100 p-1 rounded-lg w-fit mb-3">
        {QUICK_VIEWS.map((v) => (
          <button
            key={v.key}
            onClick={() => setView(v.key)}
            className={`px-3 py-1.5 text-sm font-medium rounded-md transition-colors ${
              view === v.key ? 'bg-white text-slate-900 shadow-sm' : 'text-slate-500 hover:text-slate-700'
            }`}>
            {v.label}
          </button>
        ))}
      </div>

      {/* Filters */}
      <div className="flex flex-wrap items-center gap-2 mb-5">
        <div className="relative flex-1 min-w-[200px]">
          <Search className="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-slate-400" />
          <input
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            placeholder="Search tasks…"
            className="w-full pl-9 pr-3 py-2 text-sm bg-white border border-slate-200 rounded-lg focus:outline-none focus:border-red-400 focus:ring-1 focus:ring-red-200"
          />
        </div>
        <select
          value={boardFilter}
          onChange={(e) => setBoardFilter(e.target.value)}
          className="text-sm bg-white border border-slate-200 rounded-lg px-3 py-2 text-slate-700 focus:outline-none focus:border-red-400 focus:ring-1 focus:ring-red-200">
          <option value="">All boards</option>
          {groups.map((g) => (
            <option key={g.board.id} value={g.board.id}>
              {g.board.title}
            </option>
          ))}
        </select>
        <select
          value={priorityFilter}
          onChange={(e) => setPriorityFilter(e.target.value as '' | Priority)}
          className="text-sm bg-white border border-slate-200 rounded-lg px-3 py-2 text-slate-700 focus:outline-none focus:border-red-400 focus:ring-1 focus:ring-red-200">
          <option value="">All priorities</option>
          {PRIORITIES.map((p) => (
            <option key={p} value={p}>
              {p}
            </option>
          ))}
        </select>
        <select
          value={sortKey}
          onChange={(e) => setSortKey(e.target.value as SortKey)}
          className="text-sm bg-white border border-slate-200 rounded-lg px-3 py-2 text-slate-700 focus:outline-none focus:border-red-400 focus:ring-1 focus:ring-red-200">
          <option value="dueDate">Sort: due date</option>
          <option value="priority">Sort: priority</option>
          <option value="title">Sort: title</option>
        </select>
        {hasFilter && (
          <button onClick={clearFilters} className="inline-flex items-center gap-1 text-xs font-medium text-slate-500 hover:text-red-600 px-2 py-2">
            <X className="w-3.5 h-3.5" /> Clear
          </button>
        )}
      </div>

      {!loading && allTasks.length > 0 && (
        <p className="text-xs text-slate-500 mb-3 tabular-nums">
          Showing {shownCount} of {allTasks.length} {allTasks.length === 1 ? 'task' : 'tasks'}
        </p>
      )}

      {loading ? (
        <div className="flex items-center justify-center gap-2 p-12 text-slate-500">
          <Loader2 className="w-5 h-5 animate-spin" /> Loading your tasks…
        </div>
      ) : filteredGroups.length === 0 ? (
        <div className="bg-white border border-slate-200 rounded-xl p-12 text-center">
          <Inbox className="w-12 h-12 text-slate-300 mx-auto mb-3" />
          <h3 className="font-semibold text-slate-900">{allTasks.length === 0 ? 'All clear!' : 'No matches'}</h3>
          <p className="text-sm text-slate-500 mt-1">
            {allTasks.length === 0 ? 'Nothing is assigned to you right now.' : 'No tasks match these filters.'}
          </p>
          {hasFilter && allTasks.length > 0 && (
            <button onClick={clearFilters} className="mt-4 text-sm font-medium text-red-600 hover:text-red-700">
              Clear filters
            </button>
          )}
        </div>
      ) : (
        filteredGroups.map((group) => (
          <div key={group.board.id} className="mb-6">
            <div className="flex items-center gap-2 mb-3 px-2">
              <div className="w-2 h-2 rounded-full bg-red-400" />
              <Link to={`/boards/${group.board.id}`} className="font-semibold text-slate-700 text-sm hover:text-red-600 transition-colors">
                {group.board.title}
              </Link>
              <span className="text-xs text-slate-400 font-medium tabular-nums">{group.tasks.length}</span>
            </div>
            <div className="bg-white border border-slate-200 rounded-xl shadow-sm overflow-hidden divide-y divide-slate-100">
              {group.tasks.map((task, i) => (
                <motion.div
                  key={task.id}
                  initial={{ opacity: 0, y: 5 }}
                  animate={{ opacity: 1, y: 0 }}
                  transition={{ delay: Math.min(i * 0.03, 0.25) }}>
                  <Link
                    to={`/tasks/${task.id}?from=my-tasks`}
                    className="flex items-center gap-3 px-4 py-3 hover:bg-slate-50 transition-colors group">
                    <PriorityBadge priority={task.priority} />
                    <div className="flex-1 min-w-0">
                      <div className="text-sm font-medium text-slate-900 truncate group-hover:text-red-600 transition-colors">
                        {task.title}
                      </div>
                      {task.labels.length > 0 && (
                        <div className="flex gap-1 mt-1">
                          {task.labels.slice(0, 3).map((l) => (
                            <LabelPill key={l.id} label={l} />
                          ))}
                        </div>
                      )}
                    </div>
                    {task.blockedReason && (
                      <span className="text-[10px] uppercase font-bold tracking-wider bg-rose-100 text-rose-700 px-1.5 py-0.5 rounded flex-shrink-0">
                        Blocked
                      </span>
                    )}
                    {task.dueDate && <DueDatePill date={task.dueDate} />}
                  </Link>
                </motion.div>
              ))}
            </div>
          </div>
        ))
      )}
    </div>
  );
}

const TONES: Record<string, { fg: string; bg: string }> = {
  red: { fg: 'text-red-600', bg: 'bg-red-50' },
  amber: { fg: 'text-amber-600', bg: 'bg-amber-50' },
  rose: { fg: 'text-rose-600', bg: 'bg-rose-50' },
};

function StatTile({
  icon: Icon,
  tone,
  value,
  label,
}: {
  icon: React.ComponentType<{ className?: string }>;
  tone: keyof typeof TONES;
  value: number;
  label: string;
}) {
  const t = TONES[tone];
  return (
    <div className="bg-white border border-slate-200 rounded-xl p-4 shadow-sm">
      <div className="flex items-center gap-3">
        <div className={`p-2 rounded-lg ${t.bg} ${t.fg}`}>
          <Icon className="w-5 h-5" />
        </div>
        <div>
          <div className="text-2xl font-bold text-slate-900 tabular-nums leading-none">{value}</div>
          <div className="text-xs text-slate-500 font-medium mt-1">{label}</div>
        </div>
      </div>
    </div>
  );
}
