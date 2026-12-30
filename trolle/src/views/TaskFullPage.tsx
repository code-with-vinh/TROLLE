import React, { useEffect, useMemo, useState } from 'react';
import { Link, useParams, useSearchParams } from '@/lib/navigation';
import { ArrowLeft, Clock, Paperclip, MessageSquare, CheckSquare, AlignLeft, Loader2, Ban } from 'lucide-react';
import type { Task, Comment, ChecklistItem } from '@/types/board';
import type { TaskAttachmentResponse, TaskResponse } from '@/lib/api/types';
import { PriorityBadge } from '../components/ui/PriorityBadge';
import { LabelPill } from '../components/ui/LabelPill';
import { MemberAvatar } from '../components/ui/MemberAvatar';
import { DueDatePill } from '../components/ui/DueDatePill';
import { ChecklistSection } from '../components/ChecklistSection';
import { CommentThread } from '../components/CommentThread';
import { getTask, getTaskAttachments, getTaskChecklist, getTaskComments } from '@/lib/api/tasks';
import { getBoard, getColumns } from '@/lib/api/boards';
import { checklistFromApi, commentFromApi, currentUserToMember, taskFromApi } from '@/lib/task-mappers';
import { useCurrentUser } from '@/hooks/useCurrentUser';
import { useBoardMemberProfiles } from '@/hooks/useBoardMemberProfiles';

const formatDate = (iso: string) =>
  new Date(iso).toLocaleDateString('en-US', { month: 'short', day: 'numeric', year: 'numeric' });

/** Short, readable reference instead of dumping the whole UUID on screen. */
const shortRef = (id: string) => `TROLLE-${id.replace(/-/g, '').slice(0, 6).toUpperCase()}`;

/**
 * Where "back" should go, keyed by the `?from=` marker the linking screen adds.
 * Explicit beats router.back(): this still points somewhere sensible when the page
 * is opened from a fresh tab, a bookmark, or after a reload.
 */
const BACK_TARGETS: Record<string, { href: string; label: string }> = {
  'my-tasks': { href: '/my-tasks', label: 'Back to my tasks' },
};

