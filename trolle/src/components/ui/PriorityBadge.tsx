import React from 'react';
import { ArrowDown, ArrowRight, ArrowUp, AlertCircle } from 'lucide-react';
import { Priority } from '@/types/board';
interface PriorityBadgeProps {
  priority: Priority;
  showLabel?: boolean;
}
export function PriorityBadge({
  priority,
  showLabel = false
}: PriorityBadgeProps) {
  const config = {
    Low: {
      icon: ArrowDown,
      color: 'text-slate-500',
      bg: 'bg-slate-100'
    },
    Medium: {
      icon: ArrowRight,
      color: 'text-blue-500',
      bg: 'bg-blue-50'
    },
    High: {
      icon: ArrowUp,
      color: 'text-orange-500',
      bg: 'bg-orange-50'
    },
    Urgent: {
      icon: AlertCircle,
      color: 'text-red-500',
      bg: 'bg-red-50'
    }
  };
  const { icon: Icon, color, bg } = config[priority];
  return (
    <div
      className={`inline-flex items-center gap-1 ${showLabel ? `${bg} px-2 py-1 rounded-md` : ''}`}
      title={`Priority: ${priority}`}>
      
      <Icon className={`w-4 h-4 ${color}`} strokeWidth={2.5} />
      {showLabel &&
      <span className={`text-xs font-medium ${color}`}>{priority}</span>
      }
    </div>);

}