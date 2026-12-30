import React, { useCallback, useEffect, useState } from 'react';
import { motion } from 'framer-motion';
import { Trash2, RotateCcw, AlertCircle, ListChecks, Loader2 } from 'lucide-react';
import { getMyBoards } from '@/lib/api/boards';
import { getDeletedTasks, restoreTask } from '@/lib/api/tasks';
import type { TaskResponse } from '@/lib/api/types';

type TrashedTask = TaskResponse & { boardTitle: string };

const RETENTION_DAYS = 30;

function daysLeft(deletedAt?: string | null): number {
  if (!deletedAt) return RETENTION_DAYS;
  const deleted = new Date(deletedAt).getTime();
  const elapsed = Math.floor((Date.now() - deleted) / (1000 * 60 * 60 * 24));
  return Math.max(0, RETENTION_DAYS - elapsed);
}

export function Trash() {
  const [items, setItems] = useState<TrashedTask[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [restoring, setRestoring] = useState<string | null>(null);

  const load = useCallback(async () => {
    setLoading(true);
    try {
      const boards = await getMyBoards();
      const pages = await Promise.all(
        boards.map((b) =>
          getDeletedTasks({ boardId: b.id, size: 100 })
            .then((page) => page.content.map((t) => ({ ...t, boardTitle: b.title })))
            .catch(() => [] as TrashedTask[]),
        ),
      );
      const all = pages.flat().sort((a, b) => {
        const ta = a.deletedAt ? new Date(a.deletedAt).getTime() : 0;
        const tb = b.deletedAt ? new Date(b.deletedAt).getTime() : 0;
        return tb - ta;
      });
      setItems(all);
      setError(null);
    } catch (err) {
      setError((err as Error).message);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    load();
  }, [load]);

  const handleRestore = async (id: string) => {
    setRestoring(id);
    const snapshot = items;
    setItems((prev) => prev.filter((t) => t.id !== id));
    try {
      await restoreTask(id);
    } catch {
      setItems(snapshot);
    } finally {
      setRestoring(null);
    }
  };

  return (
    <div className="max-w-4xl mx-auto p-8">
      <div className="flex items-center gap-3 mb-2">
        <Trash2 className="w-7 h-7 text-slate-400" />
        <div>
          <h1 className="text-2xl font-bold text-slate-900">Trash</h1>
          <p className="text-sm text-slate-500">
            Deleted tasks you can restore. Boards are removed permanently and are not shown here.
          </p>
        </div>
      </div>

      {/* Notice */}
      <div className="bg-amber-50 border border-amber-200 rounded-lg p-3 flex items-start gap-3 my-6">
        <AlertCircle className="w-4 h-4 text-amber-600 mt-0.5 flex-shrink-0" />
        <p className="text-sm text-amber-800">
          You can restore deleted tasks within {RETENTION_DAYS} days of deletion. After that, they are
          permanently removed.
        </p>
      </div>

      {loading ? (
        <div className="flex items-center justify-center gap-2 p-12 text-slate-500">
          <Loader2 className="w-5 h-5 animate-spin" /> Loading trash…
        </div>
      ) : error ? (
        <div className="bg-white border border-slate-200 rounded-xl p-10 text-center text-sm text-rose-600">
          {error}
        </div>
      ) : items.length === 0 ? (
        <div className="bg-white border border-slate-200 rounded-xl p-12 text-center">
          <Trash2 className="w-12 h-12 text-slate-300 mx-auto mb-3" />
          <h3 className="font-semibold text-slate-900">Trash is empty</h3>
          <p className="text-sm text-slate-500 mt-1">Deleted tasks will appear here.</p>
        </div>
      ) : (
        <div className="bg-white border border-slate-200 rounded-xl shadow-sm overflow-hidden divide-y divide-slate-100">
          {items.map((item, i) => {
            const left = daysLeft(item.deletedAt);
            return (
              <motion.div
                key={item.id}
                initial={{ opacity: 0, y: 5 }}
                animate={{ opacity: 1, y: 0 }}
                transition={{ delay: Math.min(i * 0.04, 0.3) }}
                className="flex items-center gap-4 px-4 py-3 hover:bg-slate-50 transition-colors group">
                <div className="p-2 bg-red-50 rounded-lg">
                  <ListChecks className="w-4 h-4 text-red-500" />
                </div>
                <div className="flex-1 min-w-0">
                  <div className="text-sm font-medium text-slate-900 truncate">{item.title}</div>
                  <div className="text-xs text-slate-500 mt-0.5">
                    {item.boardTitle}
                    {item.deletedAt ? ` · Deleted ${new Date(item.deletedAt).toLocaleDateString()}` : ''} ·{' '}
                    {left} days left
                  </div>
                </div>
                <button
                  onClick={() => handleRestore(item.id)}
                  disabled={restoring === item.id}
                  className="flex items-center gap-1.5 text-sm font-medium text-slate-700 bg-white border border-slate-300 hover:bg-slate-50 px-3 py-1.5 rounded-md shadow-sm transition-colors disabled:opacity-50">
                  {restoring === item.id ? (
                    <Loader2 className="w-4 h-4 animate-spin" />
                  ) : (
                    <RotateCcw className="w-4 h-4" />
                  )}{' '}
                  Restore
                </button>
              </motion.div>
            );
          })}
        </div>
      )}
    </div>
  );
}
