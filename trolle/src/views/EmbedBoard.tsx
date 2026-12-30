import React, { useEffect, useState } from 'react';
import { useParams } from '@/lib/navigation';
import { Loader2 } from 'lucide-react';
import { getPublicBoard, getPublicTasks, type PublicBoardResponse } from '@/lib/api/public';
import type { TaskResponse } from '@/lib/api/types';

export function EmbedBoard() {
  const { id } = useParams();
  const boardId = typeof id === 'string' ? id : Array.isArray(id) ? id[0] : '';
  const [board, setBoard] = useState<PublicBoardResponse | null>(null);
  const [tasks, setTasks] = useState<TaskResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(false);

  useEffect(() => {
    if (!boardId) return;
    let cancelled = false;
    setLoading(true);
    Promise.all([getPublicBoard(boardId), getPublicTasks(boardId).catch(() => [] as TaskResponse[])])
      .then(([b, t]) => {
        if (cancelled) return;
        setBoard(b);
        setTasks(t);
        setError(false);
      })
      .catch(() => {
        if (!cancelled) setError(true);
      })
      .finally(() => {
        if (!cancelled) setLoading(false);
      });
    return () => {
      cancelled = true;
    };
  }, [boardId]);

  return (
    <div className="h-screen w-full bg-slate-50 flex flex-col font-sans overflow-hidden">
      {loading ? (
        <div className="flex-1 flex items-center justify-center gap-2 text-slate-500">
          <Loader2 className="w-4 h-4 animate-spin" /> Loading…
        </div>
      ) : error || !board ? (
        <div className="flex-1 flex items-center justify-center text-sm text-slate-500">
          This board isn&apos;t available publicly.
        </div>
      ) : (
        <div className="flex-1 overflow-x-auto overflow-y-hidden p-4 flex items-start gap-4">
          {board.columns.map((col) => {
            const colTasks = tasks.filter((t) => t.columnId === col.id);
            return (
              <div
                key={col.id}
                className="w-64 flex-shrink-0 flex flex-col max-h-full bg-slate-100/80 rounded-lg border border-slate-200">
                <div className="p-2.5 flex items-center justify-between">
                  <h3 className="font-semibold text-slate-700 text-xs">{col.title}</h3>
                  <span className="text-[10px] font-medium text-slate-500 bg-slate-200 px-1.5 py-0.5 rounded-full">
                    {colTasks.length}
                  </span>
                </div>
                <div className="p-1.5 flex-1 overflow-y-auto space-y-1.5">
                  {colTasks.map((task) => (
                    <div key={task.id} className="bg-white p-2.5 rounded-md border border-slate-200 shadow-sm">
                      {task.labels.length > 0 && (
                        <div className="flex flex-wrap gap-1 mb-1.5">
                          {task.labels.map((l) => (
                            <span
                              key={l.id}
                              className="inline-block w-2.5 h-2.5 rounded-full"
                              style={{ backgroundColor: l.color || '#94a3b8' }} />
                          ))}
                        </div>
                      )}
                      <h4 className="text-xs font-medium text-slate-900 mb-2 leading-snug">{task.title}</h4>
                      <div className="flex items-center gap-1.5 text-[10px] text-slate-400 uppercase">
                        {task.priority}
                        {task.checklistTotal > 0 && (
                          <span>
                            · {task.checklistDone}/{task.checklistTotal}
                          </span>
                        )}
                      </div>
                    </div>
                  ))}
                </div>
              </div>
            );
          })}
        </div>
      )}

      <div className="flex-shrink-0 p-2 bg-white border-t border-slate-200 flex justify-end">
        <a
          href="/"
          target="_blank"
          rel="noreferrer"
          className="text-[10px] font-medium text-slate-400 hover:text-slate-600 transition-colors">
          Powered by Trolle
        </a>
      </div>
    </div>
  );
}
