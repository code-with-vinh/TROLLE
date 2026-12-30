import React, { useEffect, useState } from 'react';
import { useQueryClient } from '@tanstack/react-query';
import { boardKeys } from '@/hooks/useBoardData';
import { ArchiveRestore, Trash2, Archive, Loader2 } from 'lucide-react';
import {
  deleteBoard,
  getMyBoards,
  unarchiveBoard,
} from '@/lib/api/boards';
import type { BoardResponse } from '@/lib/api/types';

const coverPalette = ['bg-red-500', 'bg-emerald-500', 'bg-sky-500', 'bg-amber-500', 'bg-violet-500', 'bg-rose-500'];
function coverFor(id: string) {
  const hash = [...id].reduce((s, c) => s + c.charCodeAt(0), 0);
  return coverPalette[hash % coverPalette.length];
}

export function ArchivedBoards() {
  const queryClient = useQueryClient();
  const [boards, setBoards] = useState<BoardResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    setLoading(true);
    getMyBoards()
      .then((all) => {
        setBoards(all.filter((b) => b.archived));
        setError(null);
      })
      .catch((err: Error) => setError(err.message))
      .finally(() => setLoading(false));
  }, []);

  const handleRestore = async (board: BoardResponse) => {
    const snapshot = boards;
    setBoards((prev) => prev.filter((b) => b.id !== board.id));
    try {
      await unarchiveBoard(board.id);
      queryClient.invalidateQueries({ queryKey: boardKeys.mine });
    } catch (err) {
      setBoards(snapshot);
      setError(err instanceof Error ? err.message : 'Failed to restore board.');
    }
  };

  const handleDelete = async (board: BoardResponse) => {
    const snapshot = boards;
    setBoards((prev) => prev.filter((b) => b.id !== board.id));
    try {
      await deleteBoard(board.id);
      queryClient.invalidateQueries({ queryKey: boardKeys.mine });
    } catch (err) {
      setBoards(snapshot);
      setError(err instanceof Error ? err.message : 'Failed to delete board.');
    }
  };

  return (
    <div className="max-w-4xl mx-auto p-8">
      <div className="flex items-center gap-3 mb-2">
        <Archive className="w-7 h-7 text-slate-400" />
        <div>
          <h1 className="text-2xl font-bold text-slate-900">Archived boards</h1>
          <p className="text-sm text-slate-500">
            Restore or permanently delete boards you&apos;ve archived.
          </p>
        </div>
      </div>

      {error &&
      <div className="mt-4 rounded-lg border border-rose-200 bg-rose-50 px-4 py-2 text-sm font-medium text-rose-700">
        {error}
      </div>
      }

      {loading ?
      <div className="flex items-center justify-center gap-2 p-12 text-slate-500">
        <Loader2 className="w-5 h-5 animate-spin" /> Loading…
      </div> :
      boards.length === 0 ?
      <div className="bg-white border border-slate-200 rounded-xl p-12 text-center mt-6">
          <Archive className="w-12 h-12 text-slate-300 mx-auto mb-3" />
          <h3 className="font-semibold text-slate-900">No archived boards</h3>
          <p className="text-sm text-slate-500 mt-1">Archived boards will appear here.</p>
        </div> :
      <div className="bg-white border border-slate-200 rounded-xl shadow-sm overflow-hidden mt-6 divide-y divide-slate-100">
          {boards.map((board) =>
        <div
          key={board.id}
          className="flex items-center gap-4 p-4 hover:bg-slate-50 transition-colors">
              <div className={`w-12 h-12 ${coverFor(board.id)} opacity-60 rounded-lg shadow-sm`} />
              <div className="flex-1 min-w-0">
                <h3 className="font-semibold text-slate-900">{board.title}</h3>
                <p className="text-xs text-slate-500 mt-0.5">
                  {board.archivedAt ?
                  `Archived on ${new Date(board.archivedAt).toLocaleDateString()}` :
                  'Archived'}
                </p>
              </div>
              <div className="flex items-center gap-1">
                <button
              onClick={() => handleRestore(board)}
              className="flex items-center gap-1.5 text-sm font-medium text-slate-700 bg-white border border-slate-300 hover:bg-slate-50 px-3 py-1.5 rounded-md shadow-sm transition-colors"
              title="Restore">
                  <ArchiveRestore className="w-4 h-4" />
                  Restore
                </button>
                <button
              onClick={() => handleDelete(board)}
              className="flex items-center gap-1.5 text-sm font-medium text-rose-600 hover:bg-rose-50 px-2 py-1.5 rounded-md transition-colors"
              title="Delete permanently">
                  <Trash2 className="w-4 h-4" />
                </button>
              </div>
            </div>
        )}
        </div>
      }
    </div>);

}
