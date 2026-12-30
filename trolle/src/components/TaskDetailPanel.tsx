import React, { useEffect, useMemo, useState, useRef } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import {
  X,
  AlignLeft,
  Paperclip,
  Activity,
  Trash2,
  Plus,
  Link as LinkIcon } from
'lucide-react';
import type { Task, Comment, Label, User, Column, Priority } from '@/types/board';
import { PRIORITIES } from '@/types/board';
import { LabelPill } from './ui/LabelPill';
import { PriorityBadge } from './ui/PriorityBadge';
import { MemberAvatar } from './ui/MemberAvatar';
import { ChecklistSection } from './ChecklistSection';
import { MentionTextarea, extractMentions } from './MentionTextarea';
import { CustomFieldsSection } from './CustomFieldsSection';
import { CommentThread } from './CommentThread';
import { ConfirmDialog } from './ConfirmDialog';
import {
  addLabelToTask,
  createTaskAttachment,
  uploadTaskAttachment,
  createTaskComment,
  createTaskChecklistItem,
  deleteTaskAttachment,
  deleteTaskChecklistItem,
  deleteTaskComment,
  getTaskActivities,
  getTaskAttachments,
  getTaskChecklist,
  getTaskComments,
  getTaskLabels,
  removeLabelFromTask,
  updateTaskChecklistItem,
  updateTaskComment,
  assignTask,
  unassignTask,
} from '@/lib/api/tasks';
import { checklistFromApi, commentFromApi, currentUserToMember, labelFromApi, taskFromApi } from '@/lib/task-mappers';
import type { ChecklistItem } from '@/types/board';
import type { TaskActivityResponse, TaskAttachmentResponse } from '@/lib/api/types';
import { useCurrentUser } from '@/hooks/useCurrentUser';
interface TaskDetailPanelProps {
  task: Task | null;
  boardId: string;
  columns: Column[];
  onClose: () => void;
  onUpdateTask?: (taskId: string, changes: Partial<Task>) => Promise<Task> | Task;
  onDeleteTask?: (taskId: string) => Promise<void> | void;
  onTaskSnapshotChange?: (taskId: string, changes: Partial<Task>) => void;
  boardMembers: User[];
}
const replaceComment = (items: Comment[], commentId: string, nextComment: Comment): Comment[] =>
  items.map((comment) =>
    comment.id === commentId
      ? nextComment
      : { ...comment, replies: comment.replies ? replaceComment(comment.replies, commentId, nextComment) : [] },
  );

const removeComment = (items: Comment[], commentId: string): Comment[] =>
  items
    .filter((comment) => comment.id !== commentId)
    .map((comment) => ({ ...comment, replies: comment.replies ? removeComment(comment.replies, commentId) : [] }));

/** Doi ma hanh dong tu task-service thanh cau mo ta doc duoc. */
const ACTIVITY_PHRASES: Record<string, string> = {
  TASK_CREATED: 'created this task',
  TASK_UPDATED: 'updated the details',
  TASK_MOVED: 'moved this task to another list',
  TASK_MOVED_TO_DONE: 'marked this task as done',
  TASK_REORDERED: 'changed the position of this task',
  TASK_ASSIGNED: 'assigned this task',
  TASK_UNASSIGNED: 'removed the assignee',
  TASK_DELETED: 'moved this task to trash',
  TASK_RESTORED: 'restored this task from trash',
  COMMENT_CREATED: 'left a comment',
  LABEL_ADDED: 'added a label',
  LABEL_REMOVED: 'removed a label',
  CHECKLIST_CREATED: 'added a checklist item',
  CHECKLIST_UPDATED: 'updated a checklist item',
  CHECKLIST_DELETED: 'deleted a checklist item',
  CHECKLIST_REORDERED: 'reordered the checklist',
};

const describeActivity = (entry: TaskActivityResponse): string =>
  ACTIVITY_PHRASES[entry.action] ?? entry.action.toLowerCase().replace(/_/g, ' ');

/** Cac muc uu tien cho chon, sap tu cao xuong thap. */
const PRIORITY_OPTIONS = PRIORITIES;

/**
 * Doi ISO ve chuoi 'YYYY-MM-DD' theo gio dia phuong cho input[type=date], tranh lech
 * mot ngay khi toISOString() quy ve UTC.
 */
const toDateInputValue = (iso?: string): string => {
  if (!iso) return '';
  const d = new Date(iso);
  if (isNaN(d.getTime())) return '';
  const month = String(d.getMonth() + 1).padStart(2, '0');
  const day = String(d.getDate()).padStart(2, '0');
  return `${d.getFullYear()}-${month}-${day}`;
};

/**
 * task-service chi ghi duoc actorName khi gateway gui kem header X-User-Name, ma header
 * do lay tu claim "name" trong JWT - claim nay hien chua duoc phat hanh, nen actorName
 * thuong roi ve chinh userId. Tra tên tu danh sach thanh vien board de khong hien UUID.
 */
const resolveActorName = (entry: TaskActivityResponse, members: User[]): string => {
  const named = entry.actorName && entry.actorName !== entry.actorId ? entry.actorName : null;
  if (named) return named;
  return members.find((m) => m.id === entry.actorId)?.name ?? 'A member';
};

