import type { Board } from '@/types/board';
import type { BoardResponse } from '@/lib/api/types';

const coverPalette = [
  'bg-red-500',
  'bg-emerald-500',
  'bg-sky-500',
  'bg-amber-500',
  'bg-violet-500',
  'bg-rose-500',
];

function coverColorFor(board: BoardResponse): string {
  if (board.backgroundType === 'COLOR' && board.backgroundValue) {
    // Allow Tailwind class values stored directly (e.g. "bg-red-500").
    if (board.backgroundValue.startsWith('bg-')) {
      return board.backgroundValue;
    }
  }
  const hash = [...board.id].reduce((sum, char) => sum + char.charCodeAt(0), 0);
  return coverPalette[hash % coverPalette.length];
}

function relativeTime(iso?: string | null): string {
  if (!iso) return '';
  const then = new Date(iso).getTime();
  if (Number.isNaN(then)) return '';
  const diffMs = Date.now() - then;
  const minutes = Math.floor(diffMs / 60000);
  if (minutes < 1) return 'just now';
  if (minutes < 60) return `${minutes} min${minutes === 1 ? '' : 's'} ago`;
  const hours = Math.floor(minutes / 60);
  if (hours < 24) return `${hours} hour${hours === 1 ? '' : 's'} ago`;
  const days = Math.floor(hours / 24);
  if (days < 7) return `${days} day${days === 1 ? '' : 's'} ago`;
  const weeks = Math.floor(days / 7);
  return `${weeks} week${weeks === 1 ? '' : 's'} ago`;
}

/**
 * Maps a backend {@link BoardResponse} into the UI {@link Board} shape used by the
 * dashboard/board cards. Members are populated separately when needed.
 */
export function boardFromApi(board: BoardResponse): Board {
  return {
    id: board.id,
    title: board.title,
    coverColor: coverColorFor(board),
    isStarred: board.favorite ?? false,
    lastActive: relativeTime(board.updatedAt ?? board.createdAt),
    members: [],
    isArchived: board.archived,
  };
}
