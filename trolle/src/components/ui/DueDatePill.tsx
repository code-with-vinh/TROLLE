import React from 'react';
import { Calendar } from 'lucide-react';
interface DueDatePillProps {
  date: string;
}
export function DueDatePill({ date }: DueDatePillProps) {
  const dueDate = new Date(date);
  const today = new Date('2026-05-24T00:00:00Z'); // Fixed today's date based on metadata
  const isOverdue = dueDate < today;
  const isSoon =
  dueDate.getTime() - today.getTime() < 3 * 24 * 60 * 60 * 1000 && !isOverdue;
  let colorClass = 'text-slate-500 bg-slate-100 border-slate-200';
  if (isOverdue) {
    colorClass = 'text-red-700 bg-red-50 border-red-200';
  } else if (isSoon) {
    colorClass = 'text-amber-700 bg-amber-50 border-amber-200';
  }
  const formattedDate = dueDate.toLocaleDateString('en-US', {
    month: 'short',
    day: 'numeric'
  });
  return (
    <div
      className={`inline-flex items-center gap-1 px-1.5 py-0.5 rounded border text-[11px] font-medium ${colorClass}`}>
      
      <Calendar className="w-3 h-3" />
      <span>{formattedDate}</span>
    </div>);

}