export function TaskDetailPanel({
  task,
  boardId,
  columns,
  onClose,
  onUpdateTask,
  onDeleteTask,
  onTaskSnapshotChange,
  boardMembers,
}: TaskDetailPanelProps) {
  const { user: currentUserResponse } = useCurrentUser();
  const currentMember = useMemo(() => currentUserToMember(currentUserResponse), [currentUserResponse]);
  const [showAssigneePopup, setShowAssigneePopup] = useState(false);
  const [assigneeSearchQuery, setAssigneeSearchQuery] = useState('');
  const [showDeleteConfirm, setShowDeleteConfirm] = useState(false);
  const [showLabelMenu, setShowLabelMenu] = useState(false);
  const [showPriorityMenu, setShowPriorityMenu] = useState(false);
  const [savingProperty, setSavingProperty] = useState(false);
  const [isEditingDescription, setIsEditingDescription] = useState(false);
  const [draftDescription, setDraftDescription] = useState('');
  const [comments, setComments] = useState(task?.comments ?? []);
  const [checklist, setChecklist] = useState(task?.checklist ?? []);
  const [labels, setLabels] = useState<Label[]>(task?.labels ?? []);
  const [availableLabels, setAvailableLabels] = useState<Label[]>([]);
  const [attachments, setAttachments] = useState<TaskAttachmentResponse[]>([]);
  const [newAttachmentName, setNewAttachmentName] = useState('');
  const [newAttachmentUrl, setNewAttachmentUrl] = useState('');
  const [commentText, setCommentText] = useState('');
  const pendingMentions = useMemo(
    () => extractMentions(commentText, boardMembers),
    [commentText, boardMembers],
  );
  const [feedTab, setFeedTab] = useState<'comments' | 'activity'>('comments');
  const [activities, setActivities] = useState<TaskActivityResponse[]>([]);
  const [activitiesLoading, setActivitiesLoading] = useState(false);
  const [activitiesError, setActivitiesError] = useState<string | null>(null);
  const [savingDescription, setSavingDescription] = useState(false);
  const [savingComment, setSavingComment] = useState(false);
  const [savingAttachment, setSavingAttachment] = useState(false);
  const [detailError, setDetailError] = useState<string | null>(null);
  const assigneePopupRef = useRef<HTMLDivElement>(null);
  const labelPopupRef = useRef<HTMLDivElement>(null);
  const priorityPopupRef = useRef<HTMLDivElement>(null);
  const descriptionTextareaRef = useRef<HTMLTextAreaElement>(null);
  // ESC key handler
  useEffect(() => {
    function handleKeyDown(e: KeyboardEvent) {
      if (e.key === 'Escape') {
        if (isEditingDescription) {
          setIsEditingDescription(false);
          setDraftDescription('');
        } else {
          onClose();
        }
      }
    }
    document.addEventListener('keydown', handleKeyDown);
    return () => document.removeEventListener('keydown', handleKeyDown);
  }, [isEditingDescription, onClose]);
  useEffect(() => {
    function handleClickOutside(e: MouseEvent) {
      if (
      assigneePopupRef.current &&
      !assigneePopupRef.current.contains(e.target as Node))
      {
        setShowAssigneePopup(false);
      }
      if (labelPopupRef.current && !labelPopupRef.current.contains(e.target as Node)) {
        setShowLabelMenu(false);
      }
      if (priorityPopupRef.current && !priorityPopupRef.current.contains(e.target as Node)) {
        setShowPriorityMenu(false);
      }
    }
    if (showAssigneePopup || showLabelMenu || showPriorityMenu) {
      document.addEventListener('mousedown', handleClickOutside);
      return () => document.removeEventListener('mousedown', handleClickOutside);
    }
  }, [showAssigneePopup, showLabelMenu, showPriorityMenu]);
  // Focus description textarea when editing
  useEffect(() => {
    if (isEditingDescription) {
      descriptionTextareaRef.current?.focus();
    }
  }, [isEditingDescription]);
  // Keyed on task.id, not the task object: every optimistic snapshot change
  // produces a new object identity, which would otherwise re-seed state and
  // re-issue all five requests on each comment/label/checklist edit.
  const taskId = task?.id;
  useEffect(() => {
    if (!task) return;
    let cancelled = false;
    setComments(task.comments);
    setChecklist(task.checklist);
    setLabels(task.labels);
    setAttachments([]);
    setDetailError(null);

    Promise.all([
      getTaskComments(task.id).then((items) => items.map(commentFromApi)),
      getTaskChecklist(task.id).then((items) => items.map(checklistFromApi)),
      getTaskAttachments(task.id),
      getTaskLabels(boardId).then((items) => items.map(labelFromApi)),
    ])
      .then(([nextComments, nextChecklist, nextAttachments, nextAvailableLabels]) => {
        if (!cancelled) {
          setComments(nextComments);
          setChecklist(nextChecklist);
          setAttachments(nextAttachments);
          setAvailableLabels(nextAvailableLabels);
        }
      })
      .catch((error: Error) => {
        if (!cancelled) {
          setDetailError(error.message);
        }
      });

    return () => {
      cancelled = true;
    };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [boardId, taskId]);

  const allUsers = useMemo(() => {
    if (!assigneeSearchQuery.trim()) return boardMembers;
    const query = assigneeSearchQuery.toLowerCase().trim();
    return boardMembers.filter(
      (u) =>
        (u.name && u.name.toLowerCase().includes(query)) ||
        (u.id && u.id.toLowerCase().includes(query))
    );
  }, [boardMembers, assigneeSearchQuery]);

  if (!task) return null;
  const column = columns.find((c) => c.id === task.columnId);

  const handleUpdateAssignee = async (u: User) => {
    setDetailError(null);
    try {
      await assignTask(task.id, u.id, u.name);
      onTaskSnapshotChange?.(task.id, { assignee: u });
      setShowAssigneePopup(false);
    } catch (error) {
      setDetailError(error instanceof Error ? error.message : 'Unable to assign task.');
    }
  };

  const handleRemoveAssignee = async () => {
    setDetailError(null);
    try {
      await unassignTask(task.id);
      onTaskSnapshotChange?.(task.id, { assignee: undefined });
      setShowAssigneePopup(false);
    } catch (error) {
      setDetailError(error instanceof Error ? error.message : 'Unable to unassign task.');
    }
  };

  const handleUpdatePriority = async (next: Priority) => {
    setShowPriorityMenu(false);
    if (next === task.priority || savingProperty) return;
    setSavingProperty(true);
    setDetailError(null);
    try {
      // Kem comments/checklist de taskFromApi khong reset badge tren the ve rong.
      await onUpdateTask?.(task.id, { priority: next, comments, checklist });
    } catch (error) {
      setDetailError(error instanceof Error ? error.message : 'Unable to change priority.');
    } finally {
      setSavingProperty(false);
    }
  };

  const handleUpdateDueDate = async (value: string) => {
    // value la 'YYYY-MM-DD' tu input[type=date]; rong nghia la nguoi dung xoa (backend
    // hien bo qua due date null nen chi ho tro dat/doi ngay).
    if (!value || savingProperty) return;
    const iso = new Date(`${value}T00:00:00`).toISOString();
    setSavingProperty(true);
    setDetailError(null);
    try {
      await onUpdateTask?.(task.id, { dueDate: iso, comments, checklist });
    } catch (error) {
      setDetailError(error instanceof Error ? error.message : 'Unable to set due date.');
    } finally {
      setSavingProperty(false);
    }
  };

  const handleStartEditDescription = () => {
    setDraftDescription(task.description || '');
    setIsEditingDescription(true);
  };
  const handleSaveDescription = async () => {
    setSavingDescription(true);
    setDetailError(null);
    try {
      await onUpdateTask?.(task.id, {
        description: draftDescription.trim(),
        comments,
        checklist,
      });
      setIsEditingDescription(false);
    } catch (error) {
      setDetailError(error instanceof Error ? error.message : 'Unable to save description.');
    } finally {
      setSavingDescription(false);
    }
  };
  const handleCancelDescription = () => {
    setIsEditingDescription(false);
    setDraftDescription('');
  };
  const displayedComments = [...comments].sort(
    (a, b) => new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime()
  );
  // Nhat ky thay doi that su cua task, tai theo yeu cau khi nguoi dung mo tab Activity.
  useEffect(() => {
    if (feedTab !== 'activity' || !task?.id) return;
    let cancelled = false;
    setActivitiesLoading(true);
    setActivitiesError(null);
    getTaskActivities(task.id)
      .then((page) => {
        if (!cancelled) setActivities(page.content ?? []);
      })
      .catch((error: unknown) => {
        if (!cancelled) {
          setActivitiesError(
            error instanceof Error ? error.message : 'Unable to load activity.'
          );
        }
      })
      .finally(() => {
        if (!cancelled) setActivitiesLoading(false);
      });
    return () => {
      cancelled = true;
    };
  }, [feedTab, task?.id]);
  const handleCreateComment = async () => {
    if (!commentText.trim()) return;
    setSavingComment(true);
    setDetailError(null);
    try {
      // Mentions are derived from the text, so edits and deletions stay in sync.
      const saved = await createTaskComment(
        task.id,
        commentText.trim(),
        currentMember.name,
        currentMember.avatar,
        pendingMentions.map((m) => ({ userId: m.id, userName: m.name })),
      );
      const nextComments = [...comments, commentFromApi(saved)];
      setComments(nextComments);
      onTaskSnapshotChange?.(task.id, { comments: nextComments });
      setCommentText('');
    } catch (error) {
      setDetailError(error instanceof Error ? error.message : 'Unable to save comment.');
    } finally {
      setSavingComment(false);
    }
  };
  const handleUpdateComment = async (commentId: string, content: string) => {
    setDetailError(null);
    try {
      const saved = await updateTaskComment(task.id, commentId, content);
      const nextComments = replaceComment(comments, commentId, commentFromApi(saved));
      setComments(nextComments);
      onTaskSnapshotChange?.(task.id, { comments: nextComments });
    } catch (error) {
      setDetailError(error instanceof Error ? error.message : 'Unable to update comment.');
      throw error;
    }
  };
  const handleDeleteComment = async (commentId: string) => {
    const snapshot = comments;
    const nextComments = removeComment(comments, commentId);
    setComments(nextComments);
    onTaskSnapshotChange?.(task.id, { comments: nextComments });
    try {
      await deleteTaskComment(task.id, commentId);
    } catch (error) {
      setComments(snapshot);
      onTaskSnapshotChange?.(task.id, { comments: snapshot });
      setDetailError(error instanceof Error ? error.message : 'Unable to delete comment.');
    }
  };
  const handleAddChecklistItem = async (title: string) => {
    setDetailError(null);
    try {
      const saved = await createTaskChecklistItem(task.id, title);
      const nextChecklist = [...checklist, checklistFromApi(saved)];
      setChecklist(nextChecklist);
      onTaskSnapshotChange?.(task.id, { checklist: nextChecklist });
    } catch (error) {
      setDetailError(error instanceof Error ? error.message : 'Unable to add checklist item.');
    }
  };
  const handleToggleChecklistItem = async (item: ChecklistItem) => {
    const next = !item.isDone;
    const nextChecklist = checklist.map((c) => (c.id === item.id ? { ...c, isDone: next } : c));
    setChecklist(nextChecklist);
    onTaskSnapshotChange?.(task.id, { checklist: nextChecklist });
    try {
      await updateTaskChecklistItem(task.id, item.id, { done: next });
    } catch (error) {
      setChecklist(checklist);
      onTaskSnapshotChange?.(task.id, { checklist });
      setDetailError(error instanceof Error ? error.message : 'Unable to update checklist item.');
    }
  };
  const handleDeleteChecklistItem = async (item: ChecklistItem) => {
    const snapshot = checklist;
    const nextChecklist = checklist.filter((c) => c.id !== item.id);
    setChecklist(nextChecklist);
    onTaskSnapshotChange?.(task.id, { checklist: nextChecklist });
    try {
      await deleteTaskChecklistItem(task.id, item.id);
    } catch (error) {
      setChecklist(snapshot);
      onTaskSnapshotChange?.(task.id, { checklist: snapshot });
      setDetailError(error instanceof Error ? error.message : 'Unable to delete checklist item.');
    }
  };
  const handleToggleLabel = async (label: Label) => {
    const hasLabel = labels.some((item) => item.id === label.id);
    setDetailError(null);
    try {
      if (hasLabel) {
        const updated = await removeLabelFromTask(task.id, label.id);
        const mapped = taskFromApi(updated, currentMember, comments, checklist);
        setLabels(mapped.labels);
        onTaskSnapshotChange?.(task.id, { labels: mapped.labels });
      } else {
        // Remove all currently selected labels first
        await Promise.all(labels.map((existing) => removeLabelFromTask(task.id, existing.id)));
        // Add the newly selected label
        const updated = await addLabelToTask(task.id, label.id);
        const mapped = taskFromApi(updated, currentMember, comments, checklist);
        setLabels(mapped.labels);
        onTaskSnapshotChange?.(task.id, { labels: mapped.labels });
      }
    } catch (error) {
      setDetailError(error instanceof Error ? error.message : 'Unable to update labels.');
    }
  };
  const handleAddAttachment = async () => {
    const fileName = newAttachmentName.trim();
    const fileUrl = newAttachmentUrl.trim();
    if (!fileName || !fileUrl || savingAttachment) return;
    setSavingAttachment(true);
    setDetailError(null);
    try {
      const saved = await createTaskAttachment(task.id, { fileName, fileUrl });
      const nextAttachments = [...attachments, saved];
      setAttachments(nextAttachments);
      onTaskSnapshotChange?.(task.id, { attachmentsCount: nextAttachments.length });
      setNewAttachmentName('');
      setNewAttachmentUrl('');
    } catch (error) {
      setDetailError(error instanceof Error ? error.message : 'Unable to add attachment.');
    } finally {
      setSavingAttachment(false);
    }
  };
  const handleUploadAttachment = async (file: File | null | undefined) => {
    if (!file || savingAttachment) return;
    setSavingAttachment(true);
    setDetailError(null);
    try {
      const saved = await uploadTaskAttachment(task.id, file);
      const nextAttachments = [...attachments, saved];
      setAttachments(nextAttachments);
      onTaskSnapshotChange?.(task.id, { attachmentsCount: nextAttachments.length });
    } catch (error) {
      setDetailError(error instanceof Error ? error.message : 'Unable to upload file.');
    } finally {
      setSavingAttachment(false);
    }
  };
  const handleDeleteAttachment = async (attachmentId: string) => {
    const snapshot = attachments;
    const nextAttachments = attachments.filter((attachment) => attachment.id !== attachmentId);
    setAttachments(nextAttachments);
    onTaskSnapshotChange?.(task.id, { attachmentsCount: nextAttachments.length });
    try {
      await deleteTaskAttachment(task.id, attachmentId);
    } catch (error) {
      setAttachments(snapshot);
      onTaskSnapshotChange?.(task.id, { attachmentsCount: snapshot.length });
      setDetailError(error instanceof Error ? error.message : 'Unable to delete attachment.');
    }
  };
  return (
    <>
      {/* AnimatePresence tracks children by key, so it wraps only the panel itself —
          a second, keyless sibling here would collide on the empty key. */}
      <AnimatePresence>
      <motion.div
        key="task-detail-overlay"
        initial={{
          opacity: 0
        }}
        animate={{
          opacity: 1
        }}
        exit={{
          opacity: 0
        }}
        className="fixed inset-0 bg-slate-900/20 backdrop-blur-sm z-40 flex justify-end"
        onClick={onClose}>
        
        <motion.div
          initial={{
            x: '100%',
            boxShadow: '-10px 0 30px rgba(0,0,0,0)'
          }}
          animate={{
            x: 0,
            boxShadow: '-10px 0 30px rgba(0,0,0,0.1)'
          }}
          exit={{
            x: '100%',
            boxShadow: '-10px 0 30px rgba(0,0,0,0)'
          }}
          transition={{
            type: 'spring',
            damping: 25,
            stiffness: 200
          }}
          className="w-full max-w-3xl bg-slate-50 h-full overflow-y-auto flex flex-col shadow-2xl border-l border-slate-200"
          onClick={(e) => e.stopPropagation()}>
          
          {/* Header */}
          <div className="sticky top-0 bg-slate-50/95 backdrop-blur z-10 border-b border-slate-200 px-6 py-4 flex items-start justify-between">
            <div className="flex-1 pr-8">
              <div className="text-xs font-medium text-slate-500 mb-1 flex items-center gap-1">
                in list{' '}
                <span className="underline decoration-slate-300 underline-offset-2 cursor-pointer">
                  {column?.title}
                </span>
              </div>
              <h2 className="text-2xl font-bold text-slate-900 leading-tight">
                {task.title}
              </h2>
            </div>
            <button
              onClick={onClose}
              className="p-2 text-slate-400 hover:text-slate-700 hover:bg-slate-200 rounded-full transition-colors">
              
              <X className="w-5 h-5" />
            </button>
          </div>

          <div className="flex-1 flex flex-col md:flex-row p-6 gap-8">
            {/* Left Main Area */}
            <div className="flex-1 min-w-0">
              {detailError &&
              <div className="mb-6 rounded-lg border border-rose-200 bg-rose-50 px-4 py-2 text-sm font-medium text-rose-700">
                {detailError}
              </div>
              }

              {/* Blocked Alert */}
              {task.blockedReason &&
              <div className="mb-6 p-4 bg-rose-50 border border-rose-200 rounded-lg flex items-start gap-3">
                  <div className="bg-rose-100 text-rose-600 p-1.5 rounded-md">
                    <X className="w-4 h-4" />
                  </div>
                  <div>
                    <h4 className="text-sm font-semibold text-rose-800">
                      Blocked
                    </h4>
                    <p className="text-sm text-rose-700 mt-0.5">
                      {task.blockedReason}
                    </p>
                  </div>
                </div>
              }

              {/* Description */}
              <div className="mb-8">
                <div className="flex items-center gap-2 mb-3">
                  <AlignLeft className="w-5 h-5 text-slate-700" />
                  <h3 className="text-base font-semibold text-slate-900">
                    Description
                  </h3>
                  {!isEditingDescription &&
                  <button
                    onClick={handleStartEditDescription}
                    className="ml-auto text-xs font-medium bg-slate-200 hover:bg-slate-300 text-slate-700 px-3 py-1.5 rounded-md transition-colors">
                    
                      Edit
                    </button>
                  }
                </div>
                {isEditingDescription ?
                <div>
                    <textarea
                    ref={descriptionTextareaRef}
                    value={draftDescription}
                    onChange={(e) => setDraftDescription(e.target.value)}
                    className="w-full text-sm text-slate-700 bg-white border border-red-400 p-4 rounded-lg focus:outline-none focus:ring-2 focus:ring-red-200 resize-none min-h-[120px]"
                    placeholder="Add a more detailed description..." />
                  
                    <div className="flex items-center gap-2 mt-2">
                      <button
                      onClick={handleSaveDescription}
                      disabled={savingDescription}
                      className="bg-red-600 hover:bg-red-700 text-white text-sm font-medium px-4 py-2 rounded-md transition-colors">
                      
                        {savingDescription ? 'Saving...' : 'Save'}
                      </button>
                      <button
                      onClick={handleCancelDescription}
                      className="text-sm font-medium text-slate-600 hover:text-slate-900 px-3 py-2 rounded-md hover:bg-slate-100 transition-colors">
                      
                        Cancel
                      </button>
                    </div>
                  </div> :
                task.description ?
                <div className="text-sm text-slate-700 whitespace-pre-wrap bg-white border border-slate-200 p-4 rounded-lg shadow-sm">
                    {task.description}
                  </div> :

                <div
                  onClick={handleStartEditDescription}
                  className="text-sm text-slate-500 bg-slate-100 p-4 rounded-lg border border-transparent hover:border-slate-300 cursor-pointer transition-colors">
                  
                    Add a more detailed description...
                  </div>
                }
              </div>

              {/* Attachments */}
              <div className="mb-8">
                  <div className="flex items-center gap-2 mb-3">
                    <Paperclip className="w-5 h-5 text-slate-700" />
                    <h3 className="text-base font-semibold text-slate-900">
                      Attachments
                    </h3>
                  </div>
                  <div className="space-y-3">
                    {attachments.map((att) =>
                    <div
                      key={att.id}
                      className="flex items-center gap-3 rounded-lg border border-slate-200 bg-white p-2 hover:bg-slate-50">
                        <div className="flex h-10 w-10 items-center justify-center rounded bg-slate-100 text-slate-500">
                          <Paperclip className="h-4 w-4" />
                        </div>
                        <div className="flex-1 min-w-0">
                          <a
                            href={att.fileUrl}
                            target="_blank"
                            rel="noreferrer"
                            className="block truncate text-sm font-medium text-slate-900 hover:text-red-700">
                            {att.fileName}
                          </a>
                          <div className="text-xs text-slate-500">
                            {att.fileSize ? `${Math.round(att.fileSize / 1024)} KB` : 'Linked file'}
                          </div>
                        </div>
                        <button
                          onClick={() => handleDeleteAttachment(att.id)}
                          className="rounded p-1.5 text-slate-400 transition-colors hover:bg-rose-50 hover:text-rose-600"
                          title="Delete attachment">
                          <Trash2 className="h-4 w-4" />
                        </button>
                      </div>
                    )}
                    {attachments.length === 0 &&
                    <div className="rounded-lg border border-dashed border-slate-200 bg-slate-50 px-3 py-4 text-sm text-slate-500">
                      No attachments yet.
                    </div>
                    }
                    <div className="rounded-lg border border-slate-200 bg-white p-3">
                      <div className="grid gap-2 sm:grid-cols-2">
                        <input
                          value={newAttachmentName}
                          onChange={(event) => setNewAttachmentName(event.target.value)}
                          placeholder="File name"
                          className="rounded-md border border-slate-200 px-3 py-2 text-sm outline-none focus:border-red-500 focus:ring-1 focus:ring-red-500" />
                        <input
                          value={newAttachmentUrl}
                          onChange={(event) => setNewAttachmentUrl(event.target.value)}
                          placeholder="https://..."
                          className="rounded-md border border-slate-200 px-3 py-2 text-sm outline-none focus:border-red-500 focus:ring-1 focus:ring-red-500" />
                      </div>
                      <div className="mt-2 flex items-center gap-2">
                        <button
                          onClick={handleAddAttachment}
                          disabled={!newAttachmentName.trim() || !newAttachmentUrl.trim() || savingAttachment}
                          className="inline-flex items-center gap-1.5 rounded-md bg-slate-200 px-3 py-1.5 text-sm font-medium text-slate-700 transition-colors hover:bg-slate-300 disabled:cursor-not-allowed disabled:opacity-60">
                          <LinkIcon className="h-4 w-4" />
                          {savingAttachment ? 'Adding...' : 'Add link'}
                        </button>
                        <label className="inline-flex cursor-pointer items-center gap-1.5 rounded-md bg-red-600 px-3 py-1.5 text-sm font-medium text-white transition-colors hover:bg-red-700">
                          <Paperclip className="h-4 w-4" />
                          Upload file
                          <input
                            type="file"
                            className="hidden"
                            disabled={savingAttachment}
                            onChange={(event) => {
                              handleUploadAttachment(event.target.files?.[0]);
                              event.target.value = '';
                            }} />
                        </label>
                      </div>
                    </div>
                  </div>
                </div>

              {/* Checklist */}
              <ChecklistSection
                items={checklist}
                onAdd={handleAddChecklistItem}
                onToggle={handleToggleChecklistItem}
                onDelete={handleDeleteChecklistItem} />

              {/* Custom Fields */}
              <CustomFieldsSection taskId={task.id} />

              {/* Activity & Comments */}
              <div className="mt-10">
                <div className="flex items-center justify-between mb-4">
                  <div className="flex items-center gap-2">
                    <Activity className="w-5 h-5 text-slate-700" />
                    <h3 className="text-base font-semibold text-slate-900">
                      Activity
                    </h3>
                  </div>
                  <div className="flex items-center gap-1 bg-slate-100 rounded-lg p-0.5">
                    {(['comments', 'activity'] as const).map((tab) =>
                    <button
                      key={tab}
                      onClick={() => setFeedTab(tab)}
                      className={`text-xs font-medium px-3 py-1 rounded-md transition-colors capitalize ${
                      feedTab === tab ?
                      'bg-white text-slate-900 shadow-sm' :
                      'text-slate-500 hover:text-slate-700'}`
                      }>

                        {tab === 'comments' ? 'Comments' : 'History'}
                      </button>
                    )}
                  </div>
                </div>

                {/* Comment Composer */}
                <div className="flex gap-3 mb-6">
                  <MemberAvatar
                    user={currentMember}
                    size="md"
                    className="flex-shrink-0" />
                  
                  <div className="flex-1 bg-white border border-slate-200 rounded-lg shadow-sm focus-within:border-red-500 focus-within:ring-1 focus-within:ring-red-500 transition-all">
                    <MentionTextarea
                      value={commentText}
                      onChange={setCommentText}
                      members={boardMembers}
                      placeholder="Write a comment… (type @ to mention a teammate)"
                      className="w-full p-3 text-sm bg-transparent border-none outline-none resize-none min-h-[80px]" />

                    <div className="flex justify-between items-center p-2 border-t border-slate-100 bg-slate-50 rounded-b-lg">
                      <div className="text-xs text-slate-500 font-medium px-2">
                        {pendingMentions.length > 0 ? (
                          <span className="text-red-600">
                            Notifying {pendingMentions.map((m) => m.name).join(', ')}
                          </span>
                        ) : (
                          <>
                            Type <kbd className="bg-slate-200 px-1 rounded">@</kbd> to mention
                          </>
                        )}
                      </div>
                      <button
                        onClick={handleCreateComment}
                        disabled={!commentText.trim() || savingComment}
                        className="bg-red-600 hover:bg-red-700 disabled:bg-red-300 disabled:cursor-not-allowed text-white text-sm font-medium px-4 py-1.5 rounded-md transition-colors">
                        {savingComment ? 'Saving...' : 'Save'}
                      </button>
                    </div>
                  </div>
                </div>

                {/* Comments / Activity */}
                {feedTab === 'comments' ?
                <div className="space-y-3">
                    {displayedComments.map((comment) =>
                  <CommentThread
                    key={comment.id}
                    comment={comment}
                    onUpdate={handleUpdateComment}
                    onDelete={handleDeleteComment} />
                  )}
                    {displayedComments.length === 0 &&
                  <p className="text-sm text-slate-400 py-4">No comments yet.</p>
                  }
                  </div> :

                <div className="space-y-3">
                    {activitiesLoading &&
                  <p className="text-sm text-slate-400 py-4">Loading activity...</p>
                  }
                    {activitiesError &&
                  <p className="text-sm text-red-600 py-4">{activitiesError}</p>
                  }
                    {!activitiesLoading && !activitiesError && activities.length === 0 &&
                  <p className="text-sm text-slate-400 py-4">No activity recorded yet.</p>
                  }
                    {activities.map((entry) =>
                  <div key={entry.id} className="flex gap-3 items-start">
                        <div className="w-7 h-7 rounded-full bg-slate-100 flex items-center justify-center flex-shrink-0 mt-0.5">
                          <Activity className="w-3.5 h-3.5 text-slate-500" />
                        </div>
                        <div className="min-w-0">
                          <p className="text-sm text-slate-700">
                            <span className="font-medium text-slate-900">
                              {resolveActorName(entry, boardMembers)}
                            </span>{' '}
                            {describeActivity(entry)}
                          </p>
                          {entry.occurredAt &&
                      <p className="text-xs text-slate-400 mt-0.5">
                              {new Date(entry.occurredAt).toLocaleDateString('en-US', {
                          month: 'short',
                          day: 'numeric',
                          hour: 'numeric',
                          minute: '2-digit'
                        })}
                            </p>
                      }
                        </div>
                      </div>
                  )}
                  </div>
                }
              </div>
            </div>

            {/* Right Sidebar */}
            <div className="w-full md:w-48 flex-shrink-0 space-y-6">
              {/* Properties */}
              <div className="space-y-4">
                <div className="relative" ref={assigneePopupRef}>
                  <div className="text-xs font-semibold text-slate-500 uppercase tracking-wider mb-2">
                    Assignee
                  </div>
                  <div className="flex items-center gap-1.5">
                    {task.assignee ?
                    <div className="flex items-center gap-2 bg-slate-200/50 hover:bg-slate-200 p-1.5 rounded-md cursor-pointer transition-colors flex-1 min-w-0">
                        <MemberAvatar
                        user={task.assignee}
                        size="sm"
                        showTooltip={false} />
                      
                        <span className="text-sm font-medium text-slate-700 truncate">
                          {task.assignee.name}
                        </span>
                      </div> :

                    <div className="flex items-center gap-2 text-slate-500 text-sm font-medium px-1.5 py-1.5 flex-1">
                        <div className="w-6 h-6 rounded-full border border-dashed border-slate-400 flex items-center justify-center">
                          <Plus className="w-3 h-3" />
                        </div>
                        Unassigned
                      </div>
                    }
                    <button
                      onClick={() => {
                        setShowAssigneePopup((s) => !s);
                        setAssigneeSearchQuery('');
                      }}
                      title="Add assignee"
                      className="w-7 h-7 rounded-md bg-slate-200 hover:bg-slate-300 flex items-center justify-center text-slate-600 transition-colors flex-shrink-0">
                      
                      <Plus className="w-3.5 h-3.5" />
                    </button>
                  </div>

                  <AnimatePresence>
                    {showAssigneePopup &&
                    <motion.div
                      initial={{
                        opacity: 0,
                        y: -4,
                        scale: 0.98
                      }}
                      animate={{
                        opacity: 1,
                        y: 0,
                        scale: 1
                      }}
                      exit={{
                        opacity: 0,
                        y: -4,
                        scale: 0.98
                      }}
                      transition={{
                        duration: 0.12
                      }}
                      className="absolute right-0 top-full mt-2 w-64 bg-white border border-slate-200 rounded-lg shadow-xl z-20 overflow-hidden">
                      
                        <div className="p-2 border-b border-slate-100">
                          <input
                          type="text"
                          value={assigneeSearchQuery}
                          onChange={(e) => setAssigneeSearchQuery(e.target.value)}
                          placeholder="Search members..."
                          autoFocus
                          className="w-full px-3 py-1.5 border border-slate-200 rounded-md text-sm placeholder-slate-400 focus:outline-none focus:border-red-500 focus:ring-1 focus:ring-red-500" />
                        </div>
                        <div className="max-h-64 overflow-y-auto py-1">
                          {allUsers.map((u) => {
                          const isSelected = task.assignee?.id === u.id;
                          return (
                            <button
                              key={u.id}
                              onClick={() => handleUpdateAssignee(u)}
                              className="w-full flex items-center gap-2.5 px-3 py-2 hover:bg-slate-50 transition-colors text-left">
                              
                                <MemberAvatar
                                user={u}
                                size="sm"
                                showTooltip={false} />
                              
                                <span className="text-sm font-medium text-slate-700 flex-1 truncate">
                                  {u.name}
                                </span>
                                {isSelected &&
                              <span className="text-xs font-semibold text-red-600">
                                    Current
                                  </span>
                              }
                              </button>);

                        })}
                        </div>
                        <div className="border-t border-slate-100 p-1">
                          <button
                           onClick={handleRemoveAssignee}
                           className="w-full text-left px-3 py-1.5 text-xs font-medium text-slate-500 hover:bg-slate-50 hover:text-slate-700 rounded transition-colors">
                           
                             Remove assignee
                          </button>
                        </div>
                      </motion.div>
                    }
                  </AnimatePresence>
                </div>

                {/* Reporter */}
                <div>
                  <div className="text-xs font-semibold text-slate-500 uppercase tracking-wider mb-2">
                    Reporter
                  </div>
                  <div className="flex items-center gap-2 bg-slate-200/50 p-1.5 rounded-md">
                    <MemberAvatar
                      user={task.reporter}
                      size="sm"
                      showTooltip={false} />
                    
                    <span className="text-sm font-medium text-slate-700 truncate">
                      {task.reporter.name}
                    </span>
                  </div>
                </div>

                <div className="relative" ref={labelPopupRef}>
                  <div className="text-xs font-semibold text-slate-500 uppercase tracking-wider mb-2">
                    Labels
                  </div>
                  <div className="flex flex-wrap gap-1.5">
                    {labels.map((label) =>
                    <LabelPill key={label.id} label={label} size="md" />
                    )}
                    <button
                      onClick={() => setShowLabelMenu((value) => !value)}
                      className="w-6 h-6 rounded bg-slate-200 hover:bg-slate-300 flex items-center justify-center text-slate-600 transition-colors"
                      title="Edit labels">
                      <Plus className="w-3.5 h-3.5" />
                    </button>
                  </div>
                  <AnimatePresence>
                    {showLabelMenu &&
                    <motion.div
                      initial={{ opacity: 0, y: -4, scale: 0.98 }}
                      animate={{ opacity: 1, y: 0, scale: 1 }}
                      exit={{ opacity: 0, y: -4, scale: 0.98 }}
                      transition={{ duration: 0.12 }}
                      className="absolute right-0 top-full z-20 mt-2 w-56 overflow-hidden rounded-lg border border-slate-200 bg-white shadow-xl">
                      <div className="border-b border-slate-100 px-3 py-2 text-xs font-semibold uppercase tracking-wider text-slate-500">
                        Task labels
                      </div>
                      <div className="max-h-60 overflow-y-auto p-1">
                        {availableLabels.length === 0 ?
                        <div className="px-3 py-2 text-sm text-slate-500">No labels on this board.</div> :
                        availableLabels.map((label) => {
                          const selected = labels.some((item) => item.id === label.id);
                          return (
                            <button
                              key={label.id}
                              onClick={() => handleToggleLabel(label)}
                              className="flex w-full items-center justify-between gap-2 rounded-md px-2 py-2 text-left text-sm text-slate-700 hover:bg-slate-50">
                              <LabelPill label={label} size="md" />
                              {selected &&
                              <span className="text-xs font-semibold text-red-600">Added</span>
                              }
                            </button>
                          );
                        })
                        }
                      </div>
                    </motion.div>
                    }
                  </AnimatePresence>
                </div>

                <div className="relative" ref={priorityPopupRef}>
                  <div className="text-xs font-semibold text-slate-500 uppercase tracking-wider mb-2">
                    Priority
                  </div>
                  <button
                    onClick={() => setShowPriorityMenu((value) => !value)}
                    disabled={savingProperty}
                    title="Change priority"
                    className="flex items-center rounded-md px-1 py-1 -ml-1 hover:bg-slate-200/60 disabled:opacity-60 transition-colors">
                    <PriorityBadge priority={task.priority} showLabel />
                  </button>
                  <AnimatePresence>
                    {showPriorityMenu &&
                    <motion.div
                      initial={{ opacity: 0, y: -4, scale: 0.98 }}
                      animate={{ opacity: 1, y: 0, scale: 1 }}
                      exit={{ opacity: 0, y: -4, scale: 0.98 }}
                      transition={{ duration: 0.12 }}
                      className="absolute right-0 top-full z-20 mt-2 w-44 overflow-hidden rounded-lg border border-slate-200 bg-white shadow-xl">
                      <div className="border-b border-slate-100 px-3 py-2 text-xs font-semibold uppercase tracking-wider text-slate-500">
                        Set priority
                      </div>
                      <div className="p-1">
                        {PRIORITY_OPTIONS.map((option) => {
                          const selected = task.priority === option;
                          return (
                            <button
                              key={option}
                              onClick={() => handleUpdatePriority(option)}
                              className="flex w-full items-center justify-between gap-2 rounded-md px-2 py-2 text-left hover:bg-slate-50">
                              <PriorityBadge priority={option} showLabel />
                              {selected &&
                              <span className="text-xs font-semibold text-red-600">Current</span>
                              }
                            </button>
                          );
                        })}
                      </div>
                    </motion.div>
                    }
                  </AnimatePresence>
                </div>

                <div>
                  <div className="text-xs font-semibold text-slate-500 uppercase tracking-wider mb-2">
                    Due Date
                  </div>
                  <input
                    type="date"
                    value={toDateInputValue(task.dueDate)}
                    disabled={savingProperty}
                    min={(() => {
                      const today = new Date();
                      const year = today.getFullYear();
                      const month = String(today.getMonth() + 1).padStart(2, '0');
                      const day = String(today.getDate()).padStart(2, '0');
                      return `${year}-${month}-${day}`;
                    })()}
                    onChange={(e) => handleUpdateDueDate(e.target.value)}
                    className="w-full text-sm font-medium text-slate-700 bg-slate-200/50 hover:bg-slate-200 px-2 py-1.5 rounded-md border border-transparent focus:border-red-400 focus:bg-white focus:outline-none focus:ring-1 focus:ring-red-200 disabled:opacity-60 transition-colors" />
                </div>

                {task.storyPoints &&
                <div>
                    <div className="text-xs font-semibold text-slate-500 uppercase tracking-wider mb-2">
                      Story Points
                    </div>
                    <div className="w-8 h-8 bg-red-100 text-red-700 font-bold rounded-full flex items-center justify-center text-sm">
                      {task.storyPoints}
                    </div>
                  </div>
                }

              </div>

              <hr className="border-slate-200" />

              {/* Actions */}
              <div>
                <div className="text-xs font-semibold text-slate-500 uppercase tracking-wider mb-2">
                  Actions
                </div>
                <div className="space-y-1.5">
                  <button
                    onClick={() => setShowDeleteConfirm(true)}
                    className="w-full flex items-center gap-2 px-3 py-1.5 text-sm font-medium text-rose-700 bg-rose-50 hover:bg-rose-100 rounded-md transition-colors">

                    <Trash2 className="w-4 h-4" /> Delete
                  </button>
                </div>
              </div>
            </div>
          </div>
        </motion.div>
      </motion.div>
      </AnimatePresence>

      <ConfirmDialog
        open={showDeleteConfirm}
        title={`Delete "${task.title}"?`}
        description="This action cannot be undone. The task and all its comments and attachments will be permanently removed."
        confirmLabel="Delete task"
        onConfirm={async () => {
          setDetailError(null);
          try {
            await onDeleteTask?.(task.id);
            setShowDeleteConfirm(false);
            onClose();
          } catch (error) {
            setDetailError(error instanceof Error ? error.message : 'Unable to delete task.');
            setShowDeleteConfirm(false);
          }
        }}
        onCancel={() => setShowDeleteConfirm(false)} />
    </>);

}
