import React, { useMemo, useState } from 'react';
import { useQueryClient } from '@tanstack/react-query';
import { Link, useNavigate } from '@/lib/navigation';
import { Clock, Star, Plus, KeyRound, ChevronLeft, ChevronRight } from 'lucide-react';
import { MemberAvatar } from '../components/ui/MemberAvatar';
import { CreateBoardModal } from '../components/CreateBoardModal';
import { JoinBoardModal } from '../components/JoinBoardModal';
import { motion } from 'framer-motion';
import { setBoardFavorite } from '@/lib/api/boards';
import type { BoardResponse } from '@/lib/api/types';
import { boardFromApi } from '@/lib/board-mappers';
import { useCurrentUser } from '@/hooks/useCurrentUser';
import { useMyBoards, boardKeys } from '@/hooks/useBoardData';

const ALL_BOARDS_PAGE_SIZE = 8;

export function BoardsDashboard() {
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const [createOpen, setCreateOpen] = useState(false);
  const [joinOpen, setJoinOpen] = useState(false);
  const [allBoardsPage, setAllBoardsPage] = useState(0);
  const { user } = useCurrentUser();

  const { data: apiBoards, isLoading: loading } = useMyBoards();
  const boards = useMemo(() => (apiBoards ?? []).map(boardFromApi), [apiBoards]);

  const toggleStar = async (id: string) => {
    const target = boards.find((b) => b.id === id);
    if (!target) return;
    const next = !target.isStarred;
    // Optimistically patch the shared cache so the sidebar agrees immediately.
    const patch = (favorite: boolean) =>
      queryClient.setQueryData<BoardResponse[]>(boardKeys.mine, (prev) =>
        prev?.map((b) => (b.id === id ? { ...b, favorite } : b)),
      );
    patch(next);
    try {
      await setBoardFavorite(id, next);
    } catch {
      patch(!next);
    }
  };

  const greetingName = (user?.profile?.displayName || user?.email?.split('@')[0] || 'User').split(' ')[0];
  const activeBoards = useMemo(() => boards.filter((b) => !b.isArchived), [boards]);
  const starredBoards = useMemo(() => activeBoards.filter((b) => b.isStarred), [activeBoards]);
  const recentBoards = useMemo(
    () =>
      activeBoards
        .filter((b) => b.lastActive !== undefined)
        .sort((a, b) => new Date(b.lastActive!).getTime() - new Date(a.lastActive!).getTime())
        .slice(0, 4),
    [activeBoards],
  );

  const allBoardsPageCount = Math.max(1, Math.ceil(activeBoards.length / ALL_BOARDS_PAGE_SIZE));
  const currentAllBoardsPage = Math.min(allBoardsPage, allBoardsPageCount - 1);
  const pagedActiveBoards = activeBoards.slice(
    currentAllBoardsPage * ALL_BOARDS_PAGE_SIZE,
    currentAllBoardsPage * ALL_BOARDS_PAGE_SIZE + ALL_BOARDS_PAGE_SIZE,
  );
  const isLastAllBoardsPage = currentAllBoardsPage === allBoardsPageCount - 1;

  return (
    <div className="p-8 max-w-6xl mx-auto">
      <div className="flex items-center justify-between mb-8">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">
            Good morning, {greetingName}
          </h1>
          <p className="text-slate-500 mt-1">
            {loading ? 'Loading your boards…' : "Here's what's happening across your boards."}
          </p>
        </div>
        <div className="flex items-center gap-3">
          <button
            onClick={() => setJoinOpen(true)}
            className="flex items-center gap-2 bg-white border border-slate-200 hover:bg-slate-50 text-slate-700 px-4 py-2 rounded-lg font-medium transition-colors shadow-sm">
            <KeyRound className="w-4 h-4 text-slate-500" />
            Join Board
          </button>
          <button
            onClick={() => setCreateOpen(true)}
            className="flex items-center gap-2 bg-red-600 hover:bg-red-700 text-white px-4 py-2 rounded-lg font-medium transition-colors shadow-sm">
            <Plus className="w-5 h-5" />
            Create Board
          </button>
        </div>
      </div>

      {/* Starred Boards — hidden entirely once nothing is starred. */}
      {starredBoards.length > 0 && (
        <section className="mb-10">
          <div className="flex items-center gap-2 mb-4">
            <Star className="w-5 h-5 text-amber-400 fill-amber-400" />
            <h2 className="text-lg font-semibold text-slate-900">Starred boards</h2>
            <span className="text-xs font-semibold text-amber-700 bg-amber-50 border border-amber-200 px-1.5 py-0.5 rounded-full tabular-nums">
              {starredBoards.length}
            </span>
          </div>
          <BoardGrid>
            {starredBoards.map((board) => (
              <BoardCard key={board.id} board={board} onToggleStar={toggleStar} />
            ))}
          </BoardGrid>
        </section>
      )}

      {/* Recently Viewed — skipped entirely when there is nothing to show. */}
      {(loading || recentBoards.length > 0) && (
        <section className="mb-10">
          <div className="flex items-center gap-2 mb-4 text-slate-700">
            <Clock className="w-5 h-5" />
            <h2 className="text-lg font-semibold">Recently viewed</h2>
          </div>
          <BoardGrid>
            {loading ? (
              <BoardCardSkeleton count={4} />
            ) : (
              recentBoards.map((board) => <BoardCard key={`recent-${board.id}`} board={board} onToggleStar={toggleStar} />)
            )}
          </BoardGrid>
        </section>
      )}

      {/* All Boards */}
      <section>
        <div className="flex items-center justify-between mb-4">
          <div className="flex items-center gap-2">
            <h2 className="text-lg font-semibold text-slate-900">All boards</h2>
            {activeBoards.length > 0 && (
              <span className="text-xs font-semibold text-slate-500 bg-slate-100 px-1.5 py-0.5 rounded-full tabular-nums">
                {activeBoards.length}
              </span>
            )}
          </div>
          <Link to="/boards/archived" className="text-sm font-medium text-red-600 hover:text-red-700">
            View archived
          </Link>
        </div>
        <BoardGrid>
          {loading ? (
            <BoardCardSkeleton count={4} />
          ) : (
            <>
              {pagedActiveBoards.map((board) => (
                <BoardCard key={`ws-${board.id}`} board={board} onToggleStar={toggleStar} />
              ))}
              {isLastAllBoardsPage && (
                <button
                  onClick={() => setCreateOpen(true)}
                  className="h-28 rounded-xl border-2 border-dashed border-slate-300 hover:border-red-400 hover:bg-red-50 flex flex-col items-center justify-center gap-2 text-slate-500 hover:text-red-600 transition-colors">
                  <Plus className="w-6 h-6" />
                  <span className="font-medium">Create new board</span>
                </button>
              )}
            </>
          )}
        </BoardGrid>

        {!loading && allBoardsPageCount > 1 && (
          <BoardsPagination
            page={currentAllBoardsPage}
            pageCount={allBoardsPageCount}
            onChange={setAllBoardsPage}
          />
        )}
      </section>

      <CreateBoardModal
        open={createOpen}
        onClose={() => setCreateOpen(false)}
        onCreate={() => queryClient.invalidateQueries({ queryKey: boardKeys.mine })} />

      <JoinBoardModal
        open={joinOpen}
        onClose={() => setJoinOpen(false)}
        onJoined={(board) => navigate(`/boards/${board.id}`)} />
      
    </div>);

}
function BoardCard({ board, onToggleStar }: {board: any; onToggleStar?: (id: string) => void;}) {
  return (
    <Link to={`/boards/${board.id}`}>
      <motion.div
        whileHover={{
          y: -4,
          boxShadow:
          '0 10px 15px -3px rgb(0 0 0 / 0.1), 0 4px 6px -4px rgb(0 0 0 / 0.1)'
        }}
        className="bg-white rounded-xl border border-slate-200 overflow-hidden shadow-sm transition-shadow h-28 flex flex-col relative group">
        
        <div className={`h-8 w-full ${board.coverColor}`} />
        <div className="p-3 flex-1 flex flex-col justify-between">
          <h3 className="font-semibold text-slate-900 truncate pr-6">
            {board.title}
          </h3>
          <div className="flex items-center justify-between mt-2">
            <div className="flex -space-x-1.5">
              {board.members.slice(0, 3).map((m: any) =>
              <MemberAvatar
                key={m.id}
                user={m}
                size="sm"
                className="ring-2 ring-white"
                showTooltip={false} />

              )}
              {board.members.length > 3 &&
              <div className="w-6 h-6 rounded-full bg-slate-100 border-2 border-white flex items-center justify-center text-[10px] font-medium text-slate-600 z-10">
                  +{board.members.length - 3}
                </div>
              }
            </div>
            <span className="text-xs text-slate-400">{board.lastActive}</span>
          </div>
        </div>

        <button
          onClick={(e) => {
            e.preventDefault();
            e.stopPropagation();
            onToggleStar?.(board.id);
          }}
          title={board.isStarred ? 'Unstar board' : 'Star board'}
          className={`absolute top-10 right-2 p-1 rounded hover:bg-slate-100 transition-colors ${board.isStarred ? 'opacity-100' : 'opacity-0 group-hover:opacity-100'}`}>
          <Star
            className={`w-4 h-4 ${board.isStarred ? 'text-amber-400 fill-amber-400' : 'text-slate-400'}`} />
        </button>
      </motion.div>
    </Link>);

}
/** Shared responsive grid so every dashboard section lines up. */
function BoardGrid({ children }: { children: React.ReactNode }) {
  return <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">{children}</div>;
}

