import React, { useEffect, useState, useRef } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import {
  Filter,
  ChevronDown,
  Check,
  ArrowDownAZ,
  Bookmark } from
'lucide-react';
import { Priority, Label, User, PRIORITIES } from '@/types/board';
import { MemberAvatar } from './ui/MemberAvatar';
import { LabelPill } from './ui/LabelPill';
import { PriorityBadge } from './ui/PriorityBadge';
export interface FilterState {
  assignees: string[];
  labels: string[];
  priorities: Priority[];
  dueDate: string | null;
  sortBy: 'manual' | 'priority' | 'dueDate' | 'title' | 'created';
}
interface BoardFilterBarProps {
  filters: FilterState;
  onChange: (filters: FilterState) => void;
  members: User[];
  labels: Label[];
}
export function BoardFilterBar({ filters, onChange, members, labels }: BoardFilterBarProps) {
  const [activeDropdown, setActiveDropdown] = useState<string | null>(null);
  const dropdownRef = useRef<HTMLDivElement>(null);
  const allUsers = members;
  const allLabels = labels;
  const allPriorities = PRIORITIES;
  const dueDates = [
  {
    id: 'overdue',
    label: 'Overdue'
  },
  {
    id: 'today',
    label: 'Due today'
  },
  {
    id: 'week',
    label: 'Due this week'
  },
  {
    id: 'none',
    label: 'No due date'
  }];

  const sortOptions = [
  {
    id: 'manual',
    label: 'Manual'
  },
  {
    id: 'priority',
    label: 'Priority'
  },
  {
    id: 'dueDate',
    label: 'Due date'
  },
  {
    id: 'title',
    label: 'Title (A → Z)'
  },
  {
    id: 'created',
    label: 'Recently created'
  }] as
  const;
  useEffect(() => {
    function handleClickOutside(e: MouseEvent) {
      if (
      dropdownRef.current &&
      !dropdownRef.current.contains(e.target as Node))
      {
        setActiveDropdown(null);
      }
    }
    if (activeDropdown) {
      document.addEventListener('mousedown', handleClickOutside);
      return () => document.removeEventListener('mousedown', handleClickOutside);
    }
  }, [activeDropdown]);
  const hasActiveFilters =
  filters.assignees.length > 0 ||
  filters.labels.length > 0 ||
  filters.priorities.length > 0 ||
  filters.dueDate !== null;
  const clearAll = () => {
    onChange({
      ...filters,
      assignees: [],
      labels: [],
      priorities: [],
      dueDate: null
    });
  };
  const toggleAssignee = (id: string) => {
    const next = filters.assignees.includes(id) ?
    filters.assignees.filter((a) => a !== id) :
    [...filters.assignees, id];
    onChange({
      ...filters,
      assignees: next
    });
  };
  const toggleLabel = (id: string) => {
    const next = filters.labels.includes(id) ?
    filters.labels.filter((l) => l !== id) :
    [...filters.labels, id];
    onChange({
      ...filters,
      labels: next
    });
  };
  const togglePriority = (p: Priority) => {
    const next = filters.priorities.includes(p) ?
    filters.priorities.filter((x) => x !== p) :
    [...filters.priorities, p];
    onChange({
      ...filters,
      priorities: next
    });
  };
  const setDueDate = (id: string | null) => {
    onChange({
      ...filters,
      dueDate: id
    });
    setActiveDropdown(null);
  };
  const setSortBy = (id: FilterState['sortBy']) => {
    onChange({
      ...filters,
      sortBy: id
    });
    setActiveDropdown(null);
  };
  const views = [
  {
    id: 'my-tasks',
    label: 'My tasks'
  },
  {
    id: 'high-priority',
    label: 'High priority'
  },
  {
    id: 'due-this-week',
    label: 'Due this week'
  }];

  return (
    <div className="px-6 py-3 border-b border-slate-200 bg-white flex items-center justify-between flex-shrink-0">
      <div className="flex items-center gap-3 flex-wrap" ref={dropdownRef}>
        {/* Views Dropdown */}
        <div className="relative mr-2 pr-4 border-r border-slate-200">
          <button
            onClick={() =>
            setActiveDropdown((s) => s === 'views' ? null : 'views')
            }
            className="flex items-center gap-2 text-sm font-medium text-slate-700 hover:text-slate-900 transition-colors">
            
            <Bookmark className="w-4 h-4 text-slate-400" />
            Views
            <ChevronDown className="w-3 h-3 text-slate-400" />
          </button>
          <AnimatePresence>
            {activeDropdown === 'views' &&
            <DropdownMenu>
                <div className="py-1">
                  {views.map((v) =>
                <button
                  key={v.id}
                  onClick={() => setActiveDropdown(null)}
                  className="w-full flex items-center gap-2.5 px-3 py-2 hover:bg-slate-50 transition-colors text-left">
                  
                      <span className="text-sm font-medium text-slate-700">
                        {v.label}
                      </span>
                    </button>
                )}
                </div>
                <div className="border-t border-slate-100 p-1">
                  <button className="w-full text-left px-3 py-1.5 text-xs font-medium text-red-600 hover:bg-red-50 rounded transition-colors">
                    + Save current view
                  </button>
                </div>
              </DropdownMenu>
            }
          </AnimatePresence>
        </div>

        <div className="flex items-center gap-2 text-sm font-medium text-slate-500 mr-2">
          <Filter className="w-4 h-4" />
          Filter
        </div>

        {/* Assignee Dropdown */}
        <div className="relative">
          <FilterChip
            label="Assignee"
            count={filters.assignees.length}
            isActive={filters.assignees.length > 0}
            isOpen={activeDropdown === 'assignee'}
            onClick={() =>
            setActiveDropdown((s) => s === 'assignee' ? null : 'assignee')
            } />
          
          <AnimatePresence>
            {activeDropdown === 'assignee' &&
            <DropdownMenu>
                <div className="p-2 border-b border-slate-100">
                  <input
                  type="text"
                  placeholder="Search members..."
                  autoFocus
                  className="w-full px-3 py-1.5 border border-slate-200 rounded-md text-sm placeholder-slate-400 focus:outline-none focus:border-red-500 focus:ring-1 focus:ring-red-500" />
                
                </div>
                <div className="max-h-64 overflow-y-auto py-1">
                  {allUsers.map((u) =>
                <button
                  key={u.id}
                  onClick={() => toggleAssignee(u.id)}
                  className="w-full flex items-center gap-2.5 px-3 py-2 hover:bg-slate-50 transition-colors text-left">
                  
                      <MemberAvatar user={u} size="sm" showTooltip={false} />
                      <span className="text-sm font-medium text-slate-700 flex-1 truncate">
                        {u.name}
                      </span>
                      {filters.assignees.includes(u.id) &&
                  <Check className="w-4 h-4 text-red-600" />
                  }
                    </button>
                )}
                </div>
                {filters.assignees.length > 0 &&
              <div className="border-t border-slate-100 p-1">
                    <button
                  onClick={() =>
                  onChange({
                    ...filters,
                    assignees: []
                  })
                  }
                  className="w-full text-left px-3 py-1.5 text-xs font-medium text-slate-500 hover:bg-slate-50 hover:text-slate-700 rounded transition-colors">
                  
                      Clear assignees
                    </button>
                  </div>
              }
              </DropdownMenu>
            }
          </AnimatePresence>
        </div>

        {/* Label Dropdown */}
        <div className="relative">
          <FilterChip
            label="Label"
            count={filters.labels.length}
            isActive={filters.labels.length > 0}
            isOpen={activeDropdown === 'label'}
            onClick={() =>
            setActiveDropdown((s) => s === 'label' ? null : 'label')
            } />
          
          <AnimatePresence>
            {activeDropdown === 'label' &&
            <DropdownMenu>
                <div className="max-h-64 overflow-y-auto p-2 space-y-1">
                  {allLabels.map((l) =>
                <button
                  key={l.id}
                  onClick={() => toggleLabel(l.id)}
                  className="w-full flex items-center gap-2.5 px-2 py-1.5 hover:bg-slate-50 rounded transition-colors text-left">
                  
                      <div className="flex-1">
                        <LabelPill label={l} size="md" />
                      </div>
                      {filters.labels.includes(l.id) &&
                  <Check className="w-4 h-4 text-red-600" />
                  }
                    </button>
                )}
                </div>
                {filters.labels.length > 0 &&
              <div className="border-t border-slate-100 p-1">
                    <button
                  onClick={() =>
                  onChange({
                    ...filters,
                    labels: []
                  })
                  }
                  className="w-full text-left px-3 py-1.5 text-xs font-medium text-slate-500 hover:bg-slate-50 hover:text-slate-700 rounded transition-colors">
                  
                      Clear labels
                    </button>
                  </div>
              }
              </DropdownMenu>
            }
          </AnimatePresence>
        </div>

        {/* Priority Dropdown */}
        <div className="relative">
          <FilterChip
            label="Priority"
            count={filters.priorities.length}
            isActive={filters.priorities.length > 0}
            isOpen={activeDropdown === 'priority'}
            onClick={() =>
            setActiveDropdown((s) => s === 'priority' ? null : 'priority')
            } />
          
          <AnimatePresence>
            {activeDropdown === 'priority' &&
            <DropdownMenu>
                <div className="p-2 space-y-1">
                  {allPriorities.map((p) =>
                <button
                  key={p}
                  onClick={() => togglePriority(p)}
                  className="w-full flex items-center gap-2.5 px-2 py-1.5 hover:bg-slate-50 rounded transition-colors text-left">
                  
                      <div className="flex-1">
                        <PriorityBadge priority={p} showLabel />
                      </div>
                      {filters.priorities.includes(p) &&
                  <Check className="w-4 h-4 text-red-600" />
                  }
                    </button>
                )}
                </div>
                {filters.priorities.length > 0 &&
              <div className="border-t border-slate-100 p-1">
                    <button
                  onClick={() =>
                  onChange({
                    ...filters,
                    priorities: []
                  })
                  }
                  className="w-full text-left px-3 py-1.5 text-xs font-medium text-slate-500 hover:bg-slate-50 hover:text-slate-700 rounded transition-colors">
                  
                      Clear priorities
                    </button>
                  </div>
              }
              </DropdownMenu>
            }
          </AnimatePresence>
        </div>

        {/* Due Date Dropdown */}
        <div className="relative">
          <FilterChip
            label="Due date"
            count={filters.dueDate ? 1 : 0}
            isActive={filters.dueDate !== null}
            isOpen={activeDropdown === 'dueDate'}
            onClick={() =>
            setActiveDropdown((s) => s === 'dueDate' ? null : 'dueDate')
            } />
          
          <AnimatePresence>
            {activeDropdown === 'dueDate' &&
            <DropdownMenu>
                <div className="py-1">
                  {dueDates.map((d) =>
                <button
                  key={d.id}
                  onClick={() => setDueDate(d.id)}
                  className="w-full flex items-center gap-2.5 px-3 py-2 hover:bg-slate-50 transition-colors text-left">
                  
                      <span className="text-sm font-medium text-slate-700 flex-1">
                        {d.label}
                      </span>
                      {filters.dueDate === d.id &&
                  <Check className="w-4 h-4 text-red-600" />
                  }
                    </button>
                )}
                </div>
                {filters.dueDate &&
              <div className="border-t border-slate-100 p-1">
                    <button
                  onClick={() => setDueDate(null)}
                  className="w-full text-left px-3 py-1.5 text-xs font-medium text-slate-500 hover:bg-slate-50 hover:text-slate-700 rounded transition-colors">
                  
                      Clear due date
                    </button>
                  </div>
              }
              </DropdownMenu>
            }
          </AnimatePresence>
        </div>

        {/* Sort Dropdown */}
        <div className="relative">
          <button
            onClick={() =>
            setActiveDropdown((s) => s === 'sort' ? null : 'sort')
            }
            className={`flex items-center gap-2 px-3 py-1.5 rounded-md text-sm font-medium transition-colors ${filters.sortBy !== 'manual' ? 'bg-red-50 text-red-700' : 'bg-slate-100 text-slate-700 hover:bg-slate-200'}`}>
            
            <ArrowDownAZ className="w-4 h-4" />
            Sort
            {filters.sortBy !== 'manual' &&
            <span className="text-xs font-bold bg-red-200 text-red-800 px-1.5 rounded">
                1
              </span>
            }
          </button>
          <AnimatePresence>
            {activeDropdown === 'sort' &&
            <DropdownMenu align="left">
                <div className="px-3 py-2 border-b border-slate-100">
                  <span className="text-xs font-semibold text-slate-500 uppercase tracking-wider">
                    Sort by
                  </span>
                </div>
                <div className="py-1">
                  {sortOptions.map((opt) =>
                <button
                  key={opt.id}
                  onClick={() => setSortBy(opt.id)}
                  className="w-full flex items-center gap-2.5 px-3 py-2 hover:bg-slate-50 transition-colors text-left">
                  
                      <span
                    className={`text-sm flex-1 ${filters.sortBy === opt.id ? 'font-semibold text-red-700' : 'font-medium text-slate-700'}`}>
                    
                        {opt.label}
                      </span>
                      {filters.sortBy === opt.id &&
                  <Check className="w-4 h-4 text-red-600" />
                  }
                    </button>
                )}
                </div>
              </DropdownMenu>
            }
          </AnimatePresence>
        </div>

        {hasActiveFilters &&
        <button
          onClick={clearAll}
          className="text-sm font-medium text-slate-500 hover:text-slate-800 transition-colors ml-2">
          
            Clear all
          </button>
        }
      </div>
    </div>);

}
function FilterChip({
  label,
  count,
  isActive,
  isOpen,
  onClick






}: {label: string;count: number;isActive: boolean;isOpen: boolean;onClick: () => void;}) {
  return (
    <button
      onClick={onClick}
      className={`flex items-center gap-1.5 px-3 py-1.5 rounded-md text-sm font-medium transition-colors border ${isActive ? 'bg-red-50 border-red-200 text-red-700' : isOpen ? 'bg-slate-100 border-slate-300 text-slate-800' : 'bg-white border-slate-200 text-slate-600 hover:bg-slate-50 hover:border-slate-300'}`}>
      
      {label}
      {count > 0 &&
      <span
        className={`flex items-center justify-center w-4 h-4 text-[10px] font-bold rounded-full ${isActive ? 'bg-red-200 text-red-800' : 'bg-slate-200 text-slate-700'}`}>
        
          {count}
        </span>
      }
      <ChevronDown
        className={`w-3.5 h-3.5 transition-transform ${isOpen ? 'rotate-180' : ''}`} />
      
    </button>);

}
function DropdownMenu({
  children,
  align = 'left'



}: {children: React.ReactNode;align?: 'left' | 'right';}) {
  return (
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
      className={`absolute ${align === 'left' ? 'left-0' : 'right-0'} top-full mt-2 w-64 bg-white border border-slate-200 rounded-lg shadow-xl z-30 overflow-hidden`}>
      
      {children}
    </motion.div>);

}