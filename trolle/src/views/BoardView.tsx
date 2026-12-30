import React, { useCallback, useEffect, useMemo, useState, useRef } from 'react';
import { useQueryClient } from '@tanstack/react-query';
import { motion, AnimatePresence } from 'framer-motion';
import { useParams, useSearchParams } from '@/lib/navigation';
import { BoardColumn } from '../components/BoardColumn';
import { TaskDetailPanel } from '../components/TaskDetailPanel';
import { BoardFilterBar, FilterState } from '../components/BoardFilterBar';
import { BoardHeader } from '../components/BoardHeader';
import { BoardCalendar } from './BoardCalendar';
import { BoardInsights } from './BoardInsights';
import { BoardActivity } from './BoardActivity';
import { AutomationBuilder } from './AutomationBuilder';
import { CustomFieldsManager } from './CustomFieldsManager';
import { BoardMembers } from './BoardMembers';
import { Task, Column, PRIORITY_RANK } from '@/types/board';
import { Plus, X } from 'lucide-react';
import { createTask, deleteTask, moveTask, reorderTask, updateTask, addLabelToTask } from '@/lib/api/tasks';
import {
  createColumn as apiCreateColumn,
  moveColumn as apiMoveColumn,
  deleteColumn as apiDeleteColumn,
  updateColumn as apiUpdateColumn,
} from '@/lib/api/boards';
import { useCurrentUser } from '@/hooks/useCurrentUser';
import { getPublicUser } from '@/lib/api/users';
import { currentUserToMember, priorityToApi, taskFromApi } from '@/lib/task-mappers';
import { useBoardTasks, useBoardColumns, useBoardDetails, useBoardMembers, boardKeys } from '@/hooks/useBoardData';
import { Board, User, Label } from '@/types/board';

type ApiColumnLite = { id: string; title: string; wipLimit?: number | null; isDoneColumn: boolean };

