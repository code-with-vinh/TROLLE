export type ApiResponse<T> = {
  status: number;
  message: string;
  data?: T;
  timestamp?: string;
};

export type AuthTokenResponse = {
  tokenType: string;
  accessToken: string;
  accessTokenExpiresAt: string;
  refresh_token: string;
  refreshTokenExpiresAt: string;
};

export type UserProfileResponse = {
  userId: string;
  displayName: string;
  fullName?: string | null;
  avatarUrl?: string | null;
  bio?: string | null;
  jobTitle?: string | null;
  phoneNumber?: string | null;
  timezone?: string | null;
  locale?: string | null;
  onboardedAt?: string | null;
  updatedAt?: string | null;
};

export type UserResponse = {
  id: string;
  email: string;
  role: string;
  active: boolean;
  emailVerified: boolean;
  lastLoginAt?: string | null;
  deletedAt?: string | null;
  createdAt: string;
  updatedAt: string;
  profile?: UserProfileResponse | null;
};

export type PublicUserResponse = {
  id: string;
  email?: string | null;
  displayName?: string | null;
  fullName?: string | null;
  avatarUrl?: string | null;
  bio?: string | null;
  jobTitle?: string | null;
};

export type UserSearchResponse = {
  id: string;
  email: string;
  displayName?: string | null;
  fullName?: string | null;
  avatarUrl?: string | null;
};

export type AuthMessageResponse = {
  message?: string;
};

export type AutomationTriggerType = 'TASK_CREATED' | 'TASK_MOVED_TO_DONE';
export type AutomationActionType = 'ASSIGN_TO_CREATOR' | 'COMPLETE_CHECKLIST';

export type AutomationRuleResponse = {
  id: string;
  boardId: string;
  name: string;
  triggerType: AutomationTriggerType;
  actionType: AutomationActionType;
  active: boolean;
  createdAt?: string | null;
};

export type CreateAutomationRulePayload = {
  boardId: string;
  name: string;
  triggerType: AutomationTriggerType;
  actionType: AutomationActionType;
  active?: boolean;
};

export type UpdateAutomationRulePayload = Partial<{
  name: string;
  triggerType: AutomationTriggerType;
  actionType: AutomationActionType;
  active: boolean;
}>;

export type CustomFieldType = 'TEXT' | 'NUMBER' | 'DATE' | 'DROPDOWN';

export type CustomFieldResponse = {
  id: string;
  boardId: string;
  name: string;
  type: CustomFieldType;
  options: string[];
  showOnCard: boolean;
  position: number;
  createdAt?: string | null;
};

export type TaskCustomFieldValueResponse = {
  fieldId: string;
  name: string;
  type: CustomFieldType;
  options: string[];
  showOnCard: boolean;
  value?: string | null;
};

export type CreateCustomFieldPayload = {
  boardId: string;
  name: string;
  type: CustomFieldType;
  options?: string[];
  showOnCard?: boolean;
};

export type UpdateCustomFieldPayload = Partial<{
  name: string;
  type: CustomFieldType;
  options: string[];
  showOnCard: boolean;
}>;

export type TwoFactorStatusResponse = {
  enabled: boolean;
  confirmedAt?: string | null;
};

export type TwoFactorSetupResponse = {
  secret: string;
  qrCodeDataUri: string;
  otpauthUri: string;
};

export type TwoFactorRecoveryCodesResponse = {
  recoveryCodes: string[];
};

export type AuditLogResponse = {
  id: string;
  action: string;
  detail?: string | null;
  ipAddress?: string | null;
  createdAt?: string | null;
};

export type SessionResponse = {
  id: string;
  deviceInfo?: string | null;
  ipAddress?: string | null;
  createdAt?: string | null;
  expiresAt?: string | null;
};

export type UpdateUserProfilePayload = {
  displayName: string;
  fullName?: string;
  bio?: string;
  jobTitle?: string;
  phoneNumber?: string;
  timezone?: string;
  locale?: string;
};

export type TaskPriority = 'NONE' | 'LOW' | 'MEDIUM' | 'HIGH' | 'URGENT';

export type TaskLabelResponse = {
  id: string;
  boardId: string;
  name: string;
  color: string;
  createdAt?: string | null;
};

export type TaskResponse = {
  id: string;
  boardId: string;
  columnId: string;
  title: string;
  description?: string | null;
  position: string;
  priority: TaskPriority;
  startDate?: string | null;
  dueDate?: string | null;
  estimatedHours?: number | null;
  actualHours?: number | null;
  assigneeId?: string | null;
  createdBy: string;
  storyPoints?: number | null;
  blocked: boolean;
  blockedReason?: string | null;
  deletedAt?: string | null;
  createdAt?: string | null;
  updatedAt?: string | null;
  labels: TaskLabelResponse[];
  checklistDone: number;
  checklistTotal: number;
  watcherCount: number;
};

export type CreateTaskPayload = {
  boardId: string;
  columnId: string;
  title: string;
  description?: string;
  priority?: TaskPriority;
  dueDate?: string;
  assigneeId?: string;
  storyPoints?: number;
  blocked?: boolean;
  blockedReason?: string;
};

export type UpdateTaskPayload = Partial<{
  title: string;
  description: string;
  priority: TaskPriority;
  dueDate: string;
  storyPoints: number;
  blocked: boolean;
  blockedReason: string;
}>;

