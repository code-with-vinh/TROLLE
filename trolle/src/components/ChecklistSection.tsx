import React, { useState } from 'react';
import { CheckSquare, X } from 'lucide-react';
import { ChecklistItem } from '@/types/board';

interface ChecklistSectionProps {
  items: ChecklistItem[];
  onAdd?: (title: string) => void | Promise<void>;
  onToggle?: (item: ChecklistItem) => void | Promise<void>;
  onDelete?: (item: ChecklistItem) => void | Promise<void>;
}

export function ChecklistSection({ items, onAdd, onToggle, onDelete }: ChecklistSectionProps) {
  const [adding, setAdding] = useState(false);
  const [draft, setDraft] = useState('');

  const interactive = Boolean(onAdd || onToggle || onDelete);
  if (items.length === 0 && !interactive) return null;

  const completedCount = items.filter((i) => i.isDone).length;
  const progress = items.length === 0 ? 0 : Math.round((completedCount / items.length) * 100);

  const submitDraft = async () => {
    const title = draft.trim();
    if (!title || !onAdd) return;
    setDraft('');
    setAdding(false);
    await onAdd(title);
  };

  return (
    <div className="mt-8">
      <div className="flex items-center gap-2 mb-4">
        <CheckSquare className="w-5 h-5 text-slate-700" />
        <h3 className="text-base font-semibold text-slate-900">Checklist</h3>
      </div>

      {items.length > 0 &&
      <div className="flex items-center gap-3 mb-4">
        <span className="text-xs font-medium text-slate-500 w-8">{progress}%</span>
        <div className="flex-1 h-2 bg-slate-200 rounded-full overflow-hidden">
          <div
            className={`h-full rounded-full ${progress === 100 ? 'bg-emerald-500' : 'bg-red-500'}`}
            style={{ width: `${progress}%`, transition: 'width 0.3s ease' }} />
        </div>
      </div>
      }

      <div className="space-y-2">
        {items.map((item) =>
        <div key={item.id} className="flex items-start gap-3 group">
            <input
            type="checkbox"
            checked={item.isDone}
            onChange={() => onToggle?.(item)}
            className="mt-1 w-4 h-4 rounded border-slate-300 text-red-600 focus:ring-red-500 cursor-pointer" />
            <div className={`flex-1 text-sm py-0.5 ${item.isDone ? 'line-through text-slate-500' : 'text-slate-700'}`}>
              {item.title}
            </div>
            {onDelete &&
            <button
              onClick={() => onDelete(item)}
              className="opacity-0 group-hover:opacity-100 p-1 text-slate-400 hover:text-rose-600 rounded transition-all"
              title="Delete item">
              <X className="w-3.5 h-3.5" />
            </button>
            }
          </div>
        )}
      </div>

      {onAdd && (
        adding ?
        <div className="mt-3 flex items-center gap-2">
          <input
            autoFocus
            value={draft}
            onChange={(e) => setDraft(e.target.value)}
            onKeyDown={(e) => {
              if (e.key === 'Enter') submitDraft();
              if (e.key === 'Escape') { setDraft(''); setAdding(false); }
            }}
            placeholder="Add an item..."
            className="flex-1 px-3 py-1.5 text-sm bg-white border border-red-400 rounded-md focus:outline-none focus:ring-2 focus:ring-red-200" />
          <button
            onClick={submitDraft}
            disabled={!draft.trim()}
            className="bg-red-600 hover:bg-red-700 disabled:bg-red-300 text-white text-sm font-medium px-3 py-1.5 rounded-md transition-colors">
            Add
          </button>
          <button
            onClick={() => { setDraft(''); setAdding(false); }}
            className="p-1.5 text-slate-500 hover:text-slate-800 hover:bg-slate-200 rounded-md transition-colors">
            <X className="w-4 h-4" />
          </button>
        </div> :
        <button
          onClick={() => setAdding(true)}
          className="mt-3 text-sm font-medium text-slate-500 hover:text-slate-900 bg-slate-100 hover:bg-slate-200 px-3 py-1.5 rounded-md transition-colors">
          Add an item
        </button>
      )}
    </div>);

}