function columnFromApi(col: ApiColumnLite): Column {
  return {
    id: col.id,
    title: col.title,
    wipLimit: col.wipLimit ?? undefined,
    isDone: col.isDoneColumn,
  };
}
export function BoardView() {
  const params = useParams();
  const boardId = typeof params.id === 'string' ? params.id : '';
  const [searchParams] = useSearchParams();
  const activeTab = searchParams.get('tab') || 'board';
  const queryClient = useQueryClient();
  const { user: currentUser } = useCurrentUser();
  const currentMember = useMemo(() => currentUserToMember(currentUser), [currentUser]);
  const [selectedTask, setSelectedTask] = useState<Task | null>(null);

  const { data: apiTasks, isLoading: isLoadingTasks, error: queryTaskError } = useBoardTasks(boardId);
  const { data: apiColumns, isLoading: isLoadingColumns, error: queryColumnError } = useBoardColumns(boardId);
  const { data: boardResponse } = useBoardDetails(boardId);
  const { data: membersResponse } = useBoardMembers(boardId);

  const [memberProfiles, setMemberProfiles] = useState<Record<string, User>>({});

  useEffect(() => {
    if (!membersResponse) return;
    let cancelled = false;
    const fetchProfiles = async () => {
      const profiles: Record<string, User> = {};
      if (currentMember) {
        profiles[currentMember.id] = currentMember;
      }
      await Promise.all(
        membersResponse.map(async (m) => {
          if (currentMember && m.userId === currentMember.id) {
            return;
          }
          try {
            const u = await getPublicUser(m.userId);
            const name = u.displayName || u.fullName || u.email || `User ${m.userId.slice(0, 6)}`;
            profiles[m.userId] = {
              id: m.userId,
              name,
              avatar: u.avatarUrl || `https://ui-avatars.com/api/?name=${encodeURIComponent(name)}&background=fee2e2&color=b91c1c`,
            };
          } catch (err) {
            console.error('Failed to load profile for user:', m.userId, err);
            const fallbackName = `User ${m.userId.slice(0, 6)}`;
            profiles[m.userId] = {
              id: m.userId,
              name: fallbackName,
              avatar: `https://ui-avatars.com/api/?name=${encodeURIComponent(fallbackName)}&background=fee2e2&color=b91c1c`,
            };
          }
        })
      );
      if (!cancelled) {
        setMemberProfiles(profiles);
      }
    };
    fetchProfiles();
    return () => {
      cancelled = true;
    };
  }, [membersResponse, currentMember]);

  const boardMembers = useMemo<User[]>(() => {
    if (!membersResponse) return [];
    return membersResponse.map((m) => {
      if (memberProfiles[m.userId]) {
        return memberProfiles[m.userId];
      }
      if (currentMember && m.userId === currentMember.id) {
        return currentMember;
      }
      const name = `User ${m.userId.slice(0, 6)}`;
      return {
        id: m.userId,
        name,
        avatar: `https://ui-avatars.com/api/?name=${encodeURIComponent(name)}&background=fee2e2&color=b91c1c`,
      };
    });
  }, [membersResponse, memberProfiles, currentMember]);

  const board = useMemo<Board | null>(() => {
    if (!boardResponse) return null;
    return {
      id: boardResponse.id,
      title: boardResponse.title,
      coverColor: 'bg-red-500',
      isStarred: boardResponse.favorite ?? false,
      lastActive: '',
      members: boardMembers,
      boardCode: boardResponse.boardCode,
      ownerId: boardResponse.ownerId,
    };
  }, [boardResponse, boardMembers]);


  // Column state
  const [columns, setColumns] = useState<Column[]>([]);
  const [columnError, setColumnError] = useState<string | null>(null);
  // Tasks state (local copy for DnD)
  const [localTasks, setLocalTasks] = useState<Task[]>([]);
  const [loadingTasks, setLoadingTasks] = useState(true);
  const [taskError, setTaskError] = useState<string | null>(null);
  // Filter state
  const [filters, setFilters] = useState<FilterState>({
    assignees: [],
    labels: [],
    priorities: [],
    dueDate: null,
    sortBy: 'manual'
  });
  // Distinct labels currently applied on the board's tasks, used for the filter dropdown.
  const boardLabels = useMemo(() => {
    const byId = new Map<string, Label>();
    for (const t of localTasks) {
      for (const l of t.labels ?? []) {
        if (!byId.has(l.id)) byId.set(l.id, l);
      }
    }
    return Array.from(byId.values());
  }, [localTasks]);
  // Add list composer state
  const [isAddingList, setIsAddingList] = useState(false);
  const [newListTitle, setNewListTitle] = useState('');
  const addListInputRef = useRef<HTMLInputElement>(null);
  const addListContainerRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    if (apiTasks) {
      setLocalTasks(apiTasks.map((item) => taskFromApi(item, currentMember, [], [], boardMembers)));
      setTaskError(null);
    }
  }, [apiTasks, currentMember, boardMembers]);

  useEffect(() => {
    if (apiColumns) {
      setColumns(apiColumns.map(columnFromApi));
      setColumnError(null);
    }
  }, [apiColumns]);

  useEffect(() => {
    setLoadingTasks(isLoadingTasks || isLoadingColumns);
  }, [isLoadingTasks, isLoadingColumns]);

  useEffect(() => {
    if (queryTaskError) {
      setTaskError(queryTaskError instanceof Error ? queryTaskError.message : 'Unable to load tasks.');
    }
  }, [queryTaskError]);

  useEffect(() => {
    if (queryColumnError) {
      setColumnError(queryColumnError instanceof Error ? queryColumnError.message : 'Unable to load columns.');
    }
  }, [queryColumnError]);
  useEffect(() => {
    if (isAddingList) {
      addListInputRef.current?.focus();
    }
  }, [isAddingList]);
  useEffect(() => {
    function handleClickOutside(e: MouseEvent) {
      if (
        addListContainerRef.current &&
        !addListContainerRef.current.contains(e.target as Node)) {
        if (!newListTitle.trim()) {
          setIsAddingList(false);
        }
      }
    }
    if (isAddingList) {
      document.addEventListener('mousedown', handleClickOutside);
      return () => document.removeEventListener('mousedown', handleClickOutside);
    }
  }, [isAddingList, newListTitle]);
  const handleAddList = async () => {
    const title = newListTitle.trim();
    if (!title) return;
    setNewListTitle('');
    try {
      const created = await apiCreateColumn(boardId, { title });
      setColumns((prev) => [...prev, columnFromApi(created)]);
      setColumnError(null);
      // Invalidate columns cache so reload shows fresh data from DB
      queryClient.invalidateQueries({ queryKey: boardKeys.columns(boardId) });
    } catch (error) {
      // Fallback: keep a local column so the user isn't blocked offline.
      setColumns((prev) => [...prev, { id: `col-${Date.now()}`, title }]);
      setColumnError(error instanceof Error ? error.message : 'Unable to create list on server.');
    }
    addListInputRef.current?.focus();
  };
  const handleCopyColumn = (columnToCopy: Column) => {
    const index = columns.findIndex((c) => c.id === columnToCopy.id);
    if (index === -1) return;
    const newColumn: Column = {
      ...columnToCopy,
      id: `col-${Date.now()}`,
      title: `${columnToCopy.title} (copy)`
    };
    const newColumns = [...columns];
    newColumns.splice(index + 1, 0, newColumn);
    setColumns(newColumns);
  };
  const handleMoveColumn = async (
    columnToMove: Column,
    direction: 'left' | 'right' | 'start' | 'end') => {
    const index = columns.findIndex((c) => c.id === columnToMove.id);
    if (index === -1) return;
    const previousColumns = columns;
    const newColumns = [...columns];
    newColumns.splice(index, 1); // remove
    let newIndex = index;
    if (direction === 'left') newIndex = Math.max(0, index - 1); else
      if (direction === 'right')
        newIndex = Math.min(columns.length - 1, index + 1); else
        if (direction === 'start') newIndex = 0; else
          if (direction === 'end') newIndex = columns.length - 1;
    newColumns.splice(newIndex, 0, columnToMove); // insert
    setColumns(newColumns);

    const previousColumnId = newColumns[newIndex - 1]?.id ?? null;
    const nextColumnId = newColumns[newIndex + 1]?.id ?? null;
    try {
      await apiMoveColumn(boardId, columnToMove.id, { previousColumnId, nextColumnId });
      setColumnError(null);
    } catch (error) {
      setColumns(previousColumns);
      setColumnError(error instanceof Error ? error.message : 'Unable to reorder list.');
    }
  };
  /**
   * Keo tha cot: chen cot dang keo vao truoc/sau cot dich, cap nhat lac quan roi
   * goi API sap xep bang cap hang xom moi. That bai thi tra lai thu tu cu.
   */
  const handleColumnDrop = async (
    draggedColumnId: string,
    targetColumnId: string,
    before: boolean) => {
    if (draggedColumnId === targetColumnId) return;
    const moving = columns.find((c) => c.id === draggedColumnId);
    if (!moving) return;
    const previousColumns = columns;
    const without = columns.filter((c) => c.id !== draggedColumnId);
    let insertAt = without.findIndex((c) => c.id === targetColumnId);
    if (insertAt === -1) return;
    if (!before) insertAt += 1;
    const newColumns = [...without.slice(0, insertAt), moving, ...without.slice(insertAt)];
    setColumns(newColumns);

    const newIndex = newColumns.findIndex((c) => c.id === draggedColumnId);
    const previousColumnId = newColumns[newIndex - 1]?.id ?? null;
    const nextColumnId = newColumns[newIndex + 1]?.id ?? null;
    try {
      await apiMoveColumn(boardId, draggedColumnId, { previousColumnId, nextColumnId });
      setColumnError(null);
      queryClient.invalidateQueries({ queryKey: boardKeys.columns(boardId) });
    } catch (error) {
      setColumns(previousColumns);
      setColumnError(error instanceof Error ? error.message : 'Unable to reorder list.');
    }
  };
  /**
   * Dat lai task vao dung khe giua hai hang xom trong danh sach cuc bo, de giao dien
   * nhay ngay truoc khi server tra ve. Thu tu that van do server quyet dinh qua position.
   */
  const spliceTaskInto = (
  tasks: Task[],
  taskId: string,
  targetColumnId: string,
  neighbours?: {previousTaskId: string | null;nextTaskId: string | null;}) =>
  {
    const moving = tasks.find((t) => t.id === taskId);
    if (!moving) return tasks;
    const rest = tasks.filter((t) => t.id !== taskId);
    const moved = { ...moving, columnId: targetColumnId };
    if (!neighbours) return [...rest, moved];

    const anchorId = neighbours.previousTaskId ?? neighbours.nextTaskId;
    const anchorIndex = anchorId ? rest.findIndex((t) => t.id === anchorId) : -1;
    if (anchorIndex === -1) return [...rest, moved];

    const insertAt = neighbours.previousTaskId ? anchorIndex + 1 : anchorIndex;
    return [...rest.slice(0, insertAt), moved, ...rest.slice(insertAt)];
  };

  const handleTaskDrop = async (
  taskId: string,
  targetColumnId: string,
  neighbours?: {previousTaskId: string | null;nextTaskId: string | null;}) =>
  {
    const previousTasks = localTasks;
    const moving = localTasks.find((t) => t.id === taskId);
    if (!moving) return;
    const isSameColumn = moving.columnId === targetColumnId;

    setLocalTasks((prev) => spliceTaskInto(prev, taskId, targetColumnId, neighbours));
    try {
      // Cung cot thi chi doi thu tu; khac cot moi can chuyen cot.
      const updated = isSameColumn && neighbours ?
      await reorderTask(taskId, neighbours) :
      await moveTask(taskId, targetColumnId, neighbours);
      const mapped = taskFromApi(updated, currentMember, [], [], boardMembers);
      setLocalTasks((prev) => prev.map((task) => task.id === taskId ? { ...task, ...mapped } : task));
      setSelectedTask((current) => current?.id === taskId ? { ...current, ...mapped } : current);
      setTaskError(null);
      queryClient.invalidateQueries({ queryKey: boardKeys.tasks(boardId) });
    } catch (error) {
      setLocalTasks(previousTasks);
      setTaskError(error instanceof Error ? error.message : 'Unable to move task.');
    }
  };
  const handleCreateTask = async (columnId: string, taskData: any) => {
    const created = await createTask({
      boardId,
      columnId,
      title: taskData.title,
      description: taskData.description,
      priority: priorityToApi(taskData.priority),
      dueDate: taskData.dueDate ? (() => {
        const d = new Date(taskData.dueDate);
        return isNaN(d.getTime()) ? undefined : d.toISOString();
      })() : undefined,
      assigneeId: taskData.assignee?.id,
    });

    if (taskData.labels && taskData.labels.length > 0) {
      await Promise.all(
        taskData.labels.map((label: any) =>
          addLabelToTask(created.id, label.id).catch((e) => {
            console.error('[BoardView] Failed to add label:', label.id, e);
          }),
        ),
      );
      created.labels = taskData.labels.map((l: any) => ({
        id: l.id,
        boardId: created.boardId,
        name: l.name,
        color: l.color,
      }));
    }

    const mapped = taskFromApi(created, currentMember, [], [], boardMembers);
    setLocalTasks((prev) => [...prev, mapped]);
    return mapped;
  };
  const handleUpdateTask = async (taskId: string, changes: Partial<Task>) => {
    const updated = await updateTask(taskId, {
      title: changes.title,
      description: changes.description,
      priority: changes.priority ? priorityToApi(changes.priority) : undefined,
      dueDate: changes.dueDate,
      blocked: changes.blockedReason !== undefined ? Boolean(changes.blockedReason) : undefined,
      blockedReason: changes.blockedReason,
    });
    const mapped = taskFromApi(updated, currentMember, changes.comments, changes.checklist, boardMembers);
    setLocalTasks((prev) => prev.map((task) => task.id === taskId ? { ...task, ...mapped } : task));
    setSelectedTask((current) => current?.id === taskId ? { ...current, ...mapped } : current);
    return mapped;
  };
  const handleDeleteTask = async (taskId: string) => {
    await deleteTask(taskId);
    setLocalTasks((prev) => prev.filter((task) => task.id !== taskId));
    setSelectedTask(null);
  };
  const handleRenameColumn = async (columnId: string, title: string) => {
    const previousColumns = columns;
    setColumns((prev) => prev.map((c) => c.id === columnId ? { ...c, title } : c));
    try {
      await apiUpdateColumn(boardId, columnId, { title });
      setColumnError(null);
      queryClient.invalidateQueries({ queryKey: boardKeys.columns(boardId) });
    } catch (error) {
      setColumns(previousColumns);
      setColumnError(error instanceof Error ? error.message : 'Unable to rename list on server.');
      throw error;
    }
  };
  const handleArchiveColumn = async (columnId: string) => {
    const previousColumns = columns;
    setColumns((prev) => prev.filter((c) => c.id !== columnId));
    try {
      await apiDeleteColumn(boardId, columnId);
      setColumnError(null);
      queryClient.invalidateQueries({ queryKey: boardKeys.columns(boardId) });
    } catch (error) {
      setColumns(previousColumns);
      setColumnError(error instanceof Error ? error.message : 'Unable to archive list on server.');
    }
  };
  const handleArchiveAllCards = async (columnId: string) => {
    const columnTasks = localTasks.filter((t) => t.columnId === columnId);
    const previousTasks = localTasks;
    setLocalTasks((prev) => prev.filter((t) => t.columnId !== columnId));
    try {
      await Promise.all(columnTasks.map((task) => deleteTask(task.id)));
      setTaskError(null);
      queryClient.invalidateQueries({ queryKey: boardKeys.tasks(boardId) });
    } catch (error) {
      setLocalTasks(previousTasks);
      setTaskError(error instanceof Error ? error.message : 'Unable to archive some cards.');
    }
  };
  const handleTaskSnapshotChange = useCallback((taskId: string, changes: Partial<Task>) => {
    setLocalTasks((prev) => prev.map((task) => task.id === taskId ? { ...task, ...changes } : task));
    setSelectedTask((current) => current?.id === taskId ? { ...current, ...changes } : current);
  }, []);
  // Apply filters to tasks
  const filteredTasks = localTasks.filter((task) => {
    // Assignee filter
    if (filters.assignees.length > 0) {
      if (!task.assignee || !filters.assignees.includes(task.assignee.id))
        return false;
    }
    // Label filter
    if (filters.labels.length > 0) {
      const taskLabelIds = task.labels.map((l) => l.id);
      if (!filters.labels.some((id) => taskLabelIds.includes(id))) return false;
    }
    // Priority filter
    if (filters.priorities.length > 0) {
      if (!filters.priorities.includes(task.priority)) return false;
    }
    // Due date filter
    if (filters.dueDate) {
      if (!task.dueDate && filters.dueDate !== 'none') return false;
      if (task.dueDate && filters.dueDate === 'none') return false;
      if (task.dueDate) {
        const due = new Date(task.dueDate);
        const now = new Date();
        now.setHours(0, 0, 0, 0);
        if (filters.dueDate === 'overdue' && due >= now) return false;
        if (
          filters.dueDate === 'today' &&
          due.toDateString() !== now.toDateString())

          return false;
        if (filters.dueDate === 'week') {
          const endOfWeek = new Date(now);
          endOfWeek.setDate(now.getDate() + (7 - now.getDay()));
          if (due < now || due > endOfWeek) return false;
        }
      }
    }
    return true;
  });
  // Apply sorting at the board level (columns can also sort locally, but this is the base)
  const sortedTasks = [...filteredTasks];
  if (filters.sortBy !== 'manual') {
    if (filters.sortBy === 'title') {
      sortedTasks.sort((a, b) => (a.title || '').localeCompare(b.title || ''));
    } else if (filters.sortBy === 'dueDate') {
      sortedTasks.sort((a, b) => {
        if (!a.dueDate && !b.dueDate) return 0;
        if (!a.dueDate) return 1;
        if (!b.dueDate) return -1;
        return new Date(a.dueDate).getTime() - new Date(b.dueDate).getTime();
      });
    } else if (filters.sortBy === 'priority') {
      sortedTasks.sort(
        (a, b) => (PRIORITY_RANK[a.priority] ?? 99) - (PRIORITY_RANK[b.priority] ?? 99)
      );
    } else if (filters.sortBy === 'created') {
      sortedTasks.sort((a, b) => {
        if (!a.createdAt && !b.createdAt) return 0;
        if (!a.createdAt) return 1;
        if (!b.createdAt) return -1;
        return new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime();
      });
    }
  }

  // Loi tai task/column chi chan tab Board; cac tab khac tu quan ly du lieu rieng.
  if ((queryTaskError || queryColumnError) && activeTab === 'board') {
    const rawError = (queryTaskError as Error)?.message || (queryColumnError as Error)?.message || '';
    // Log technical details for developers only
    console.error('[BoardView] Load error:', rawError);
    // Show user-friendly message
    const userMessage = rawError.includes('401') || rawError.includes('Unauthorized')
      ? 'Your session has expired. Please log in again.'
      : 'Something went wrong while loading the board. Please try again.';
    return (
      <div className="h-full flex flex-col">
        <BoardHeader board={board} columns={columns} tasks={sortedTasks} />
        <div className="flex flex-1 flex-col items-center justify-center gap-4">
          <div className="w-16 h-16 rounded-full bg-rose-50 flex items-center justify-center">
            <X className="w-8 h-8 text-rose-400" />
          </div>
          <p className="text-lg font-semibold text-slate-800">{userMessage}</p>
          <button
            onClick={() => window.location.reload()}
            className="px-5 py-2.5 text-sm font-medium text-white bg-rose-500 rounded-lg hover:bg-rose-600 transition-colors shadow-sm"
          >
            Retry
          </button>
        </div>
      </div>
    );
  }

  // Cac tab ngoai Board render noi dung rieng ben duoi thanh tab co dinh.
  if (activeTab !== 'board') {
    return (
      <div className="h-full flex flex-col">
        <BoardHeader board={board} columns={columns} tasks={sortedTasks} />
        <div className="flex-1 overflow-y-auto">
          {activeTab === 'calendar' && <BoardCalendar embedded />}
          {activeTab === 'insights' && <BoardInsights embedded />}
          {activeTab === 'activity' && <BoardActivity embedded />}
          {activeTab === 'automations' && <AutomationBuilder embedded />}
          {activeTab === 'custom-fields' && <CustomFieldsManager embedded />}
          {activeTab === 'members' && <BoardMembers embedded />}
        </div>
      </div>
    );
  }

  return (
    <div className="h-full flex flex-col">
      <BoardHeader board={board} columns={columns} tasks={sortedTasks} />
      <BoardFilterBar filters={filters} onChange={setFilters} members={boardMembers} labels={boardLabels} />
      {taskError &&
        <div className="mx-6 mt-4 rounded-lg border border-amber-200 bg-amber-50 px-4 py-2 text-sm font-medium text-amber-800">
          {taskError}
        </div>
      }
      {columnError &&
        <div className="mx-6 mt-4 rounded-lg border border-amber-200 bg-amber-50 px-4 py-2 text-sm font-medium text-amber-800">
          {columnError}
        </div>
      }
      {loadingTasks &&
        <div className="mx-6 mt-4 rounded-lg border border-slate-200 bg-white px-4 py-2 text-sm font-medium text-slate-500">
          Loading tasks...
        </div>
      }

      <div className="flex-1 p-6 flex items-start gap-6 overflow-x-auto overflow-y-hidden">
        {columns.map((column, index) =>
          <BoardColumn
            key={column.id}
            column={column}
            tasks={sortedTasks.filter((t) => t.columnId === column.id)}
            onTaskClick={setSelectedTask}
            onCopy={handleCopyColumn}
            onMove={handleMoveColumn}
            onColumnDrop={handleColumnDrop}
            onTaskDrop={handleTaskDrop}
            onCreateTask={(taskData) => handleCreateTask(column.id, taskData)}
            isFirst={index === 0}
            isLast={index === columns.length - 1}
            boardMembers={boardMembers}
            boardId={boardId}
            onArchiveColumn={handleArchiveColumn}
            onArchiveAllCards={handleArchiveAllCards}
            onRename={handleRenameColumn} />

        )}

        {/* Add another list composer */}
        <div className="flex-shrink-0 w-72" ref={addListContainerRef}>
          <AnimatePresence mode="wait">
            {isAddingList ?
              <motion.div
                initial={{
                  opacity: 0,
                  y: -4
                }}
                animate={{
                  opacity: 1,
                  y: 0
                }}
                exit={{
                  opacity: 0,
                  y: -4
                }}
                transition={{
                  duration: 0.15
                }}
                className="bg-slate-100 p-2 rounded-xl border border-slate-200 shadow-sm">

                <input
                  ref={addListInputRef}
                  type="text"
                  value={newListTitle}
                  onChange={(e) => setNewListTitle(e.target.value)}
                  onKeyDown={(e) => {
                    if (e.key === 'Enter') handleAddList();
                    if (e.key === 'Escape') {
                      setNewListTitle('');
                      setIsAddingList(false);
                    }
                  }}
                  placeholder="Enter list title..."
                  className="w-full px-3 py-2 text-sm font-medium bg-white border border-red-400 rounded-lg focus:outline-none focus:ring-2 focus:ring-red-200 mb-2" />

                <div className="flex items-center gap-2">
                  <button
                    onClick={handleAddList}
                    disabled={!newListTitle.trim()}
                    className="bg-red-600 hover:bg-red-700 disabled:bg-red-300 text-white text-sm font-medium px-3 py-1.5 rounded-md transition-colors">

                    Add list
                  </button>
                  <button
                    onClick={() => {
                      setNewListTitle('');
                      setIsAddingList(false);
                    }}
                    className="p-1.5 text-slate-500 hover:text-slate-800 hover:bg-slate-200 rounded-md transition-colors">

                    <X className="w-4 h-4" />
                  </button>
                </div>
              </motion.div> :

              <motion.button
                initial={{
                  opacity: 0
                }}
                animate={{
                  opacity: 1
                }}
                exit={{
                  opacity: 0
                }}
                onClick={() => setIsAddingList(true)}
                className="w-full flex items-center gap-2 px-4 py-3 bg-slate-200/50 hover:bg-slate-200 text-slate-600 font-medium rounded-xl transition-colors border border-transparent hover:border-slate-300">

                <Plus className="w-5 h-5" />
                Add another list
              </motion.button>
            }
          </AnimatePresence>
        </div>
      </div>

      {/* Task Detail Modal */}
      {selectedTask &&
        <TaskDetailPanel
          task={selectedTask}
          boardId={boardId}
          columns={columns}
          onClose={() => setSelectedTask(null)}
          onUpdateTask={handleUpdateTask}
          onDeleteTask={handleDeleteTask}
          onTaskSnapshotChange={handleTaskSnapshotChange}
          boardMembers={boardMembers} />

      }
    </div>);

}
