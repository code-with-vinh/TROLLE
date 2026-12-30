import React, { useEffect, useState, useRef, ComponentType } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import {
  MoreHorizontal,
  Plus,
  Pencil,
  Copy,
  ArrowLeftRight,
  ArrowDownAZ,
  Gauge,
  Archive,
  Trash2,
  GripVertical } from
'lucide-react';
import { Column, Task, User, PRIORITY_RANK } from '@/types/board';
import { TaskCard } from './TaskCard';
import { CreateTaskModal } from './CreateTaskModal';
import { ConfirmDialog } from './ConfirmDialog';
interface BoardColumnProps {
  column: Column;
  tasks: Task[];
  onTaskClick: (task: Task) => void;
  onCopy?: (column: Column) => void;
  onMove?: (
  column: Column,
  direction: 'left' | 'right' | 'start' | 'end')
  => void;
  onColumnDrop?: (
  draggedColumnId: string,
  targetColumnId: string,
  before: boolean)
  => void;
  onTaskDrop?: (
  taskId: string,
  targetColumnId: string,
  neighbours?: {previousTaskId: string | null;nextTaskId: string | null;})
  => void;
  onCreateTask?: (taskData: any) => Promise<Task> | Task;
  isFirst?: boolean;
  isLast?: boolean;
  boardMembers?: User[];
  boardId?: string;
  onArchiveColumn?: (columnId: string) => void;
  onArchiveAllCards?: (columnId: string) => void;
  onRename?: (columnId: string, title: string) => Promise<void> | void;
}
type SortMode = null | 'priority' | 'dueDate' | 'title' | 'created';
export function BoardColumn({
  column,
  tasks,
  onTaskClick,
  onCopy,
  onMove,
  onColumnDrop,
  onTaskDrop,
  onCreateTask,
  isFirst,
  isLast,
  boardMembers = [],
  boardId,
  onArchiveColumn,
  onArchiveAllCards,
  onRename,
}: BoardColumnProps) {
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [isDragOver, setIsDragOver] = useState(false);
  // Vach chi bao cho tha: nam truoc hay sau card nao.
  const [dropTarget, setDropTarget] = useState<{taskId: string;before: boolean;} | null>(null);
  const [extraTasks, setExtraTasks] = useState<Task[]>([]);
  const [isMenuOpen, setIsMenuOpen] = useState(false);
  const [isEditingTitle, setIsEditingTitle] = useState(false);
  const [title, setTitle] = useState(column.title);
  const [draftTitle, setDraftTitle] = useState(column.title);
  const [sortMode, setSortMode] = useState<SortMode>(null);
  const [isArchived, setIsArchived] = useState(false);
  const [archivedTaskIds, setArchivedTaskIds] = useState<Set<string>>(new Set());
  const [showArchiveListConfirm, setShowArchiveListConfirm] = useState(false);
  const [showArchiveCardsConfirm, setShowArchiveCardsConfirm] = useState(false);
  const [showMoveMenu, setShowMoveMenu] = useState(false);
  // Keo tha ca cot (list). columnDropSide cho biet se chen ben trai hay phai cot nay.
  const [isColumnDragging, setIsColumnDragging] = useState(false);
  const [columnDropSide, setColumnDropSide] = useState<'left' | 'right' | null>(null);
  const menuRef = useRef<HTMLDivElement>(null);
  const titleInputRef = useRef<HTMLInputElement>(null);
  const rootRef = useRef<HTMLDivElement>(null);
  // Phan biet keo cot voi keo card: keo cot dat khoa 'columnId' (trinh duyet ha thanh
  // chu thuong trong dataTransfer.types), keo card dung 'taskId'.
  const isColumnDrag = (e: React.DragEvent) => e.dataTransfer.types.includes('columnid');
  // Combine and filter
  const visibleTasks = [...tasks, ...extraTasks].filter(
    (t) => !archivedTaskIds.has(t.id)
  );
  // Apply sorting
  const displayedTasks = (() => {
    if (!sortMode) return visibleTasks;
    const sorted = [...visibleTasks];
    if (sortMode === 'priority') {
      sorted.sort(
        (a, b) =>
        (PRIORITY_RANK[a.priority] ?? 99) - (PRIORITY_RANK[b.priority] ?? 99)
      );
    } else if (sortMode === 'dueDate') {
      sorted.sort((a, b) => {
        if (!a.dueDate && !b.dueDate) return 0;
        if (!a.dueDate) return 1;
        if (!b.dueDate) return -1;
        return new Date(a.dueDate).getTime() - new Date(b.dueDate).getTime();
      });
    } else if (sortMode === 'title') {
      sorted.sort((a, b) => (a.title || '').localeCompare(b.title || ''));
    } else if (sortMode === 'created') {
      sorted.sort((a, b) => {
        if (!a.createdAt && !b.createdAt) return 0;
        if (!a.createdAt) return 1;
        if (!b.createdAt) return -1;
        return new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime();
      });
    }
    return sorted;
  })();
  const totalCount = visibleTasks.length;
  const isOverLimit = column.wipLimit && totalCount > column.wipLimit;
  // Keo tha de sap xep chi co nghia khi cot dang o thu tu tu nhien; neu dang sort theo
  // priority/dueDate/... thi vi tri thu cong se bi ghi de ngay tren man hinh.
  const canReorder = !sortMode;
  // Suy ra hai card nam ke vi tri tha. Loai card dang keo ra truoc, neu khong no se
  // tu lam hang xom cua chinh minh khi tha ngay canh cho cu.
  const neighboursFor = (
  draggedId: string,
  targetTaskId: string,
  before: boolean) =>
  {
    const list = displayedTasks.filter((t) => t.id !== draggedId);
    const index = list.findIndex((t) => t.id === targetTaskId);
    if (index === -1) return { previousTaskId: null, nextTaskId: null };
    return before ?
    {
      previousTaskId: index > 0 ? list[index - 1].id : null,
      nextTaskId: list[index].id
    } :
    {
      previousTaskId: list[index].id,
      nextTaskId: index + 1 < list.length ? list[index + 1].id : null
    };
  };
  // Click outside for menu
  useEffect(() => {
    function handleClickOutside(e: MouseEvent) {
      if (menuRef.current && !menuRef.current.contains(e.target as Node)) {
        setIsMenuOpen(false);
      }
    }
    if (isMenuOpen) {
      document.addEventListener('mousedown', handleClickOutside);
      return () => document.removeEventListener('mousedown', handleClickOutside);
    }
  }, [isMenuOpen]);
  // Focus title input when editing
  useEffect(() => {
    if (isEditingTitle) {
      titleInputRef.current?.focus();
      titleInputRef.current?.select();
    }
  }, [isEditingTitle]);
  const handleCreateTask = async (taskData: any) => {
    if (onCreateTask) {
      await onCreateTask(taskData);
      setIsModalOpen(false);
      return;
    }
    const newTask: Task = {
      id: `draft-${Date.now()}`,
      columnId: column.id,
      title: taskData.title,
      description: taskData.description,
      assignee: taskData.assignee,
      labels: taskData.labels,
      priority: taskData.priority,
      dueDate: taskData.dueDate,
      reporter: taskData.assignee,
      watchers: [],
      attachmentsCount: 0,
      comments: [],
      checklist: []
    };
    setExtraTasks((prev) => [...prev, newTask]);
    setIsModalOpen(false);
  };
  const commitTitle = async () => {
    const next = draftTitle.trim();
    setIsEditingTitle(false);
    if (!next || next === title) {
      setDraftTitle(title);
      return;
    }
    const previous = title;
    setTitle(next); // optimistic
    try {
      await onRename?.(column.id, next);
    } catch {
      // Persisting failed — don't leave a rename on screen that isn't saved.
      setTitle(previous);
      setDraftTitle(previous);
    }
  };
  const handleStartRename = () => {
    setDraftTitle(title);
    setIsEditingTitle(true);
    setIsMenuOpen(false);
  };
  const handleArchiveAllCards = () => {
    if (onArchiveAllCards) {
      onArchiveAllCards(column.id);
    } else {
      setArchivedTaskIds(new Set(visibleTasks.map((t) => t.id)));
    }
    setShowArchiveCardsConfirm(false);
  };
  const handleArchiveList = () => {
    if (onArchiveColumn) {
      onArchiveColumn(column.id);
    } else {
      setIsArchived(true);
    }
    setShowArchiveListConfirm(false);
  };
  const handleSort = (mode: Exclude<SortMode, null>) => {
    setSortMode(mode);
    setIsMenuOpen(false);
  };
  // Archived state — collapsed placeholder
  if (isArchived) {
    return (
      <motion.div
        initial={{
          opacity: 1
        }}
        animate={{
          opacity: 1
        }}
        className="flex items-center justify-between gap-3 w-72 flex-shrink-0 bg-slate-100 border border-dashed border-slate-300 rounded-xl px-4 py-3 self-start">
        
        <div className="flex items-center gap-2 min-w-0">
          <Archive className="w-4 h-4 text-slate-400 flex-shrink-0" />
          <span className="text-sm font-medium text-slate-500 truncate">
            {title} archived
          </span>
        </div>
        <button
          onClick={() => setIsArchived(false)}
          className="text-xs font-semibold text-red-600 hover:text-red-700 transition-colors flex-shrink-0">
          
          Restore
        </button>
      </motion.div>);

  }
  return (
    <>
      <div
        ref={rootRef}
        className={`flex flex-col w-72 flex-shrink-0 max-h-full bg-slate-100 border rounded-xl shadow-sm transition-colors ${isColumnDragging ? 'opacity-40' : ''} ${columnDropSide === 'left' ? 'shadow-[-3px_0_0_0_#ef4444]' : columnDropSide === 'right' ? 'shadow-[3px_0_0_0_#ef4444]' : ''} ${isDragOver ? 'border-red-400 bg-red-50/30' : 'border-slate-200'}`}
        onDragOver={(e) => {
          // Keo cot: hien vach chen trai/phai theo vi tri con tro, khong bat mau card.
          if (isColumnDrag(e)) {
            e.preventDefault();
            const rect = e.currentTarget.getBoundingClientRect();
            setColumnDropSide(e.clientX < rect.left + rect.width / 2 ? 'left' : 'right');
            setIsDragOver(false);
            return;
          }
          e.preventDefault();
          setIsDragOver(true);
        }}
        onDragLeave={() => {
          setIsDragOver(false);
          setDropTarget(null);
          setColumnDropSide(null);
        }}
        onDrop={(e) => {
          // Tha mot cot: sap xep lai list theo phia trai/phai.
          if (isColumnDrag(e)) {
            e.preventDefault();
            const side = columnDropSide;
            setColumnDropSide(null);
            setIsColumnDragging(false);
            const draggedColumnId = e.dataTransfer.getData('columnId');
            if (draggedColumnId && draggedColumnId !== column.id) {
              onColumnDrop?.(draggedColumnId, column.id, side !== 'right');
            }
            return;
          }
          e.preventDefault();
          setIsDragOver(false);
          const indicator = dropTarget;
          setDropTarget(null);
          const taskId = e.dataTransfer.getData('taskId');
          const sourceColumnId = e.dataTransfer.getData('sourceColumnId');
          if (!taskId || !onTaskDrop) return;
          // Tha vao vung trong duoi danh sach: xuong cuoi cot.
          const remaining = displayedTasks.filter((t) => t.id !== taskId);
          const last = remaining[remaining.length - 1];
          if (indicator) {
            onTaskDrop(taskId, column.id, neighboursFor(taskId, indicator.taskId, indicator.before));
          } else if (sourceColumnId !== column.id || remaining.length !== displayedTasks.length) {
            onTaskDrop(taskId, column.id, {
              previousTaskId: last ? last.id : null,
              nextTaskId: null
            });
          }
        }}>
        
        {/* Column Header */}
        <div className="flex items-center justify-between px-3 pt-3 pb-2 border-b border-slate-200/80">
          <div className="flex items-center gap-2 flex-1 min-w-0">
            {!isEditingTitle &&
            <span
              draggable
              onDragStart={(e) => {
                e.dataTransfer.setData('columnId', column.id);
                e.dataTransfer.effectAllowed = 'move';
                // Dung ca cot lam anh keo cho de nhin thay dang di chuyen list nao.
                if (rootRef.current) e.dataTransfer.setDragImage(rootRef.current, 20, 20);
                setIsColumnDragging(true);
              }}
              onDragEnd={() => {
                setIsColumnDragging(false);
                setColumnDropSide(null);
              }}
              title="Drag to reorder list"
              className="flex-shrink-0 -ml-1 text-slate-300 hover:text-slate-500 cursor-grab active:cursor-grabbing">
              <GripVertical className="w-4 h-4" />
            </span>
            }
            {isEditingTitle ?
            <input
              ref={titleInputRef}
              value={draftTitle}
              onChange={(e) => setDraftTitle(e.target.value)}
              onBlur={commitTitle}
              onKeyDown={(e) => {
                if (e.key === 'Enter') commitTitle();
                if (e.key === 'Escape') {
                  setDraftTitle(title);
                  setIsEditingTitle(false);
                }
              }}
              className="font-semibold text-sm text-slate-800 bg-white border border-red-400 rounded px-1.5 py-0.5 focus:outline-none focus:ring-2 focus:ring-red-200 min-w-0 flex-1" /> :


            <h3
              onClick={handleStartRename}
              title="Click to rename"
              className={`font-semibold text-sm cursor-pointer truncate ${column.isDone ? 'text-emerald-700' : 'text-slate-700'} hover:bg-slate-200 rounded px-1.5 py-0.5 -mx-1.5 -my-0.5 transition-colors`}>
              
                {title}
              </h3>
            }
            <span className="flex items-center justify-center bg-white border border-slate-200 text-slate-600 text-xs font-medium px-2 py-0.5 rounded-full flex-shrink-0">
              {totalCount}
            </span>
            {column.wipLimit &&
            <span
              className={`text-xs font-medium px-1.5 py-0.5 rounded flex-shrink-0 ${isOverLimit ? 'bg-rose-100 text-rose-700' : 'text-slate-400'}`}>
              
                / {column.wipLimit}
              </span>
            }
          </div>
          <div className="flex items-center gap-1 flex-shrink-0">
            <button
              onClick={() => setIsModalOpen(true)}
              title="Add a card"
              className="p-1 text-slate-400 hover:text-slate-700 hover:bg-slate-200 rounded transition-colors">
              
              <Plus className="w-4 h-4" />
            </button>
            <div className="relative" ref={menuRef}>
              <button
                onClick={() => setIsMenuOpen((s) => !s)}
                title="List actions"
                className={`p-1 rounded transition-colors ${isMenuOpen ? 'bg-slate-200 text-slate-700' : 'text-slate-400 hover:text-slate-700 hover:bg-slate-200'}`}>
                
                <MoreHorizontal className="w-4 h-4" />
              </button>

              <AnimatePresence>
                {isMenuOpen &&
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
                  className="absolute right-0 top-full mt-2 w-60 bg-white border border-slate-200 rounded-lg shadow-xl z-30 overflow-hidden">
                  
                    <div className="px-3 py-2 border-b border-slate-100 text-center">
                      <span className="text-xs font-semibold text-slate-600">
                        List actions
                      </span>
                    </div>

                    <div className="py-1">
                      <MenuItem
                      icon={Plus}
                      label="Add card"
                      onClick={() => {
                        setIsMenuOpen(false);
                        setIsModalOpen(true);
                      }} />
                    
                      <MenuItem
                      icon={Pencil}
                      label="Rename list"
                      onClick={handleStartRename} />
                    
                      <MenuItem
                      icon={Copy}
                      label="Copy list"
                      onClick={() => {
                        setIsMenuOpen(false);
                        onCopy?.(column);
                      }} />
                    

                      {/* Move List Popover Trigger */}
                      <div className="relative">
                        <MenuItem
                        icon={ArrowLeftRight}
                        label="Move list"
                        onClick={(e) => {
                          e.stopPropagation();
                          setShowMoveMenu(!showMoveMenu);
                        }} />
                      
                        <AnimatePresence>
                          {showMoveMenu &&
                        <motion.div
                          initial={{
                            opacity: 0,
                            x: -10
                          }}
                          animate={{
                            opacity: 1,
                            x: 0
                          }}
                          exit={{
                            opacity: 0,
                            x: -10
                          }}
                          className="absolute left-full top-0 ml-1 w-48 bg-white border border-slate-200 rounded-lg shadow-xl z-40 overflow-hidden">
                          
                              <div className="py-1">
                                <button
                              disabled={isFirst}
                              onClick={() => {
                                onMove?.(column, 'start');
                                setIsMenuOpen(false);
                                setShowMoveMenu(false);
                              }}
                              className="w-full text-left px-3 py-1.5 text-sm text-slate-700 hover:bg-slate-50 disabled:opacity-50 disabled:cursor-not-allowed">
                              
                                  Move to start
                                </button>
                                <button
                              disabled={isFirst}
                              onClick={() => {
                                onMove?.(column, 'left');
                                setIsMenuOpen(false);
                                setShowMoveMenu(false);
                              }}
                              className="w-full text-left px-3 py-1.5 text-sm text-slate-700 hover:bg-slate-50 disabled:opacity-50 disabled:cursor-not-allowed">
                              
                                  Move left
                                </button>
                                <button
                              disabled={isLast}
                              onClick={() => {
                                onMove?.(column, 'right');
                                setIsMenuOpen(false);
                                setShowMoveMenu(false);
                              }}
                              className="w-full text-left px-3 py-1.5 text-sm text-slate-700 hover:bg-slate-50 disabled:opacity-50 disabled:cursor-not-allowed">
                              
                                  Move right
                                </button>
                                <button
                              disabled={isLast}
                              onClick={() => {
                                onMove?.(column, 'end');
                                setIsMenuOpen(false);
                                setShowMoveMenu(false);
                              }}
                              className="w-full text-left px-3 py-1.5 text-sm text-slate-700 hover:bg-slate-50 disabled:opacity-50 disabled:cursor-not-allowed">
                              
                                  Move to end
                                </button>
                              </div>
                            </motion.div>
                        }
                        </AnimatePresence>
                      </div>
                    </div>

                    <div className="py-1 border-t border-slate-100">
                      <div className="px-3 py-1 text-[10px] font-semibold text-slate-400 uppercase tracking-wider">
                        Sort by
                      </div>
                      <MenuItem
                      icon={Gauge}
                      label="Priority"
                      onClick={() => handleSort('priority')}
                      isActive={sortMode === 'priority'} />
                    
                      <MenuItem
                      icon={ArrowDownAZ}
                      label="Due date"
                      onClick={() => handleSort('dueDate')}
                      isActive={sortMode === 'dueDate'} />
                    
                      <MenuItem
                      icon={ArrowDownAZ}
                      label="Title (A → Z)"
                      onClick={() => handleSort('title')}
                      isActive={sortMode === 'title'} />
                    
                      <MenuItem
                      icon={ArrowDownAZ}
                      label="Recently created"
                      onClick={() => handleSort('created')}
                      isActive={sortMode === 'created'} />
                    
                      {sortMode &&
                    <button
                      onClick={() => {
                        setSortMode(null);
                        setIsMenuOpen(false);
                      }}
                      className="w-full text-left px-3 py-1.5 text-xs font-medium text-red-600 hover:bg-red-50 transition-colors">
                      
                          Clear sorting
                        </button>
                    }
                    </div>

                    <div className="py-1 border-t border-slate-100">
                      <MenuItem
                      icon={Archive}
                      label="Archive all cards"
                      onClick={() => {
                        setIsMenuOpen(false);
                        setShowArchiveCardsConfirm(true);
                      }} />
                    
                      <MenuItem
                      icon={Trash2}
                      label="Archive this list"
                      onClick={() => {
                        setIsMenuOpen(false);
                        setShowArchiveListConfirm(true);
                      }}
                      danger />
                    
                    </div>
                  </motion.div>
                }
              </AnimatePresence>
            </div>
          </div>
        </div>

        {/* Task List */}
        <div className="flex-1 overflow-y-auto overflow-x-hidden p-2 space-y-2">
          <AnimatePresence initial={false}>
            {displayedTasks.map((task) =>
            <motion.div
              key={task.id}
              layout
              initial={{
                opacity: 0,
                y: -6,
                scale: 0.98
              }}
              animate={{
                opacity: 1,
                y: 0,
                scale: 1
              }}
              exit={{
                opacity: 0,
                scale: 0.96
              }}
              transition={{
                duration: 0.18
              }}
              onDragOver={canReorder ? (e: React.DragEvent<HTMLDivElement>) => {
                // Keo cot: khong xu ly o cap card, de su kien noi len root cua cot.
                if (isColumnDrag(e)) return;
                e.preventDefault();
                e.stopPropagation();
                const rect = e.currentTarget.getBoundingClientRect();
                setDropTarget({
                  taskId: task.id,
                  before: e.clientY < rect.top + rect.height / 2
                });
                setIsDragOver(false);
              } : undefined}
              onDrop={canReorder ? (e: React.DragEvent<HTMLDivElement>) => {
                if (isColumnDrag(e)) return;
                e.preventDefault();
                e.stopPropagation();
                const indicator = dropTarget;
                setDropTarget(null);
                setIsDragOver(false);
                const draggedId = e.dataTransfer.getData('taskId');
                if (!draggedId || !onTaskDrop || draggedId === task.id) return;
                const before = indicator?.taskId === task.id ? indicator.before : true;
                onTaskDrop(draggedId, column.id, neighboursFor(draggedId, task.id, before));
              } : undefined}
              className={`rounded-xl ${
              dropTarget?.taskId === task.id ?
              dropTarget.before ?
              'shadow-[0_-3px_0_0_#ef4444]' :
              'shadow-[0_3px_0_0_#ef4444]' :
              ''}`
              }>

                <TaskCard task={task} onClick={() => onTaskClick(task)} />
              </motion.div>
            )}
          </AnimatePresence>

          {displayedTasks.length === 0 &&
          <div className="text-center text-xs text-slate-400 py-6 font-medium">
              No cards yet
            </div>
          }

          {/* Add Card Button */}
          <button
            onClick={() => setIsModalOpen(true)}
            className="w-full flex items-center gap-2 px-3 py-2 text-sm font-medium text-slate-500 hover:text-slate-900 hover:bg-white rounded-lg transition-colors">
            
            <Plus className="w-4 h-4" />
            Add a card
          </button>
        </div>
      </div>

      {isModalOpen &&
      <CreateTaskModal
        columnTitle={title}
        boardMembers={boardMembers}
        boardId={boardId}
        onClose={() => setIsModalOpen(false)}
        onCreate={handleCreateTask} />
      }

      <ConfirmDialog
        open={showArchiveListConfirm}
        title="Archive this list?"
        description="The list and all its cards will be moved to the archive. You can restore them later."
        confirmLabel="Archive list"
        onConfirm={handleArchiveList}
        onCancel={() => setShowArchiveListConfirm(false)} />
      

      <ConfirmDialog
        open={showArchiveCardsConfirm}
        title="Archive all cards in this list?"
        description="This will remove all cards from this list and send them to the archive."
        confirmLabel="Archive cards"
        onConfirm={handleArchiveAllCards}
        onCancel={() => setShowArchiveCardsConfirm(false)} />
      
    </>);

}
interface MenuItemProps {
  icon: ComponentType<{
    className?: string;
  }>;
  label: string;
  onClick: React.MouseEventHandler<HTMLButtonElement>;
  danger?: boolean;
  isActive?: boolean;
}
function MenuItem({
  icon: Icon,
  label,
  onClick,
  danger,
  isActive
}: MenuItemProps) {
  return (
    <button
      onClick={onClick}
      className={`w-full flex items-center gap-2.5 px-3 py-1.5 text-sm transition-colors text-left ${danger ? 'text-rose-600 hover:bg-rose-50' : isActive ? 'text-red-700 bg-red-50 font-medium' : 'text-slate-700 hover:bg-slate-50'}`}>
      
      <Icon className="w-4 h-4 flex-shrink-0" />
      <span className="flex-1">{label}</span>
      {isActive &&
      <span className="text-[10px] font-bold text-red-600 uppercase">
          Active
        </span>
      }
    </button>);

}
