import React, { useCallback, useEffect, useState, useRef, useMemo } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import { X, Plus, Check } from 'lucide-react';
import { Priority, User, Label, PRIORITIES } from '@/types/board';
import { MemberAvatar } from './ui/MemberAvatar';
import { LabelPill } from './ui/LabelPill';
import { PriorityBadge } from './ui/PriorityBadge';
import { getTaskLabels } from '@/lib/api/tasks';
import { labelFromApi } from '@/lib/task-mappers';
interface CreateTaskModalProps {
  columnTitle: string;
  boardId?: string;
  boardMembers?: User[];
  onClose: () => void;
  onCreate: (taskData: any) => void | Promise<void>;
}
export function CreateTaskModal({
  columnTitle,
  boardId,
  boardMembers = [],
  onClose,
  onCreate
}: CreateTaskModalProps) {
  const [title, setTitle] = useState('');
  const [description, setDescription] = useState('');
  const [assignee, setAssignee] = useState<User | null>(null);
  const [selectedLabels, setSelectedLabels] = useState<Label[]>([]);
  const [priority, setPriority] = useState<Priority>('Medium');
  const [dueDate, setDueDate] = useState('');
  const [showAssigneePopup, setShowAssigneePopup] = useState(false);
  const [assigneeSearchQuery, setAssigneeSearchQuery] = useState('');
  const [isCreating, setIsCreating] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const assigneePopupRef = useRef<HTMLDivElement>(null);
  const allUsers = useMemo(() => {
    if (!assigneeSearchQuery.trim()) return boardMembers;
    const query = assigneeSearchQuery.toLowerCase().trim();
    return boardMembers.filter(
      (u) =>
        (u.name && u.name.toLowerCase().includes(query)) ||
        (u.id && u.id.toLowerCase().includes(query))
    );
  }, [boardMembers, assigneeSearchQuery]);
  const [allLabels, setAllLabels] = useState<Label[]>([]);
  useEffect(() => {
    if (!boardId) return;
    getTaskLabels(boardId)
      .then((items) => {
        setAllLabels(items.map(labelFromApi));
      })
      .catch((err) => {
        console.error('[CreateTaskModal] Failed to fetch labels:', err);
      });
  }, [boardId]);
  const priorities = PRIORITIES;
  // Handle click outside for assignee popup
  useEffect(() => {
    function handleClickOutside(e: MouseEvent) {
      if (
      assigneePopupRef.current &&
      !assigneePopupRef.current.contains(e.target as Node))
      {
        setShowAssigneePopup(false);
      }
    }
    if (showAssigneePopup) {
      document.addEventListener('mousedown', handleClickOutside);
      return () => document.removeEventListener('mousedown', handleClickOutside);
    }
  }, [showAssigneePopup]);
  const handleCreate = useCallback(async () => {
    if (!title.trim()) return;
    setIsCreating(true);
    setError(null);
    try {
      await onCreate({
        title: title.trim(),
        description: description.trim(),
        assignee,
        labels: selectedLabels,
        priority,
        dueDate
      });
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to create card.');
    } finally {
      setIsCreating(false);
    }
  }, [assignee, description, dueDate, onCreate, priority, selectedLabels, title]);
  // Handle keyboard shortcuts
  useEffect(() => {
    const handleKeyDown = (e: KeyboardEvent) => {
      if (e.key === 'Escape') {
        onClose();
      }
      if ((e.ctrlKey || e.metaKey) && e.key === 'Enter') {
        handleCreate();
      }
    };
    document.addEventListener('keydown', handleKeyDown);
    return () => document.removeEventListener('keydown', handleKeyDown);
  }, [handleCreate, onClose]);
  const toggleLabel = (label: Label) => {
    setSelectedLabels((prev) =>
      prev.some((l) => l.id === label.id) ? [] : [label]
    );
  };
  return (
    <AnimatePresence>
      <motion.div
        initial={{
          opacity: 0
        }}
        animate={{
          opacity: 1
        }}
        exit={{
          opacity: 0
        }}
        className="fixed inset-0 bg-slate-900/20 backdrop-blur-sm z-50 flex items-center justify-center p-4"
        onClick={onClose}>
        
        <motion.div
          initial={{
            opacity: 0,
            scale: 0.95,
            y: 10
          }}
          animate={{
            opacity: 1,
            scale: 1,
            y: 0
          }}
          exit={{
            opacity: 0,
            scale: 0.95,
            y: 10
          }}
          transition={{
            type: 'spring',
            damping: 25,
            stiffness: 300
          }}
          className="bg-white rounded-xl shadow-2xl w-full max-w-xl overflow-hidden flex flex-col max-h-[90vh]"
          onClick={(e) => e.stopPropagation()}>
          
          {/* Header */}
          <div className="flex items-center justify-between px-6 py-4 border-b border-slate-100">
            <h2 className="text-lg font-semibold text-slate-800">
              New card in <span className="text-slate-500">{columnTitle}</span>
            </h2>
            <button
              onClick={onClose}
              className="p-1.5 text-slate-400 hover:text-slate-700 hover:bg-slate-100 rounded-md transition-colors">
              
              <X className="w-5 h-5" />
            </button>
          </div>

          {/* Body */}
          <div className="p-6 overflow-y-auto flex-1 space-y-6">
            {error &&
            <div className="rounded-md bg-rose-50 border border-rose-200 px-3 py-2 text-sm font-medium text-rose-700">
              {error}
            </div>
            }

            {/* Title */}
            <div>
              <input
                type="text"
                value={title}
                onChange={(e) => setTitle(e.target.value)}
                placeholder="Task title"
                autoFocus
                className="w-full text-xl font-semibold text-slate-900 placeholder-slate-300 border-0 border-b-2 border-transparent hover:border-slate-200 focus:border-red-500 focus:ring-0 px-0 py-2 transition-colors bg-transparent" />
              
            </div>

            {/* Description */}
            <div>
              <label className="block text-xs font-semibold text-slate-500 uppercase tracking-wider mb-2">
                Description
              </label>
              <textarea
                value={description}
                onChange={(e) => setDescription(e.target.value)}
                placeholder="Add a more detailed description..."
                className="w-full p-3 text-sm bg-slate-50 border border-slate-200 rounded-lg focus:bg-white focus:border-red-500 focus:ring-1 focus:ring-red-500 transition-all resize-none"
                rows={4} />
              
            </div>

            <div className="grid grid-cols-1 sm:grid-cols-2 gap-6">
              {/* Assignee */}
              <div className="relative" ref={assigneePopupRef}>
                <label className="block text-xs font-semibold text-slate-500 uppercase tracking-wider mb-2">
                  Assignee
                </label>
                <div className="flex items-center gap-1.5">
                  {assignee ?
                  <div
                    onClick={() => {
                      setShowAssigneePopup((s) => !s);
                      setAssigneeSearchQuery('');
                    }}
                    className="flex items-center gap-2 bg-slate-100 hover:bg-slate-200 p-1.5 rounded-md cursor-pointer transition-colors flex-1 min-w-0">
                    
                      <MemberAvatar
                      user={assignee}
                      size="sm"
                      showTooltip={false} />
                    
                      <span className="text-sm font-medium text-slate-700 truncate">
                        {assignee.name}
                      </span>
                    </div> :

                  <div
                    onClick={() => {
                      setShowAssigneePopup((s) => !s);
                      setAssigneeSearchQuery('');
                    }}
                    className="flex items-center gap-2 text-slate-500 text-sm font-medium px-2 py-1.5 bg-slate-50 hover:bg-slate-100 border border-slate-200 border-dashed rounded-md cursor-pointer transition-colors flex-1">
                    
                      <div className="w-6 h-6 rounded-full border border-dashed border-slate-400 flex items-center justify-center bg-white">
                        <Plus className="w-3 h-3" />
                      </div>
                      Unassigned
                    </div>
                  }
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
                    className="absolute left-0 top-full mt-2 w-64 bg-white border border-slate-200 rounded-lg shadow-xl z-20 overflow-hidden">
                    
                      <div className="p-2 border-b border-slate-100">
                        <input
                        type="text"
                        value={assigneeSearchQuery}
                        onChange={(e) => setAssigneeSearchQuery(e.target.value)}
                        placeholder="Search members..."
                        autoFocus
                        className="w-full px-3 py-1.5 border border-slate-200 rounded-md text-sm placeholder-slate-400 focus:outline-none focus:border-red-500 focus:ring-1 focus:ring-red-500" />
                      </div>
                      <div className="max-h-48 overflow-y-auto py-1">
                        {allUsers.map((u) => {
                        const isSelected = assignee?.id === u.id;
                        return (
                          <button
                            key={u.id}
                            onClick={() => {
                              setAssignee(u);
                              setShowAssigneePopup(false);
                            }}
                            className="w-full flex items-center gap-2.5 px-3 py-2 hover:bg-slate-50 transition-colors text-left">
                            
                              <MemberAvatar
                              user={u}
                              size="sm"
                              showTooltip={false} />
                            
                              <span className="text-sm font-medium text-slate-700 flex-1 truncate">
                                {u.name}
                              </span>
                              {isSelected &&
                            <Check className="w-4 h-4 text-red-600" />
                            }
                            </button>);

                      })}
                      </div>
                      <div className="border-t border-slate-100 p-1">
                        <button
                        onClick={() => {
                          setAssignee(null);
                          setShowAssigneePopup(false);
                        }}
                        className="w-full text-left px-3 py-1.5 text-xs font-medium text-slate-500 hover:bg-slate-50 hover:text-slate-700 rounded transition-colors">
                        
                          Remove assignee
                        </button>
                      </div>
                    </motion.div>
                  }
                </AnimatePresence>
              </div>

              {/* Due Date */}
              <div>
                <label className="block text-xs font-semibold text-slate-500 uppercase tracking-wider mb-2">
                  Due Date
                </label>
                <input
                  type="date"
                  value={dueDate}
                  min={(() => {
                    const today = new Date();
                    const year = today.getFullYear();
                    const month = String(today.getMonth() + 1).padStart(2, '0');
                    const day = String(today.getDate()).padStart(2, '0');
                    return `${year}-${month}-${day}`;
                  })()}
                  onChange={(e) => setDueDate(e.target.value)}
                  className="w-full px-3 py-2 text-sm text-slate-700 bg-slate-50 border border-slate-200 rounded-lg focus:bg-white focus:border-red-500 focus:ring-1 focus:ring-red-500 transition-all" />
                
              </div>
            </div>

            {/* Labels */}
            <div>
              <label className="block text-xs font-semibold text-slate-500 uppercase tracking-wider mb-2">
                Labels
              </label>
              <div className="flex flex-wrap gap-2">
                {allLabels.map((label) => {
                  const isSelected = selectedLabels.some(
                    (l) => l.id === label.id
                  );
                  return (
                    <button
                      key={label.id}
                      onClick={() => toggleLabel(label)}
                      className={`transition-all ${isSelected ? 'ring-2 ring-red-500 ring-offset-1 rounded-md' : 'opacity-60 hover:opacity-100 grayscale hover:grayscale-0'}`}>
                      
                      <LabelPill label={label} size="md" />
                    </button>);

                })}
              </div>
            </div>

            {/* Priority */}
            <div>
              <label className="block text-xs font-semibold text-slate-500 uppercase tracking-wider mb-2">
                Priority
              </label>
              <div className="flex flex-wrap gap-2">
                {priorities.map((p) =>
                <button
                  key={p}
                  onClick={() => setPriority(p)}
                  className={`px-3 py-1.5 rounded-lg border transition-all ${priority === p ? 'border-red-500 bg-red-50 ring-1 ring-red-500' : 'border-slate-200 bg-white hover:bg-slate-50'}`}>
                  
                    <PriorityBadge priority={p} showLabel />
                  </button>
                )}
              </div>
            </div>
          </div>

          {/* Footer */}
          <div className="px-6 py-4 bg-slate-50 border-t border-slate-100 flex items-center justify-between">
            <div className="text-xs text-slate-400 font-medium">
              <kbd className="bg-slate-200 text-slate-600 px-1.5 py-0.5 rounded">
                ⌘
              </kbd>{' '}
              +{' '}
              <kbd className="bg-slate-200 text-slate-600 px-1.5 py-0.5 rounded">
                Enter
              </kbd>{' '}
              to create
            </div>
            <div className="flex items-center gap-3">
              <button
                onClick={onClose}
                className="px-4 py-2 text-sm font-medium text-slate-600 hover:text-slate-900 hover:bg-slate-200 rounded-lg transition-colors">
                
                Cancel
              </button>
              <button
                onClick={handleCreate}
                disabled={!title.trim() || isCreating}
                className="px-4 py-2 text-sm font-medium text-white bg-red-600 hover:bg-red-700 disabled:bg-red-300 disabled:cursor-not-allowed rounded-lg transition-colors shadow-sm">
                
                {isCreating ? 'Creating...' : 'Create card'}
              </button>
            </div>
          </div>
        </motion.div>
      </motion.div>
    </AnimatePresence>);

}