/** Which page buttons to show: every page when there are few, otherwise a window around the current one. */
function pageWindow(current: number, total: number): (number | 'ellipsis')[] {
  if (total <= 7) return Array.from({ length: total }, (_, i) => i);
  const keep = new Set<number>([0, total - 1, current]);
  if (current > 0) keep.add(current - 1);
  if (current < total - 1) keep.add(current + 1);
  const sorted = Array.from(keep).sort((a, b) => a - b);
  const result: (number | 'ellipsis')[] = [];
  sorted.forEach((p, i) => {
    if (i > 0 && p - sorted[i - 1] > 1) result.push('ellipsis');
    result.push(p);
  });
  return result;
}

function BoardsPagination({
  page,
  pageCount,
  onChange,
}: {
  page: number;
  pageCount: number;
  onChange: (page: number) => void;
}) {
  return (
    <div className="flex items-center justify-center gap-1.5 mt-5">
      <button
        onClick={() => onChange(Math.max(0, page - 1))}
        disabled={page === 0}
        aria-label="Previous page"
        className="p-1.5 rounded-lg text-slate-500 hover:bg-slate-100 hover:text-slate-900 disabled:opacity-30 disabled:hover:bg-transparent transition-colors">
        <ChevronLeft className="w-4 h-4" />
      </button>
      {pageWindow(page, pageCount).map((p, i) =>
        p === 'ellipsis' ? (
          <span key={`ellipsis-${i}`} className="px-1 text-sm text-slate-400 select-none">
            …
          </span>
        ) : (
          <button
            key={p}
            onClick={() => onChange(p)}
            aria-current={p === page ? 'page' : undefined}
            className={`min-w-[2rem] h-8 px-2 rounded-lg text-sm font-medium tabular-nums transition-colors ${
              p === page
                ? 'bg-red-600 text-white'
                : 'text-slate-600 hover:bg-slate-100 hover:text-slate-900'
            }`}>
            {p + 1}
          </button>
        ),
      )}
      <button
        onClick={() => onChange(Math.min(pageCount - 1, page + 1))}
        disabled={page === pageCount - 1}
        aria-label="Next page"
        className="p-1.5 rounded-lg text-slate-500 hover:bg-slate-100 hover:text-slate-900 disabled:opacity-30 disabled:hover:bg-transparent transition-colors">
        <ChevronRight className="w-4 h-4" />
      </button>
    </div>
  );
}

/** Placeholder cards that keep the layout stable while boards load. */
function BoardCardSkeleton({ count }: { count: number }) {
  return (
    <>
      {Array.from({ length: count }, (_, i) => (
        <div key={i} className="h-28 rounded-xl border border-slate-200 bg-white overflow-hidden animate-pulse">
          <div className="h-8 w-full bg-slate-200" />
          <div className="p-3 space-y-2">
            <div className="h-3 w-2/3 rounded bg-slate-200" />
            <div className="h-3 w-1/3 rounded bg-slate-100" />
          </div>
        </div>
      ))}
    </>
  );
}
