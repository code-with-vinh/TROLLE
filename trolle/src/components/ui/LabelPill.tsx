import React from 'react';
import { Label } from '@/types/board';
interface LabelPillProps {
  label: Label;
  size?: 'sm' | 'md';
}
export function LabelPill({ label, size = 'sm' }: LabelPillProps) {
  const colorStyles = {
    emerald: 'bg-emerald-100 text-emerald-700 border-emerald-200',
    sky: 'bg-sky-100 text-sky-700 border-sky-200',
    amber: 'bg-amber-100 text-amber-700 border-amber-200',
    rose: 'bg-rose-100 text-rose-700 border-rose-200',
    violet: 'bg-violet-100 text-violet-700 border-violet-200',
    slate: 'bg-slate-100 text-slate-700 border-slate-200'
  };
  const sizeStyles = {
    sm: 'px-1.5 py-0.5 text-[10px] font-semibold',
    md: 'px-2.5 py-1 text-xs font-medium'
  };
  return (
    <span
      className={`inline-flex items-center rounded-md border ${colorStyles[label.color]} ${sizeStyles[size]}`}>
      
      {label.name}
    </span>);

}