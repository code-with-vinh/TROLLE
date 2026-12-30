import React, { useEffect, useMemo, useState } from 'react';
import { Link, useParams } from '@/lib/navigation';
import { ArrowLeft, BarChart3, Loader2, CheckCircle2, Clock, AlertTriangle, Ban, Layers } from 'lucide-react';
import {
  ResponsiveContainer,
  AreaChart,
  Area,
  BarChart,
  Bar,
  PieChart,
  Pie,
  Cell,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
} from 'recharts';
import { getBoardAnalytics } from '@/lib/api/tasks';
import { useBoardTasks, useBoardColumns } from '@/hooks/useBoardData';
import { useCurrentUser } from '@/hooks/useCurrentUser';
import { useBoardMemberProfiles } from '@/hooks/useBoardMemberProfiles';
import { currentUserToMember } from '@/lib/task-mappers';
import type { BoardAnalyticsResponse } from '@/lib/api/types';

// Magnitude data → one indigo hue. Status → reserved tones. Priority → its own ramp.
const C = { data: '#6366f1', grid: '#eef2f6', axis: '#94a3b8' };
const PRIORITY_COLOR: Record<string, string> = {
  Urgent: '#ef4444',
  High: '#f97316',
  Medium: '#3b82f6',
  Low: '#94a3b8',
};
const titleCase = (s: string) => s.charAt(0) + s.slice(1).toLowerCase();

