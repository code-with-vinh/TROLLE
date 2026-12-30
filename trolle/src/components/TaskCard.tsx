import React from 'react';
import { Link } from '@/lib/navigation';
import { motion } from 'framer-motion';
import {
  AlignLeft,
  Paperclip,
  MessageSquare,
  CheckSquare,
  GripVertical,
  Maximize2 } from
'lucide-react';
import { Task } from '@/types/board';
import { LabelPill } from './ui/LabelPill';
import { PriorityBadge } from './ui/PriorityBadge';
import { DueDatePill } from './ui/DueDatePill';
import { MemberAvatar } from './ui/MemberAvatar';
interface TaskCardProps {
  task: Task;
  onClick: () => void;
}
export function TaskCard({ task, onClick }: TaskCardProps) {
  const completedChecklistItems = task.checklist.filter(
    (item) => item.isDone
  ).length;
  const totalChecklistItems = task.checklist.length;
  const hasChecklist = totalChecklistItems > 0;
  const allChecklistDone =
  hasChecklist && completedChecklistItems === totalChecklistItems;
  return (
    <motion.div
      layoutId={`card-${task.id}`}
      onClick={onClick}
      draggable
      onDragStart={(e: any) => {
        e.dataTransfer.setData('taskId', task.id);
        e.dataTransfer.setData('sourceColumnId', task.columnId);
        // Set a slight opacity to show it's being dragged
        setTimeout(() => {
          if (e.target) e.target.style.opacity = '0.5';
        }, 0);
      }}
      onDragEnd={(e: any) => {
        if (e.target) e.target.style.opacity = '1';
      }}
      whileHover={{
        y: -2,
        boxShadow:
        '0 4px 6px -1px rgb(0 0 0 / 0.1), 0 2px 4px -2px rgb(0 0 0 / 0.1)'
      }}
      className="group relative bg-white rounded-xl border border-slate-200 shadow-sm overflow-hidden cursor-pointer flex flex-col">
      
      {/* Hover actions */}
      <div className="absolute top-2 right-2 opacity-0 group-hover:opacity-100 transition-opacity flex items-center gap-1 z-10">
        <Link
          to={`/tasks/${task.id}`}
          onClick={(e) => e.stopPropagation()}
          title="Open full page"
          className="p-1 text-slate-400 hover:text-slate-700 hover:bg-slate-100 rounded transition-colors">
          
          <Maximize2 className="w-3.5 h-3.5" />
        </Link>
        <div className="text-slate-400 cursor-grab active:cursor-grabbing">
          <GripVertical className="w-4 h-4" />
        </div>
      </div>

      {/* Cover Color */}
      {task.coverColor && <div className={`h-8 w-full ${task.coverColor}`} />}

      <div className="p-3 flex flex-col gap-2.5">
        {/* Labels */}
        {task.labels.length > 0 &&
        <div className="flex flex-wrap gap-1">
            {task.labels.map((label) =>
          <LabelPill key={label.id} label={label} />
          )}
          </div>
        }

        {/* Title */}
        <h4 className="text-sm font-medium text-slate-900 leading-snug pr-4">
          {task.title}
        </h4>

        {/* Blocked Indicator */}
        {task.blockedReason &&
        <div className="bg-rose-50 text-rose-700 text-xs px-2 py-1 rounded border border-rose-200 font-medium">
            Blocked
          </div>
        }

        {/* Metadata Row 1: Icons */}
        <div className="flex items-center gap-3 text-slate-500 text-xs">
          {task.description &&
          <div
            className="flex items-center gap-1"
            title="This task has a description">
            
              <AlignLeft className="w-3.5 h-3.5" />
            </div>
          }
          {task.attachmentsCount > 0 &&
          <div className="flex items-center gap-1" title="Attachments">
              <Paperclip className="w-3.5 h-3.5" />
              <span>{task.attachmentsCount}</span>
            </div>
          }
          {task.comments.length > 0 &&
          <div className="flex items-center gap-1" title="Comments">
              <MessageSquare className="w-3.5 h-3.5" />
              <span>{task.comments.length}</span>
            </div>
          }
          {hasChecklist &&
          <div
            className={`flex items-center gap-1 ${allChecklistDone ? 'text-emerald-600 bg-emerald-50 px-1 rounded' : ''}`}
            title="Checklist items">
            
              <CheckSquare className="w-3.5 h-3.5" />
              <span>
                {completedChecklistItems}/{totalChecklistItems}
              </span>
            </div>
          }
        </div>

        {/* Metadata Row 2: Dates, Priority, Assignee */}
        <div className="flex items-center justify-between mt-1 pt-2 border-t border-slate-100">
          <div className="flex items-center gap-2">
            <PriorityBadge priority={task.priority} />
            {task.dueDate && <DueDatePill date={task.dueDate} />}
          </div>

          {task.assignee && <MemberAvatar user={task.assignee} size="sm" />}
        </div>
      </div>
    </motion.div>);

}