export type TaskCommentResponse = {
  id: string;
  taskId: string;
  parentId?: string | null;
  authorId: string;
  authorName: string;
  authorAvatar?: string | null;
  content: string;
  edited: boolean;
  createdAt: string;
  updatedAt?: string | null;
  replies: TaskCommentResponse[];
};

export type TaskChecklistResponse = {
  id: string;
  taskId: string;
  title: string;
  done: boolean;
  position: number;
  assigneeId?: string | null;
  dueDate?: string | null;
  createdAt?: string | null;
  updatedAt?: string | null;
};

// ─────────────────────────────────────────────────────────────
// Board service
// ─────────────────────────────────────────────────────────────

export type BoardVisibility = 'PRIVATE' | 'LINK' | 'PUBLIC';
export type BoardBackgroundType = 'COLOR' | 'IMAGE';
export type BoardMemberRole = 'OWNER' | 'ADMIN' | 'MEMBER';

export type BoardResponse = {
  id: string;
  title: string;
  description?: string | null;
  boardCode: string;
  visibility: BoardVisibility;
  ownerId: string;
  backgroundType: BoardBackgroundType;
  backgroundValue?: string | null;
  defaultAssigneeId?: string | null;
  archived: boolean;
  archivedAt?: string | null;
  archivedBy?: string | null;
  favorite?: boolean;
  createdAt?: string | null;
  updatedAt?: string | null;
};

export type CreateBoardPayload = {
  title: string;
  description?: string;
  visibility?: BoardVisibility;
  backgroundType?: BoardBackgroundType;
  backgroundValue?: string;
  seedColumns?: string[];
};

export type UpdateBoardPayload = Partial<{
  title: string;
  description: string;
  visibility: BoardVisibility;
  backgroundType: BoardBackgroundType;
  backgroundValue: string;
}>;

export type ColumnResponse = {
  id: string;
  boardId: string;
  title: string;
  position: string;
  color?: string | null;
  wipLimit?: number | null;
  isDoneColumn: boolean;
  createdAt?: string | null;
  updatedAt?: string | null;
};

export type CreateColumnPayload = {
  title: string;
  color?: string;
  wipLimit?: number;
  isDoneColumn?: boolean;
};

export type UpdateColumnPayload = Partial<CreateColumnPayload>;

export type MoveColumnPayload = {
  previousColumnId?: string | null;
  nextColumnId?: string | null;
};

export type BoardMemberResponse = {
  id: string;
  boardId: string;
  userId: string;
  role: BoardMemberRole;
  joinMethod: string;
  invitedBy?: string | null;
  joinedAt?: string | null;
};

export type BoardInvitationResponse = {
  id: string;
  boardId: string;
  email: string;
  role: BoardMemberRole;
  status: string;
  invitedBy?: string | null;
  expiresAt?: string | null;
  createdAt?: string | null;
};

export type BoardPermissionResponse = {
  boardId: string;
  userId: string;
  role?: string | null;
  allowed: boolean;
};

// ─────────────────────────────────────────────────────────────
// Notification service
// ─────────────────────────────────────────────────────────────

export type NotificationActor = {
  id?: string | null;
  name?: string | null;
};

export type NotificationReference = {
  type?: string | null;
  id?: string | null;
  boardId?: string | null;
};

export type NotificationResponse = {
  id: string;
  type: string;
  title: string;
  message: string;
  actor?: NotificationActor | null;
  reference?: NotificationReference | null;
  metadata?: Record<string, unknown> | null;
  isRead: boolean;
  readAt?: string | null;
  emailSent: boolean;
  emailSentAt?: string | null;
  createdAt?: string | null;
};

export type NotificationPageResponse = {
  content: NotificationResponse[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
};

export type NotificationPreferenceResponse = {
  notifType: string;
  inAppEnabled: boolean;
  emailEnabled: boolean;
  pushEnabled: boolean;
};

export type UpdateNotificationPreferencesPayload = {
  preferences: {
    notifType: string;
    inAppEnabled: boolean;
    emailEnabled: boolean;
    pushEnabled: boolean;
  }[];
};

// ─────────────────────────────────────────────────────────────
// Task service – additional shapes
// ─────────────────────────────────────────────────────────────

export type TaskWatcherResponse = {
  taskId: string;
  userId: string;
  createdAt?: string | null;
};

export type TaskAttachmentResponse = {
  id: string;
  taskId: string;
  fileName: string;
  fileUrl: string;
  fileSize?: number | null;
  uploadedBy: string;
  createdAt?: string | null;
};

export type TaskActivityResponse = {
  id: string;
  taskId: string;
  boardId: string;
  actorId: string;
  actorName?: string | null;
  action: string;
  oldValue?: Record<string, unknown> | null;
  newValue?: Record<string, unknown> | null;
  occurredAt?: string | null;
};

export type BoardAnalyticsResponse = {
  totalTasks: number;
  blockedTasks: number;
  overdueTasks: number;
  totalStoryPoints: number;
  throughput: { date: string; count: number }[];
  priorityDistribution: { key: string; count: number }[];
};

export type SpringPageResponse<T> = {
  content: T[];
  number: number;
  size: number;
  totalElements: number;
  totalPages: number;
  first?: boolean;
  last?: boolean;
};