export function BoardInsights({ embedded = false }: { embedded?: boolean } = {}) {
  const { id } = useParams();
  const boardId = typeof id === 'string' ? id : Array.isArray(id) ? id[0] : '';

  const [data, setData] = useState<BoardAnalyticsResponse | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const { data: apiTasks } = useBoardTasks(boardId);
  const { data: apiColumns } = useBoardColumns(boardId);
  const { user: currentUser } = useCurrentUser();
  const currentMember = useMemo(() => currentUserToMember(currentUser), [currentUser]);
  const boardMembers = useBoardMemberProfiles(boardId, currentMember);

  useEffect(() => {
    if (!boardId) return;
    let cancelled = false;
    setLoading(true);
    getBoardAnalytics(boardId)
      .then((d) => !cancelled && (setData(d), setError(null)))
      .catch((err: Error) => !cancelled && setError(err.message))
      .finally(() => !cancelled && setLoading(false));
    return () => {
      cancelled = true;
    };
  }, [boardId]);

  // --- Derived, board-wide metrics ------------------------------------------
  const doneColumnIds = useMemo(
    () => new Set((apiColumns ?? []).filter((c) => c.isDoneColumn).map((c) => c.id)),
    [apiColumns],
  );
  const completed = useMemo(
    () => (apiTasks ?? []).filter((t) => doneColumnIds.has(t.columnId)).length,
    [apiTasks, doneColumnIds],
  );
  const total = data?.totalTasks ?? apiTasks?.length ?? 0;
  const inProgress = Math.max(0, total - completed);
  const completionRate = total > 0 ? Math.round((completed / total) * 100) : 0;

  const throughput = useMemo(
    () => (data?.throughput ?? []).map((d) => ({ date: d.date.slice(5), tasks: d.count })),
    [data],
  );

  const priority = useMemo(() => {
    const order = ['URGENT', 'HIGH', 'MEDIUM', 'LOW'];
    return (data?.priorityDistribution ?? [])
      .slice()
      .sort((a, b) => order.indexOf(a.key) - order.indexOf(b.key))
      .map((p) => ({ name: titleCase(p.key), count: p.count, color: PRIORITY_COLOR[titleCase(p.key)] ?? C.data }));
  }, [data]);
  const priorityTotal = priority.reduce((s, p) => s + p.count, 0);

  const byColumn = useMemo(() => {
    if (!apiColumns || !apiTasks) return [];
    return apiColumns.map((c) => ({
      name: c.title,
      count: apiTasks.filter((t) => t.columnId === c.id).length,
    }));
  }, [apiColumns, apiTasks]);

  const byAssignee = useMemo(() => {
    if (!apiTasks) return [];
    const counts = new Map<string, number>();
    for (const t of apiTasks) counts.set(t.assigneeId ?? '__none__', (counts.get(t.assigneeId ?? '__none__') ?? 0) + 1);
    const nameOf = (uid: string) =>
      uid === '__none__' ? 'Unassigned' : boardMembers.find((m) => m.id === uid)?.name ?? `User ${uid.slice(0, 6)}`;
    return Array.from(counts, ([uid, count]) => ({ name: nameOf(uid), count, none: uid === '__none__' }))
      .sort((a, b) => b.count - a.count)
      .slice(0, 8);
  }, [apiTasks, boardMembers]);

  const tooltipStyle = { borderRadius: 10, border: '1px solid #e2e8f0', boxShadow: '0 4px 12px rgba(0,0,0,0.06)', fontSize: 12 };

  return (
    <div className="max-w-7xl mx-auto p-8">
      <div className="mb-6">
        {!embedded && (
          <Link
            to={`/boards/${boardId}`}
            className="inline-flex items-center gap-2 text-sm font-medium text-slate-500 hover:text-slate-900 transition-colors mb-4">
            <ArrowLeft className="w-4 h-4" /> Back to board
          </Link>
        )}
        <h1 className="text-2xl font-bold text-slate-900 flex items-center gap-3">
          <BarChart3 className="w-7 h-7 text-red-600" />
          Insights
        </h1>
        <p className="text-slate-500 mt-1 ml-10">Throughput, workload, and task distribution for this board.</p>
      </div>

      {loading ? (
        <div className="flex items-center justify-center gap-2 p-16 text-slate-500">
          <Loader2 className="w-5 h-5 animate-spin" /> Loading insights…
        </div>
      ) : error || !data ? (
        <div className="bg-white border border-slate-200 rounded-xl p-10 text-center text-sm text-rose-600">
          {error || 'No analytics available.'}
        </div>
      ) : (
        <div className="space-y-6">
          {/* KPIs */}
          <div className="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-5 gap-4">
            <StatTile icon={Layers} tone="slate" label="Total tasks" value={total} />
            <StatTile
              icon={CheckCircle2}
              tone="emerald"
              label="Completed"
              value={completed}
              hint={`${completionRate}% of all tasks`}
              progress={completionRate}
            />
            <StatTile icon={Clock} tone="indigo" label="In progress" value={inProgress} />
            <StatTile icon={AlertTriangle} tone="amber" label="Overdue" value={data.overdueTasks} />
            <StatTile icon={Ban} tone="rose" label="Blocked" value={data.blockedTasks} />
          </div>

          {/* Throughput */}
          <Card title="Tasks created" subtitle="Last 14 days">
            {throughput.length === 0 ? (
              <Empty>No tasks created in this window.</Empty>
            ) : (
              <div className="h-64">
                <ResponsiveContainer width="100%" height="100%">
                  <AreaChart data={throughput} margin={{ top: 8, right: 8, left: -18, bottom: 0 }}>
                    <defs>
                      <linearGradient id="tp" x1="0" y1="0" x2="0" y2="1">
                        <stop offset="0%" stopColor={C.data} stopOpacity={0.28} />
                        <stop offset="100%" stopColor={C.data} stopOpacity={0} />
                      </linearGradient>
                    </defs>
                    <CartesianGrid strokeDasharray="3 3" vertical={false} stroke={C.grid} />
                    <XAxis dataKey="date" axisLine={false} tickLine={false} tick={{ fontSize: 12, fill: C.axis }} dy={8} />
                    <YAxis axisLine={false} tickLine={false} tick={{ fontSize: 12, fill: C.axis }} allowDecimals={false} width={40} />
                    <Tooltip contentStyle={tooltipStyle} cursor={{ stroke: C.data, strokeOpacity: 0.3 }} />
                    <Area type="monotone" dataKey="tasks" stroke={C.data} strokeWidth={2.5} fill="url(#tp)" dot={false} activeDot={{ r: 5 }} />
                  </AreaChart>
                </ResponsiveContainer>
              </div>
            )}
          </Card>

          <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
            {/* Priority — donut + legend */}
            <Card title="Tasks by priority">
              {priorityTotal === 0 ? (
                <Empty>No tasks yet.</Empty>
              ) : (
                <div className="flex items-center gap-6">
                  <div className="relative h-48 w-48 flex-shrink-0">
                    <ResponsiveContainer width="100%" height="100%">
                      <PieChart>
                        <Pie data={priority} dataKey="count" nameKey="name" innerRadius={55} outerRadius={80} paddingAngle={2} stroke="none">
                          {priority.map((p) => (
                            <Cell key={p.name} fill={p.color} />
                          ))}
                        </Pie>
                        <Tooltip contentStyle={tooltipStyle} />
                      </PieChart>
                    </ResponsiveContainer>
                    <div className="absolute inset-0 flex flex-col items-center justify-center pointer-events-none">
                      <span className="text-2xl font-bold text-slate-900 tabular-nums">{priorityTotal}</span>
                      <span className="text-xs text-slate-500">tasks</span>
                    </div>
                  </div>
                  <ul className="flex-1 space-y-2">
                    {priority.map((p) => (
                      <li key={p.name} className="flex items-center gap-2 text-sm">
                        <span className="w-2.5 h-2.5 rounded-full flex-shrink-0" style={{ background: p.color }} />
                        <span className="text-slate-700">{p.name}</span>
                        <span className="ml-auto font-semibold text-slate-900 tabular-nums">{p.count}</span>
                        <span className="text-xs text-slate-400 w-10 text-right tabular-nums">
                          {priorityTotal > 0 ? Math.round((p.count / priorityTotal) * 100) : 0}%
                        </span>
                      </li>
                    ))}
                  </ul>
                </div>
              )}
            </Card>

            {/* Tasks by list */}
            <Card title="Tasks by list">
              {byColumn.length === 0 || byColumn.every((c) => c.count === 0) ? (
                <Empty>No lists yet.</Empty>
              ) : (
                <div style={{ height: Math.max(160, byColumn.length * 44) }}>
                  <ResponsiveContainer width="100%" height="100%">
                    <BarChart data={byColumn} layout="vertical" margin={{ top: 4, right: 16, left: 8, bottom: 4 }}>
                      <CartesianGrid strokeDasharray="3 3" horizontal={false} stroke={C.grid} />
                      <XAxis type="number" axisLine={false} tickLine={false} tick={{ fontSize: 12, fill: C.axis }} allowDecimals={false} />
                      <YAxis
                        type="category"
                        dataKey="name"
                        axisLine={false}
                        tickLine={false}
                        width={110}
                        tick={{ fontSize: 12, fill: '#475569' }}
                      />
                      <Tooltip contentStyle={tooltipStyle} cursor={{ fill: '#f8fafc' }} />
                      <Bar dataKey="count" fill={C.data} radius={[0, 4, 4, 0]} maxBarSize={22} />
                    </BarChart>
                  </ResponsiveContainer>
                </div>
              )}
            </Card>
          </div>

          {/* Workload by assignee */}
          <Card title="Workload by assignee" subtitle="Top 8 by task count">
            {byAssignee.length === 0 ? (
              <Empty>No tasks assigned yet.</Empty>
            ) : (
              <div style={{ height: Math.max(160, byAssignee.length * 40) }}>
                <ResponsiveContainer width="100%" height="100%">
                  <BarChart data={byAssignee} layout="vertical" margin={{ top: 4, right: 16, left: 8, bottom: 4 }}>
                    <CartesianGrid strokeDasharray="3 3" horizontal={false} stroke={C.grid} />
                    <XAxis type="number" axisLine={false} tickLine={false} tick={{ fontSize: 12, fill: C.axis }} allowDecimals={false} />
                    <YAxis type="category" dataKey="name" axisLine={false} tickLine={false} width={130} tick={{ fontSize: 12, fill: '#475569' }} />
                    <Tooltip contentStyle={tooltipStyle} cursor={{ fill: '#f8fafc' }} />
                    <Bar dataKey="count" radius={[0, 4, 4, 0]} maxBarSize={20}>
                      {byAssignee.map((a) => (
                        <Cell key={a.name} fill={a.none ? '#cbd5e1' : C.data} />
                      ))}
                    </Bar>
                  </BarChart>
                </ResponsiveContainer>
              </div>
            )}
          </Card>
        </div>
      )}
    </div>
  );
}

