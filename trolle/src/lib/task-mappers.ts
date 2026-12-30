import type { ChecklistItem, Comment, Label, Priority, Task, User } from '@/types/board';
import type { TaskChecklistResponse, TaskCommentResponse, TaskLabelResponse, TaskResponse, UserResponse } from '@/lib/api/types';

const labelColors: Label['color'][] = ['emerald', 'sky', 'amber', 'rose', 'violet', 'slate'];

export function priorityFromApi(priority: string): Priority {
  const normalized = priority.toUpperCase();
  if (normalized === 'LOW') return 'Low';
  if (normalized === 'HIGH') return 'High';
  if (normalized === 'URGENT') return 'Urgent';
  return 'Medium';
}

export function priorityToApi(priority: Priority) {
  return priority.toUpperCase() as 'LOW' | 'MEDIUM' | 'HIGH' | 'URGENT';
}

export function userFromId(userId?: string | null, fallbackName?: string | null, avatarUrl?: string | null): User | undefined {
  if (!userId) return undefined;
  const name = fallbackName || `User ${userId.slice(0, 6)}`;
  return {
    id: userId,
    name,
    avatar: avatarUrl || `https://ui-avatars.com/api/?name=${encodeURIComponent(name)}&background=fee2e2&color=b91c1c`,
  };
}

export function currentUserToMember(user: UserResponse | null): User {
  const name = user?.profile?.displayName || user?.email?.split('@')[0] || 'Current user';
  return {
    id: user?.id || 'me',
    name,
    avatar: user?.profile?.avatarUrl || `https://ui-avatars.com/api/?name=${encodeURIComponent(name)}&background=fee2e2&color=b91c1c`,
  };
}

export function labelFromApi(label: TaskLabelResponse): Label {
  const hash = [...label.id].reduce((sum, char) => sum + char.charCodeAt(0), 0);
  return {
    id: label.id,
    name: label.name,
    color: labelColors[hash % labelColors.length],
  };
}

export function checklistFromApi(item: TaskChecklistResponse): ChecklistItem {
  return {
    id: item.id,
    title: item.title,
    isDone: item.done,
  };
}

export function commentFromApi(comment: TaskCommentResponse): Comment {
  return {
    id: comment.id,
    author: userFromId(comment.authorId, comment.authorName, comment.authorAvatar) ?? {
      id: comment.authorId,
      name: comment.authorName,
      avatar: `https://ui-avatars.com/api/?name=${encodeURIComponent(comment.authorName)}&background=fee2e2&color=b91c1c`,
    },
    content: comment.content,
    createdAt: comment.createdAt,
    isEdited: comment.edited,
    replies: comment.replies?.map(commentFromApi) ?? [],
  };
}

export function taskFromApi(
  task: TaskResponse,
  currentUser: User,
  comments: Comment[] = [],
  checklist: ChecklistItem[] = [],
  boardMembers: User[] = []
): Task {
  let assignee = userFromId(task.assigneeId);
  if (task.assigneeId && boardMembers.length > 0) {
    const matched = boardMembers.find((m) => m.id === task.assigneeId);
    if (matched) {
      assignee = matched;
    }
  }

  let reporter = userFromId(task.createdBy) ?? currentUser;
  if (task.createdBy && boardMembers.length > 0) {
    const matched = boardMembers.find((m) => m.id === task.createdBy);
    if (matched) {
      reporter = matched;
    }
  }

  return {
    id: task.id,
    columnId: task.columnId,
    title: task.title,
    description: task.description ?? undefined,
    labels: task.labels.map(labelFromApi),
    priority: priorityFromApi(task.priority),
    dueDate: task.dueDate ?? undefined,
    startDate: task.startDate ?? undefined,
    assignee,
    reporter,
    watchers: [],
    blockedReason: task.blocked ? task.blockedReason ?? 'Blocked' : undefined,
    attachmentsCount: 0,
    comments,
    checklist,
    storyPoints: task.storyPoints ?? undefined,
    createdAt: task.createdAt ?? undefined,
  };
}
