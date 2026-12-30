import React, { useEffect, useState } from 'react';
import { Link, useParams } from '@/lib/navigation';
import { TrolleLogo } from '../components/ui/TrolleLogo';
import { Loader2, X } from 'lucide-react';
import { getPublicBoard, getPublicTasks, type PublicBoardResponse } from '@/lib/api/public';
import type { TaskResponse } from '@/lib/api/types';

function LabelDot({ color }: { color?: string | null }) {
  return <span className="inline-block w-2.5 h-2.5 rounded-full" style={{ backgroundColor: color || '#94a3b8' }} />;
}

export function PublicBoard() {
  const { id } = useParams();
  const boardId = typeof id === 'string' ? id : Array.isArray(id) ? id[0] : '';
  const [board, setBoard] = useState<PublicBoardResponse | null>(null);
  const [tasks, setTasks] = useState<TaskResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [selectedTask, setSelectedTask] = useState<TaskResponse | null>(null);

  useEffect(() => {
    if (!boardId) return;
    let cancelled = false;
    setLoading(true);
    Promise.all([getPublicBoard(boardId), getPublicTasks(boardId).catch(() => [] as TaskResponse[])])
      .then(([b, t]) => {
        if (cancelled) return;
        setBoard(b);
        setTasks(t);
        setError(null);
      })
      .catch((err: Error) => {
        if (!cancelled) setError(err.message);
      })
      .finally(() => {
        if (!cancelled) setLoading(false);
      });
    return () => {
      cancelled = true;
    };
  }, [boardId]);

  return (
    <div className="min-h-screen bg-slate-50 flex flex-col font-sans">
      <header className="sticky top-0 z-30 bg-white border-b border-slate-200 px-4 h-14 flex items-center justify-between flex-shrink-0 shadow-sm">
        <div className="flex items-center gap-3">
          <Link to="/" className="flex items-center gap-2">
            <TrolleLogo className="w-6 h-6" />
            <span className="font-bold text-slate-900 tracking-tight">Trolle</span>
          </Link>
          <span className="px-2 py-0.5 bg-slate-100 text-slate-600 text-xs font-semibold rounded uppercase tracking-wider">
            Public board
          </span>
        </div>
        <div className="absolute left-1/2 -translate-x-1/2 font-semibold text-slate-800 truncate max-w-xs">
          {board?.title ?? ''}
        </div>
        <div className="flex items-center gap-3">
          <Link to="/login" className="text-sm font-medium text-slate-600 hover:text-slate-900 transition-colors">
            Log in
          </Link>
          <Link
            to="/register"
            className="px-3 py-1.5 bg-red-600 hover:bg-red-700 text-white text-sm font-medium rounded-md transition-colors shadow-sm">
            Sign up to interact
          </Link>
        </div>
      </header>

      {loading ? (
        <div className="flex-1 flex items-center justify-center gap-2 text-slate-500">
          <Loader2 className="w-5 h-5 animate-spin" /> Loading board…
        </div>
      ) : error || !board ? (
        <div className="flex-1 flex flex-col items-center justify-center text-center p-8">
          <h2 className="text-lg font-semibold text-slate-900">This board isn&apos;t public</h2>
          <p className="text-sm text-slate-500 mt-1">{error || 'It may be private or no longer exist.'}</p>
        </div>
      ) : (
        <div className="flex-1 overflow-x-auto overflow-y-hidden p-6 flex items-start gap-6">
          {board.columns.map((col) => {
            const colTasks = tasks.filter((t) => t.columnId === col.id);
            return (
              <div
                key={col.id}
                className="w-72 flex-shrink-0 flex flex-col max-h-full bg-slate-100/50 rounded-xl border border-slate-200">
                <div className="p-3 flex items-center justify-between">
                  <h3 className="font-semibold text-slate-700 text-sm">{col.title}</h3>
                  <span className="text-xs font-medium text-slate-500 bg-slate-200 px-2 py-0.5 rounded-full">
                    {colTasks.length}
                  </span>
                </div>
                <div className="p-2 flex-1 overflow-y-auto space-y-2">
                  {colTasks.map((task) => (
                    <div
                      key={task.id}
                      onClick={() => setSelectedTask(task)}
                      className="bg-white p-3 rounded-lg border border-slate-200 shadow-sm cursor-pointer hover:border-red-300 transition-colors">
                      {task.labels.length > 0 && (
                        <div className="flex flex-wrap items-center gap-1.5 mb-2">
                          {task.labels.map((l) => (
                            <LabelDot key={l.id} color={l.color} />
                          ))}
                        </div>
                      )}
                      <h4 className="text-sm font-medium text-slate-900 leading-snug">{task.title}</h4>
                      <div className="mt-2 flex items-center gap-2 text-xs text-slate-400">
                        <span className="uppercase tracking-wide">{task.priority}</span>
                        {task.checklistTotal > 0 && (
                          <span>
                            {task.checklistDone}/{task.checklistTotal}
                          </span>
                        )}
                      </div>
                    </div>
                  ))}
                  {colTasks.length === 0 && (
                    <div className="px-2 py-3 text-xs text-slate-400">No tasks.</div>
                  )}
                </div>
              </div>
            );
          })}
        </div>
      )}

      {selectedTask && (
        <div className="fixed inset-0 z-50 flex justify-end">
          <div className="absolute inset-0 bg-slate-900/20 backdrop-blur-sm" onClick={() => setSelectedTask(null)} />
          <div className="relative w-full max-w-2xl bg-white shadow-2xl flex flex-col h-full border-l border-slate-200">
            <div className="bg-red-50 border-b border-red-100 px-6 py-3 flex items-center justify-between">
              <span className="text-sm text-red-800 font-medium">Sign up to comment and collaborate</span>
              <Link to="/register" className="text-sm font-bold text-red-600 hover:text-red-700">
                Create account
              </Link>
            </div>
            <div className="flex-1 overflow-y-auto p-6">
              <h2 className="text-2xl font-bold text-slate-900 mb-6 pr-8">{selectedTask.title}</h2>
              <h3 className="font-semibold text-slate-900 mb-2">Description</h3>
              <div className="text-sm text-slate-700 whitespace-pre-wrap bg-slate-50 p-4 rounded-lg border border-slate-200 mb-6">
                {selectedTask.description || 'No description provided.'}
              </div>
              <div className="flex flex-wrap items-center gap-4 text-sm">
                <div>
                  <span className="text-xs font-semibold text-slate-500 uppercase mr-2">Priority</span>
                  {selectedTask.priority}
                </div>
                {selectedTask.labels.length > 0 && (
                  <div className="flex items-center gap-1.5">
                    <span className="text-xs font-semibold text-slate-500 uppercase mr-1">Labels</span>
                    {selectedTask.labels.map((l) => (
                      <span key={l.id} className="inline-flex items-center gap-1 text-xs text-slate-700">
                        <LabelDot color={l.color} />
                        {l.name}
                      </span>
                    ))}
                  </div>
                )}
              </div>
            </div>
            <button
              onClick={() => setSelectedTask(null)}
              className="absolute top-16 right-4 p-2 bg-white rounded-full shadow-md text-slate-500 hover:text-slate-900">
              <X className="w-5 h-5" />
            </button>
          </div>
        </div>
      )}
    </div>
  );
}
