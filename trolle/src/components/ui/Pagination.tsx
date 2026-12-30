import React from 'react';
import { ChevronLeft, ChevronRight } from 'lucide-react';

/**
 * Compact list pagination: a "showing a–b of N" range plus Prev/Next controls.
 * Renders nothing when there is no data; hides the controls for a single page.
 */
export function Pagination({
  page,
  pageCount,
  total,
  pageSize,
  onChange,
}: {
  page: number;
  pageCount: number;
  total: number;
  pageSize: number;
  onChange: (page: number) => void;
}) {
  if (total === 0) return null;
  const from = (page - 1) * pageSize + 1;
  const to = Math.min(page * pageSize, total);

  return (
    <div className="mt-4 flex items-center justify-between">
      <span className="text-xs text-slate-500 tabular-nums">
        Showing {from}–{to} of {total}
      </span>
      {pageCount > 1 && (
        <div className="flex items-center gap-1">
          <button
            onClick={() => onChange(Math.max(1, page - 1))}
            disabled={page === 1}
            className="inline-flex items-center gap-1 px-2.5 py-1.5 text-sm font-medium text-slate-600 bg-white border border-slate-200 rounded-md hover:bg-slate-50 disabled:opacity-40 disabled:cursor-not-allowed transition-colors">
            <ChevronLeft className="w-4 h-4" /> Prev
          </button>
          <span className="px-3 text-sm font-medium text-slate-700 tabular-nums">
            {page} / {pageCount}
          </span>
          <button
            onClick={() => onChange(Math.min(pageCount, page + 1))}
            disabled={page === pageCount}
            className="inline-flex items-center gap-1 px-2.5 py-1.5 text-sm font-medium text-slate-600 bg-white border border-slate-200 rounded-md hover:bg-slate-50 disabled:opacity-40 disabled:cursor-not-allowed transition-colors">
            Next <ChevronRight className="w-4 h-4" />
          </button>
        </div>
      )}
    </div>
  );
}
