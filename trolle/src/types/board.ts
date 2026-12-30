export type User = {
  id: string;
  name: string;
  avatar: string;
};

export type Label = {
  id: string;
  name: string;
  color: 'emerald' | 'sky' | 'amber' | 'rose' | 'violet' | 'slate';
};

export type Priority = 'Low' | 'Medium' | 'High' | 'Urgent';

/**
 * The canonical priority order, most urgent first. Every list that shows or offers
 * priorities reads from here so pickers, filters, legends and sorting never disagree.
 */
export const PRIORITIES: readonly Priority[] = ['Urgent', 'High', 'Medium', 'Low'];

/** Sort rank derived from {@link PRIORITIES}: 0 is the most urgent. */
export const PRIORITY_RANK: Record<Priority, number> = PRIORITIES.reduce(
  (acc, priority, index) => ({ ...acc, [priority]: index }),
  {} as Record<Priority, number>,
);

export type ChecklistItem = {
  id: string;
  title: string;
  isDone: boolean;
};

export type Comment = {
  id: string;
  author: User;
  content: string;
  createdAt: string;
  isEdited?: boolean;
  replies?: Comment[];
};

export type Activity = {
  id: string;
  actor: User;
  action: string;
  createdAt: string;
};

export type Task = {
  id: string;
  columnId: string;
  title: string;
  description?: string;
  labels: Label[];
  priority: Priority;
  dueDate?: string;
  startDate?: string;
  assignee?: User;
  reporter: User;
  watchers: User[];
  blockedReason?: string;
  coverColor?: string;
  coverImage?: string;
  attachmentsCount: number;
  comments: Comment[];
  checklist: ChecklistItem[];
  storyPoints?: number;
  createdAt?: string;
};

export type Column = {
  id: string;
  title: string;
  wipLimit?: number;
  isDone?: boolean;
};

export type Board = {
  id: string;
  title: string;
  coverColor: string;
  isStarred: boolean;
  lastActive: string;
  members: User[];
  boardCode?: string;
  isArchived?: boolean;
  ownerId?: string;
};


export type Notification = {
  id: string;
  actor: User;
  action: string;
  target: string;
  type: 'TASK_ASSIGNED' | 'USER_MENTIONED' | 'TASK_MOVED' | 'TASK_CREATED';
  createdAt: string;
  isRead: boolean;
  boardId: string;
};

export type Session = {
  id: string;
  device: string;
  ip: string;
  lastUsed: string;
  isCurrent?: boolean;
};

export type Invitation = {
  id: string;
  email: string;
  role: 'ADMIN' | 'MEMBER';
  invitedBy: User;
  expiresAt: string;
  status: 'PENDING' | 'EXPIRED';
};

export function isPriority(value: unknown): value is Priority {
  return typeof value === 'string' && ['Low', 'Medium', 'High', 'Urgent'].includes(value);
}

export function isTask(value: unknown): value is Task {
  if (!value || typeof value !== 'object') return false;
  const t = value as Record<string, unknown>;
  return typeof t.id === 'string' && typeof t.columnId === 'string' && typeof t.title === 'string';
}