export function TaskFullPage() {
  const { id } = useParams();
  const taskId = typeof id === 'string' ? id : '';
  const { user } = useCurrentUser();
  const currentMember = useMemo(() => currentUserToMember(user), [user]);

  const [raw, setRaw] = useState<TaskResponse | null>(null);
  const [comments, setComments] = useState<Comment[]>([]);
  const [checklist, setChecklist] = useState<ChecklistItem[]>([]);
  const [attachments, setAttachments] = useState<TaskAttachmentResponse[]>([]);
  const [boardTitle, setBoardTitle] = useState<string | null>(null);
  const [columnTitle, setColumnTitle] = useState<string | null>(null);
  const [loading, setLoading] = useState(Boolean(taskId));
  const [error, setError] = useState<string | null>(null);

  const boardId = raw?.boardId ?? '';
  const boardMembers = useBoardMemberProfiles(boardId, currentMember);

  // Map only once the members are known, so assignee/reporter show real names
  // instead of the "User a1b2c3" fallback.
  const task: Task | null = useMemo(
    () => (raw ? taskFromApi(raw, currentMember, comments, checklist, boardMembers) : null),
    [raw, currentMember, comments, checklist, boardMembers],
  );

  useEffect(() => {
    if (!taskId) {
      setLoading(false);
      return;
    }
    let cancelled = false;
    setLoading(true);
    setError(null);

    Promise.all([
      getTask(taskId),
      getTaskComments(taskId).then((items) => items.map(commentFromApi)).catch(() => [] as Comment[]),
      getTaskChecklist(taskId).then((items) => items.map(checklistFromApi)).catch(() => [] as ChecklistItem[]),
      getTaskAttachments(taskId).catch(() => [] as TaskAttachmentResponse[]),
    ])
      .then(async ([taskResponse, nextComments, nextChecklist, nextAttachments]) => {
        if (cancelled) return;
        setRaw(taskResponse);
        setComments(nextComments);
        setChecklist(nextChecklist);
        setAttachments(nextAttachments);

        // Board + column names are contextual nice-to-haves; failures stay silent.
        const [board, cols] = await Promise.all([
          getBoard(taskResponse.boardId).catch(() => null),
          getColumns(taskResponse.boardId).catch(() => []),
        ]);
        if (cancelled) return;
        setBoardTitle(board?.title ?? null);
        setColumnTitle(cols.find((c) => c.id === taskResponse.columnId)?.title ?? null);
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
  }, [taskId]);

  const doneChecklist = checklist.filter((c) => c.isDone).length;

  const [searchParams] = useSearchParams();
  const backTarget = BACK_TARGETS[searchParams.get('from') ?? ''] ?? {
    href: boardId ? `/boards/${boardId}` : '/boards',
    label: boardTitle ? `Back to ${boardTitle}` : 'Back to board',
  };

  return (
    <div className="max-w-5xl mx-auto p-8">
      <div className="mb-5">
        <Link
          to={backTarget.href}
          className="inline-flex items-center gap-2 text-sm font-medium text-slate-500 hover:text-slate-900 transition-colors">
          <ArrowLeft className="w-4 h-4" /> {backTarget.label}
        </Link>
      </div>

      {error && (
        <div className="mb-4 rounded-lg border border-rose-200 bg-rose-50 px-4 py-2 text-sm font-medium text-rose-700">{error}</div>
      )}

      {loading ? (
        <div className="flex items-center justify-center gap-2 p-16 text-slate-500">
          <Loader2 className="w-5 h-5 animate-spin" /> Loading task…
        </div>
      ) : !task ? (
        <div className="rounded-xl border border-slate-200 bg-white p-12 text-center text-sm text-slate-500">Task not found.</div>
      ) : (
        <div className="bg-white border border-slate-200 rounded-xl shadow-sm overflow-hidden">
          {task.coverColor && <div className={`h-24 w-full ${task.coverColor}`} />}

          <div className="p-8">
            {/* Header */}
            <div className="mb-6">
              <div className="flex items-center gap-2 mb-2 text-xs font-medium text-slate-400 flex-wrap">
                <span className="font-mono tracking-wide">{shortRef(task.id)}</span>
                {boardTitle && (
                  <>
                    <span>•</span>
                    <Link to={`/boards/${boardId}`} className="hover:text-slate-700 transition-colors">
                      {boardTitle}
                    </Link>
                  </>
                )}
                {columnTitle && (
                  <>
                    <span>•</span>
                    <span className="inline-flex items-center px-1.5 py-0.5 rounded bg-slate-100 text-slate-600">{columnTitle}</span>
                  </>
                )}
              </div>

              <h1 className="text-3xl font-bold text-slate-900 leading-tight mb-4 text-balance">{task.title}</h1>

              <div className="flex flex-wrap items-center gap-2">
                <PriorityBadge priority={task.priority} showLabel />
                {task.dueDate && <DueDatePill date={task.dueDate} />}
                {task.labels.map((l) => (
                  <LabelPill key={l.id} label={l} />
                ))}
                {task.blockedReason && (
                  <span className="inline-flex items-center gap-1 px-2 py-1 rounded-md bg-rose-50 text-rose-700 border border-rose-200 text-xs font-semibold">
                    <Ban className="w-3.5 h-3.5" /> Blocked
                  </span>
                )}
              </div>

              {task.blockedReason && <p className="mt-3 text-sm text-rose-700 bg-rose-50 border border-rose-200 rounded-lg px-3 py-2">{task.blockedReason}</p>}
            </div>

            <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
              <div className="lg:col-span-2 space-y-8">
                {/* Description */}
                <section>
                  <SectionTitle icon={AlignLeft}>Description</SectionTitle>
                  <div className="text-sm text-slate-700 bg-slate-50 p-4 rounded-lg border border-slate-100">
                    {task.description ? (
                      <p className="whitespace-pre-wrap">{task.description}</p>
                    ) : (
                      <p className="text-slate-400">No description provided.</p>
                    )}
                  </div>
                </section>

                {/* Checklist */}
                {checklist.length > 0 && (
                  <section>
                    <SectionTitle icon={CheckSquare} meta={`${doneChecklist}/${checklist.length}`}>
                      Checklist
                    </SectionTitle>
                    <ChecklistSection items={checklist} />
                  </section>
                )}

                {/* Attachments */}
                <section>
                  <SectionTitle icon={Paperclip} meta={String(attachments.length)}>
                    Attachments
                  </SectionTitle>
                  {attachments.length === 0 ? (
                    <p className="text-sm text-slate-400 bg-slate-50 border border-dashed border-slate-200 rounded-lg px-4 py-4">
                      No attachments yet.
                    </p>
                  ) : (
                    <div className="space-y-2">
                      {attachments.map((att) => (
                        <a
                          key={att.id}
                          href={att.fileUrl}
                          target="_blank"
                          rel="noreferrer"
                          className="flex items-center gap-3 rounded-lg border border-slate-200 bg-white p-2.5 hover:border-slate-300 hover:bg-slate-50 transition-colors">
                          <span className="flex h-9 w-9 items-center justify-center rounded bg-slate-100 text-slate-500 flex-shrink-0">
                            <Paperclip className="h-4 w-4" />
                          </span>
                          <span className="flex-1 min-w-0">
                            <span className="block truncate text-sm font-medium text-slate-900">{att.fileName}</span>
                            <span className="text-xs text-slate-500">
                              {att.fileSize ? `${Math.round(att.fileSize / 1024)} KB` : 'Linked file'}
                            </span>
                          </span>
                        </a>
                      ))}
                    </div>
                  )}
                </section>

                {/* Activity */}
                <section>
                  <SectionTitle icon={MessageSquare} meta={String(comments.length)}>
                    Comments
                  </SectionTitle>
                  {comments.length === 0 ? (
                    <p className="text-sm text-slate-400 bg-slate-50 border border-dashed border-slate-200 rounded-lg px-4 py-4">
                      No comments yet. Open this task on the board to join the conversation.
                    </p>
                  ) : (
                    <div className="space-y-3">
                      <CommentThread comments={comments} />
                    </div>
                  )}
                </section>
              </div>

              {/* Sidebar */}
              <div className="space-y-4">
                <SidebarCard title="People">
                  <div className="space-y-4">
                    <div>
                      <span className="text-xs text-slate-500 block mb-1.5">Assignee</span>
                      {task.assignee ? (
                        <Person user={task.assignee} />
                      ) : (
                        <span className="text-sm text-slate-400">Unassigned</span>
                      )}
                    </div>
                    <div>
                      <span className="text-xs text-slate-500 block mb-1.5">Reporter</span>
                      <Person user={task.reporter} />
                    </div>
                  </div>
                </SidebarCard>

                <SidebarCard title="Dates">
                  <div className="space-y-3">
                    {task.dueDate && <DateRow label="Due date" value={formatDate(task.dueDate)} />}
                    {task.createdAt && <DateRow label="Created" value={formatDate(task.createdAt)} />}
                    {!task.dueDate && !task.createdAt && <span className="text-sm text-slate-400">No dates set.</span>}
                  </div>
                </SidebarCard>

                {task.storyPoints != null && (
                  <SidebarCard title="Story points">
                    <div className="w-9 h-9 bg-red-50 text-red-700 font-bold rounded-full flex items-center justify-center text-sm tabular-nums">
                      {task.storyPoints}
                    </div>
                  </SidebarCard>
                )}
              </div>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}

function SectionTitle({
  icon: Icon,
  meta,
  children,
}: {
  icon: React.ComponentType<{ className?: string }>;
  meta?: string;
  children: React.ReactNode;
}) {
  return (
    <div className="flex items-center gap-2 mb-3">
      <Icon className="w-4 h-4 text-slate-500" />
      <h3 className="text-base font-semibold text-slate-900">{children}</h3>
      {meta && <span className="text-xs font-medium text-slate-400 tabular-nums">{meta}</span>}
    </div>
  );
}

function SidebarCard({ title, children }: { title: string; children: React.ReactNode }) {
  return (
    <div className="bg-slate-50 border border-slate-200 rounded-xl p-5">
      <h4 className="text-xs font-bold text-slate-500 uppercase tracking-wider mb-3">{title}</h4>
      {children}
    </div>
  );
}

function Person({ user }: { user: { id: string; name: string; avatar: string } }) {
  return (
    <div className="flex items-center gap-2">
      <MemberAvatar user={user} size="sm" showTooltip={false} />
      <span className="text-sm font-medium text-slate-900 truncate">{user.name}</span>
    </div>
  );
}

function DateRow({ label, value }: { label: string; value: string }) {
  return (
    <div className="flex items-center gap-3">
      <Clock className="w-4 h-4 text-slate-400 flex-shrink-0" />
      <div>
        <span className="text-xs text-slate-500 block">{label}</span>
        <span className="text-sm font-medium text-slate-900">{value}</span>
      </div>
    </div>
  );
}