function Card({ title, subtitle, children }: { title: string; subtitle?: string; children: React.ReactNode }) {
  return (
    <div className="bg-white border border-slate-200 rounded-xl p-6 shadow-sm">
      <div className="mb-5">
        <h3 className="text-base font-semibold text-slate-900">{title}</h3>
        {subtitle && <p className="text-xs text-slate-400 mt-0.5">{subtitle}</p>}
      </div>
      {children}
    </div>
  );
}

function Empty({ children }: { children: React.ReactNode }) {
  return <div className="h-40 flex items-center justify-center text-sm text-slate-400">{children}</div>;
}

const TONES: Record<string, { fg: string; bg: string }> = {
  slate: { fg: 'text-slate-600', bg: 'bg-slate-100' },
  emerald: { fg: 'text-emerald-600', bg: 'bg-emerald-50' },
  indigo: { fg: 'text-indigo-600', bg: 'bg-indigo-50' },
  amber: { fg: 'text-amber-600', bg: 'bg-amber-50' },
  rose: { fg: 'text-rose-600', bg: 'bg-rose-50' },
};

function StatTile({
  icon: Icon,
  tone,
  label,
  value,
  hint,
  progress,
}: {
  icon: React.ComponentType<{ className?: string }>;
  tone: keyof typeof TONES;
  label: string;
  value: number;
  hint?: string;
  progress?: number;
}) {
  const t = TONES[tone];
  return (
    <div className="bg-white border border-slate-200 rounded-xl p-5 shadow-sm">
      <div className="flex items-center justify-between mb-3">
        <span className="text-sm font-medium text-slate-500">{label}</span>
        <span className={`w-8 h-8 rounded-lg flex items-center justify-center ${t.bg}`}>
          <Icon className={`w-4 h-4 ${t.fg}`} />
        </span>
      </div>
      <div className="text-3xl font-bold text-slate-900 tabular-nums leading-none">{value}</div>
      {hint && <div className="text-xs text-slate-400 mt-1.5">{hint}</div>}
      {progress !== undefined && (
        <div className="mt-3 h-1.5 w-full rounded-full bg-slate-100 overflow-hidden">
          <div className="h-full rounded-full bg-emerald-500 transition-all" style={{ width: `${Math.min(100, progress)}%` }} />
        </div>
      )}
    </div>
  );
}
