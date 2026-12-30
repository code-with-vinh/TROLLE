import React, { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import { useQueryClient } from '@tanstack/react-query';
import { Link, useParams } from '@/lib/navigation';
import {
  ChevronLeft,
  ChevronRight,
  ArrowLeft,
  Calendar as CalendarIcon,
  Plus,
  X,
  Loader2,
  AlertTriangle,
} from 'lucide-react';
import { useBoardTasks, useBoardColumns, boardKeys } from '@/hooks/useBoardData';
import { useCurrentUser } from '@/hooks/useCurrentUser';
import { useBoardMemberProfiles } from '@/hooks/useBoardMemberProfiles';
import { currentUserToMember, taskFromApi, priorityToApi } from '@/lib/task-mappers';
import { createTask, updateTask, deleteTask } from '@/lib/api/tasks';
import type { Task, Column, Priority } from '@/types/board';
import { PRIORITIES } from '@/types/board';
import { TaskDetailPanel } from '../components/TaskDetailPanel';
import { MemberAvatar } from '../components/ui/MemberAvatar';

const WEEKDAYS = ['Sun', 'Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat'];
const MAX_VISIBLE_PER_DAY = 3;

// Priority accent used for the chip's left bar + dot. Mirrors PriorityBadge colours.
const PRIORITY_ACCENT: Record<Priority, { bar: string; dot: string }> = {
  Urgent: { bar: 'border-l-red-500', dot: 'bg-red-500' },
  High: { bar: 'border-l-orange-500', dot: 'bg-orange-500' },
  Medium: { bar: 'border-l-blue-500', dot: 'bg-blue-500' },
  Low: { bar: 'border-l-slate-400', dot: 'bg-slate-400' },
};

// Local calendar-day key (avoids the UTC off-by-one that toISOString().slice(0,10) causes).
const dayKey = (d: Date) =>
  `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;

// Start-of-day in local time, serialised as ISO for the API.
const toDueIso = (d: Date) => new Date(d.getFullYear(), d.getMonth(), d.getDate(), 0, 0, 0).toISOString();

const isSameDay = (a: Date, b: Date) => dayKey(a) === dayKey(b);

const DRAG_KEY = 'caltaskid';

export function BoardCalendar({ embedded = false }: { embedded?: boolean } = {}) {
  const { id } = useParams();
  const boardId = typeof id === 'string' ? id : '';
  const queryClient = useQueryClient();

  const { user: currentUser } = useCurrentUser();
  const currentMember = useMemo(() => currentUserToMember(currentUser), [currentUser]);
  const boardMembers = useBoardMemberProfiles(boardId, currentMember);

  const { data: apiTasks, isLoading } = useBoardTasks(boardId);
  const { data: apiColumns } = useBoardColumns(boardId);

  const columns = useMemo<Column[]>(
    () =>
      (apiColumns ?? []).map((c) => ({
        id: c.id,
        title: c.title,
        wipLimit: c.wipLimit ?? undefined,
        isDone: c.isDoneColumn,
      })),
    [apiColumns],
  );
  const doneColumnIds = useMemo(
    () => new Set(columns.filter((c) => c.isDone).map((c) => c.id)),
    [columns],
  );

  // Local copy so reschedule/create feel instant; the query stays the source of truth.
  const [tasks, setTasks] = useState<Task[]>([]);
  useEffect(() => {
    if (apiTasks) setTasks(apiTasks.map((t) => taskFromApi(t, currentMember, [], [], boardMembers)));
  }, [apiTasks, currentMember, boardMembers]);

  const [viewDate, setViewDate] = useState(new Date());
  const [selectedTask, setSelectedTask] = useState<Task | null>(null);
  const [dragOverKey, setDragOverKey] = useState<string | null>(null);
  const [quickAdd, setQuickAdd] = useState<{ key: string; date: Date } | null>(null);
  const [quickAddText, setQuickAddText] = useState('');
  const [dayModal, setDayModal] = useState<Date | null>(null);
  const [error, setError] = useState<string | null>(null);
  const quickAddRef = useRef<HTMLInputElement>(null);

  useEffect(() => {
    if (quickAdd) quickAddRef.current?.focus();
  }, [quickAdd]);

  const year = viewDate.getFullYear();
  const month = viewDate.getMonth();
  const today = new Date();

  // Build the 6-row grid (Sunday start).
  const cells = useMemo(() => {
    const firstDay = new Date(year, month, 1);
    const startOffset = firstDay.getDay();
    const daysInMonth = new Date(year, month + 1, 0).getDate();
    const total = Math.ceil((startOffset + daysInMonth) / 7) * 7;
    return Array.from({ length: total }, (_, i) => {
      const dayNum = i - startOffset + 1;
      return dayNum >= 1 && dayNum <= daysInMonth ? new Date(year, month, dayNum) : null;
    });
  }, [year, month]);

  // Group scheduled tasks by local day once — O(n) instead of filtering per cell.
  const tasksByDay = useMemo(() => {
    const map = new Map<string, Task[]>();
    for (const t of tasks) {
      if (!t.dueDate) continue;
      const d = new Date(t.dueDate);
      if (Number.isNaN(d.getTime())) continue;
      const key = dayKey(d);
      const bucket = map.get(key);
      if (bucket) bucket.push(t);
      else map.set(key, [t]);
    }
    return map;
  }, [tasks]);

  const scheduledThisMonth = useMemo(
    () => tasks.filter((t) => t.dueDate && new Date(t.dueDate).getMonth() === month && new Date(t.dueDate).getFullYear() === year).length,
    [tasks, month, year],
  );

  const isDone = useCallback((t: Task) => doneColumnIds.has(t.columnId), [doneColumnIds]);
  const isOverdue = useCallback(
    (t: Task) => !!t.dueDate && !isDone(t) && new Date(t.dueDate) < new Date(today.getFullYear(), today.getMonth(), today.getDate()),
    [isDone, today],
  );

  const invalidateTasks = useCallback(
    () => queryClient.invalidateQueries({ queryKey: boardKeys.tasks(boardId) }),
    [queryClient, boardId],
  );

  // --- Reschedule via drag-and-drop -----------------------------------------
  const rescheduleTask = useCallback(
    async (taskId: string, date: Date) => {
      const moving = tasks.find((t) => t.id === taskId);
      if (!moving || (moving.dueDate && isSameDay(new Date(moving.dueDate), date))) return;
      const iso = toDueIso(date);
      const snapshot = tasks;
      setTasks((prev) => prev.map((t) => (t.id === taskId ? { ...t, dueDate: iso } : t)));
      setError(null);
      try {
        await updateTask(taskId, { dueDate: iso });
        invalidateTasks();
      } catch (err) {
        setTasks(snapshot);
        setError(err instanceof Error ? err.message : 'Unable to reschedule task.');
      }
    },
    [tasks, invalidateTasks],
  );

  // --- Quick create on a day ------------------------------------------------
  const quickCreate = useCallback(
    async (date: Date, rawTitle: string) => {
      const title = rawTitle.trim();
      const column = columns[0];
      if (!title || !column) return;
      setQuickAddText('');
      setError(null);
      try {
        const created = await createTask({ boardId, columnId: column.id, title, dueDate: toDueIso(date) });
        setTasks((prev) => [...prev, taskFromApi(created, currentMember, [], [], boardMembers)]);
        invalidateTasks();
      } catch (err) {
        setError(err instanceof Error ? err.message : 'Unable to create task.');
      }
    },
    [columns, boardId, currentMember, boardMembers, invalidateTasks],
  );

  // --- TaskDetailPanel wiring ------------------------------------------------
  const handleUpdateTask = useCallback(
    async (taskId: string, changes: Partial<Task>) => {
      const updated = await updateTask(taskId, {
        title: changes.title,
        description: changes.description,
        priority: changes.priority ? priorityToApi(changes.priority) : undefined,
        dueDate: changes.dueDate,
        blocked: changes.blockedReason !== undefined ? Boolean(changes.blockedReason) : undefined,
        blockedReason: changes.blockedReason,
      });
      const mapped = taskFromApi(updated, currentMember, changes.comments, changes.checklist, boardMembers);
      setTasks((prev) => prev.map((t) => (t.id === taskId ? { ...t, ...mapped } : t)));
      setSelectedTask((cur) => (cur?.id === taskId ? { ...cur, ...mapped } : cur));
      invalidateTasks();
      return mapped;
    },
    [currentMember, boardMembers, invalidateTasks],
  );

  const handleDeleteTask = useCallback(
    async (taskId: string) => {
      await deleteTask(taskId);
      setTasks((prev) => prev.filter((t) => t.id !== taskId));
      setSelectedTask(null);
      invalidateTasks();
    },
    [invalidateTasks],
  );

  const handleSnapshotChange = useCallback((taskId: string, changes: Partial<Task>) => {
    setTasks((prev) => prev.map((t) => (t.id === taskId ? { ...t, ...changes } : t)));
    setSelectedTask((cur) => (cur?.id === taskId ? { ...cur, ...changes } : cur));
  }, []);

  const monthLabel = viewDate.toLocaleDateString('en-US', { month: 'long', year: 'numeric' });

  return (
    <div className="max-w-7xl mx-auto p-6 h-full flex flex-col">
      <div className="mb-4">
        {!embedded && (
          <Link
            to={`/boards/${id}`}
            className="inline-flex items-center gap-2 text-sm font-medium text-slate-500 hover:text-slate-900 transition-colors mb-3">
            <ArrowLeft className="w-4 h-4" /> Back to board
          </Link>
        )}
        <div className="flex items-center justify-between flex-wrap gap-3">
          <div className="flex items-center gap-3">
            <div className="p-2 bg-red-50 rounded-lg">
              <CalendarIcon className="w-6 h-6 text-red-600" />
            </div>
            <div>
              <h1 className="text-2xl font-bold text-slate-900 leading-tight">Calendar</h1>
              <p className="text-xs text-slate-500">
                {scheduledThisMonth} {scheduledThisMonth === 1 ? 'task' : 'tasks'} scheduled in {monthLabel}
              </p>
            </div>
          </div>
          <div className="flex items-center gap-3">
            <div className="flex items-center bg-white border border-slate-200 rounded-lg shadow-sm">
              <button
                onClick={() => setViewDate(new Date(year, month - 1, 1))}
                aria-label="Previous month"
                className="p-2 text-slate-500 hover:bg-slate-50 rounded-l-lg transition-colors">
                <ChevronLeft className="w-4 h-4" />
              </button>
              <span className="px-3 text-sm font-semibold text-slate-900 w-36 text-center">{monthLabel}</span>
              <button
                onClick={() => setViewDate(new Date(year, month + 1, 1))}
                aria-label="Next month"
                className="p-2 text-slate-500 hover:bg-slate-50 rounded-r-lg transition-colors">
                <ChevronRight className="w-4 h-4" />
              </button>
            </div>
            <button
              onClick={() => setViewDate(new Date())}
              className="text-sm font-medium text-slate-600 bg-white border border-slate-200 hover:bg-slate-50 px-3 py-2 rounded-lg shadow-sm transition-colors">
              Today
            </button>
          </div>
        </div>
      </div>

      {error && (
        <div className="mb-3 flex items-center gap-2 rounded-lg border border-amber-200 bg-amber-50 px-4 py-2 text-sm font-medium text-amber-800">
          <AlertTriangle className="w-4 h-4 flex-shrink-0" />
          {error}
        </div>
      )}

      {/* Calendar grid */}
      <div className="flex-1 bg-white border border-slate-200 rounded-xl shadow-sm overflow-hidden flex flex-col min-h-0">
        <div className="grid grid-cols-7 border-b border-slate-200 bg-slate-50">
          {WEEKDAYS.map((d, i) => (
            <div
              key={d}
              className={`px-3 py-2 text-xs font-semibold uppercase tracking-wider text-center ${i === 0 || i === 6 ? 'text-slate-400' : 'text-slate-500'}`}>
              {d}
            </div>
          ))}
        </div>

        {isLoading ? (
          <div className="flex-1 flex items-center justify-center text-slate-500 py-12">
            <Loader2 className="w-6 h-6 animate-spin mr-2" /> Loading tasks…
          </div>
        ) : (
          <div className="flex-1 grid grid-cols-7 auto-rows-fr overflow-y-auto">
            {cells.map((date, i) => {
              if (!date) {
                return <div key={i} className="border-r border-b border-slate-100 bg-slate-50/40" />;
              }
              const key = dayKey(date);
              const dayTasks = tasksByDay.get(key) ?? [];
              const visible = dayTasks.slice(0, MAX_VISIBLE_PER_DAY);
              const overflow = dayTasks.length - visible.length;
              const isTodayCell = isSameDay(date, today);
              const isWeekend = date.getDay() === 0 || date.getDay() === 6;
              const isDropping = dragOverKey === key;
              const composing = quickAdd?.key === key;

              return (
                <div
                  key={i}
                  onDragOver={(e) => {
                    e.preventDefault();
                    setDragOverKey(key);
                  }}
                  onDragLeave={() => setDragOverKey((k) => (k === key ? null : k))}
                  onDrop={(e) => {
                    e.preventDefault();
                    setDragOverKey(null);
                    const taskId = e.dataTransfer.getData(DRAG_KEY);
                    if (taskId) rescheduleTask(taskId, date);
                  }}
                  className={`border-r border-b border-slate-100 p-1.5 flex flex-col gap-1 min-h-[112px] transition-colors group relative ${
                    isDropping ? 'bg-red-50 ring-1 ring-inset ring-red-300' : isWeekend ? 'bg-slate-50/40 hover:bg-slate-50' : 'hover:bg-slate-50/60'
                  }`}>
                  <div className="flex items-center justify-between">
                    <span
                      className={`text-xs font-semibold flex items-center justify-center ${
                        isTodayCell ? 'bg-red-600 text-white w-6 h-6 rounded-full' : 'text-slate-600 px-1'
                      }`}>
                      {date.getDate()}
                    </span>
                    <button
                      onClick={() => {
                        setQuickAdd({ key, date });
                        setQuickAddText('');
                      }}
                      aria-label="Add task"
                      title="Add a task on this day"
                      className="opacity-0 group-hover:opacity-100 focus:opacity-100 transition-opacity p-0.5 text-slate-400 hover:text-red-600 hover:bg-red-50 rounded">
                      <Plus className="w-3.5 h-3.5" />
                    </button>
                  </div>

                  <div className="flex flex-col gap-1">
                    {visible.map((task) => (
                      <TaskChip
                        key={task.id}
                        task={task}
                        done={isDone(task)}
                        overdue={isOverdue(task)}
                        onOpen={() => setSelectedTask(task)}
                      />
                    ))}
                    {overflow > 0 && (
                      <button
                        onClick={() => setDayModal(date)}
                        className="text-[11px] font-semibold text-slate-500 hover:text-red-600 text-left px-1.5 py-0.5 rounded hover:bg-slate-100 transition-colors">
                        +{overflow} more
                      </button>
                    )}
                  </div>

                  {composing && (
                    <input
                      ref={quickAddRef}
                      value={quickAddText}
                      onChange={(e) => setQuickAddText(e.target.value)}
                      onKeyDown={(e) => {
                        if (e.key === 'Enter') {
                          quickCreate(date, quickAddText);
                          setQuickAdd(null);
                        }
                        if (e.key === 'Escape') setQuickAdd(null);
                      }}
                      onBlur={() => {
                        if (quickAddText.trim()) quickCreate(date, quickAddText);
                        setQuickAdd(null);
                      }}
                      placeholder="Task title…"
                      className="mt-auto w-full text-[11px] px-1.5 py-1 border border-red-300 rounded focus:outline-none focus:ring-1 focus:ring-red-300"
                    />
                  )}
                </div>
              );
            })}
          </div>
        )}
      </div>

      {/* Legend */}
      <div className="mt-3 flex items-center gap-4 text-[11px] text-slate-500">
        <span className="font-medium text-slate-400">Priority</span>
        {PRIORITIES.map((p) => (
          <span key={p} className="inline-flex items-center gap-1.5">
            <span className={`w-2 h-2 rounded-full ${PRIORITY_ACCENT[p].dot}`} />
            {p}
          </span>
        ))}
        <span className="ml-auto hidden sm:inline text-slate-400">Drag a task to reschedule · click a day’s + to add</span>
      </div>

      {/* Day overflow modal */}
      {dayModal && (
        <DayDetailModal
          date={dayModal}
          tasks={tasksByDay.get(dayKey(dayModal)) ?? []}
          isDone={isDone}
          isOverdue={isOverdue}
          onClose={() => setDayModal(null)}
          onOpenTask={(t) => {
            setDayModal(null);
            setSelectedTask(t);
          }}
          onCreate={(title) => quickCreate(dayModal, title)}
          canCreate={columns.length > 0}
        />
      )}

      {selectedTask && (
        <TaskDetailPanel
          task={selectedTask}
          boardId={boardId}
          columns={columns}
          onClose={() => setSelectedTask(null)}
          onUpdateTask={handleUpdateTask}
          onDeleteTask={handleDeleteTask}
          onTaskSnapshotChange={handleSnapshotChange}
          boardMembers={boardMembers}
        />
      )}
    </div>
  );
}

// A draggable task pill shown inside a day cell.
function TaskChip({
  task,
  done,
  overdue,
  onOpen,
}: {
  task: Task;
  done: boolean;
  overdue: boolean;
  onOpen: () => void;
}) {
  const accent = PRIORITY_ACCENT[task.priority] ?? PRIORITY_ACCENT.Medium;
  return (
    <div
      draggable
      onDragStart={(e) => {
        e.dataTransfer.setData(DRAG_KEY, task.id);
        e.dataTransfer.effectAllowed = 'move';
      }}
      onClick={onOpen}
      title={task.title}
      className={`flex items-center gap-1.5 px-1.5 py-1 rounded-r border-l-2 ${accent.bar} bg-white shadow-[0_1px_1px_rgba(0,0,0,0.04)] border border-slate-100 cursor-pointer hover:border-slate-300 hover:shadow-sm transition-all ${
        overdue ? 'ring-1 ring-red-200' : ''
      }`}>
      <span className={`w-1.5 h-1.5 rounded-full flex-shrink-0 ${accent.dot}`} />
      <span className={`truncate text-[11px] font-medium ${done ? 'text-slate-400 line-through' : 'text-slate-700'}`}>
        {task.title}
      </span>
      {task.assignee && (
        <span className="ml-auto flex-shrink-0">
          <MemberAvatar user={task.assignee} size="sm" showTooltip={false} />
        </span>
      )}
    </div>
  );
}

// Modal listing every task on a given day, with a quick-add field.
function DayDetailModal({
  date,
  tasks,
  isDone,
  isOverdue,
  onClose,
  onOpenTask,
  onCreate,
  canCreate,
}: {
  date: Date;
  tasks: Task[];
  isDone: (t: Task) => boolean;
  isOverdue: (t: Task) => boolean;
  onClose: () => void;
  onOpenTask: (t: Task) => void;
  onCreate: (title: string) => void;
  canCreate: boolean;
}) {
  const [title, setTitle] = useState('');
  const label = date.toLocaleDateString('en-US', { weekday: 'long', month: 'long', day: 'numeric', year: 'numeric' });

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/30 backdrop-blur-sm p-4" onClick={onClose}>
      <div
        className="w-full max-w-md bg-white rounded-xl shadow-2xl border border-slate-200 overflow-hidden"
        onClick={(e) => e.stopPropagation()}>
        <div className="flex items-center justify-between px-5 py-3 border-b border-slate-100">
          <h3 className="text-sm font-bold text-slate-900">{label}</h3>
          <button onClick={onClose} className="p-1.5 text-slate-400 hover:text-slate-700 hover:bg-slate-100 rounded-full transition-colors">
            <X className="w-4 h-4" />
          </button>
        </div>

        <div className="max-h-80 overflow-y-auto p-3 space-y-1.5">
          {tasks.length === 0 && <p className="text-sm text-slate-400 text-center py-6">No tasks due this day.</p>}
          {tasks.map((task) => {
            const accent = PRIORITY_ACCENT[task.priority] ?? PRIORITY_ACCENT.Medium;
            return (
              <button
                key={task.id}
                onClick={() => onOpenTask(task)}
                className={`w-full flex items-center gap-2 px-2.5 py-2 rounded-lg border-l-2 ${accent.bar} border border-slate-100 bg-white hover:border-slate-300 hover:bg-slate-50 text-left transition-colors ${
                  isOverdue(task) ? 'ring-1 ring-red-200' : ''
                }`}>
                <span className={`w-1.5 h-1.5 rounded-full flex-shrink-0 ${accent.dot}`} />
                <span className={`flex-1 truncate text-sm font-medium ${isDone(task) ? 'text-slate-400 line-through' : 'text-slate-700'}`}>
                  {task.title}
                </span>
                {task.assignee && <MemberAvatar user={task.assignee} size="sm" showTooltip={false} />}
              </button>
            );
          })}
        </div>

        {canCreate && (
          <div className="border-t border-slate-100 p-3">
            <div className="flex gap-2">
              <input
                value={title}
                onChange={(e) => setTitle(e.target.value)}
                onKeyDown={(e) => {
                  if (e.key === 'Enter' && title.trim()) {
                    onCreate(title);
                    setTitle('');
                  }
                }}
                placeholder="Add a task on this day…"
                className="flex-1 text-sm px-3 py-2 border border-slate-200 rounded-md focus:outline-none focus:border-red-400 focus:ring-1 focus:ring-red-200"
              />
              <button
                onClick={() => {
                  if (title.trim()) {
                    onCreate(title);
                    setTitle('');
                  }
                }}
                disabled={!title.trim()}
                className="px-3 py-2 bg-red-600 hover:bg-red-700 disabled:bg-red-300 text-white text-sm font-medium rounded-md transition-colors">
                Add
              </button>
            </div>
          </div>
        )}
      </div>
    </div>
  );
}
