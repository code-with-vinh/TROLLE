"use client";

import React, { useState, useEffect } from 'react';
import { useQueryClient } from '@tanstack/react-query';
import { Link, useParams, useSearchParams } from '@/lib/navigation';
import { Star, Share2, FileText, UserPlus, Copy, Settings } from 'lucide-react';
import { ExportModal } from './ExportModal';
import { InviteMembersModal } from './InviteMembersModal';
import { ShareBoardDialog } from './ShareBoardDialog';
import type { Board, Column, Task } from '@/types/board';
import { setBoardFavorite } from '@/lib/api/boards';
import type { BoardResponse } from '@/lib/api/types';
import { boardKeys } from '@/hooks/useBoardData';
import { useCurrentUser } from '@/hooks/useCurrentUser';


export function BoardHeader({
  board,
  columns = [],
  tasks = []
}: {
  board?: Board | null;
  columns?: Column[];
  tasks?: Task[];
}) {
  const { id } = useParams() as { id?: string };
  const [searchParams] = useSearchParams();
  const activeTab = searchParams.get('tab') || 'board';
  const queryClient = useQueryClient();
  const [isStarred, setIsStarred] = useState(false);
  const [exportOpen, setExportOpen] = useState(false);
  const [inviteOpen, setInviteOpen] = useState(false);
  const [shareOpen, setShareOpen] = useState(false);
  const [copiedCode, setCopiedCode] = useState(false);
  const { user: currentUser } = useCurrentUser();
  const isOwner = !!(board && currentUser && board.ownerId === currentUser.id);


  useEffect(() => {
    if (board) {
      setIsStarred(board.isStarred);
    }
  }, [board]);

  const handleToggleStar = async () => {
    if (!board) return;
    const next = !isStarred;
    // Optimistically patch both the shared board list (sidebar, dashboard) and this
    // board's own detail cache, so the star stays in sync everywhere without a reload.
    const patch = (favorite: boolean) => {
      queryClient.setQueryData<BoardResponse[]>(boardKeys.mine, (prev) =>
        prev?.map((b) => (b.id === board.id ? { ...b, favorite } : b)),
      );
      queryClient.setQueryData<BoardResponse>(boardKeys.detail(board.id), (prev) =>
        prev ? { ...prev, favorite } : prev,
      );
    };
    setIsStarred(next);
    patch(next);
    try {
      await setBoardFavorite(board.id, next);
    } catch {
      setIsStarred(!next);
      patch(!next);
    }
  };

  // Cac tab dung cung mot route /boards/[id], chi doi ?tab= de doi noi dung tai cho
  // (soft navigation, khong reload ca trang). Tab Board khong kem query cho URL gon.
  const tabs = [
    { label: 'Board', tab: 'board', href: `/boards/${id}` },
    { label: 'Calendar', tab: 'calendar', href: `/boards/${id}?tab=calendar` },
    { label: 'Insights', tab: 'insights', href: `/boards/${id}?tab=insights` },
    { label: 'Activity', tab: 'activity', href: `/boards/${id}?tab=activity` },
    { label: 'Automations', tab: 'automations', href: `/boards/${id}?tab=automations` },
    { label: 'Fields', tab: 'custom-fields', href: `/boards/${id}?tab=custom-fields` },
    { label: 'Members', tab: 'members', href: `/boards/${id}?tab=members` },
  ].map((t) => ({ ...t, isActive: activeTab === t.tab }));

  return (
    <div className="bg-white border-b border-slate-200 px-6 py-3 flex items-center justify-between flex-shrink-0">
      <div className="flex items-center gap-4">
        <div className="flex items-center gap-2">
          <h1 className="text-xl font-bold text-slate-900">{board?.title || 'Loading board...'}</h1>
          <button
            onClick={handleToggleStar}
            disabled={!board}
            className="p-1.5 text-slate-400 hover:text-amber-500 transition-colors disabled:opacity-50"
            title={isStarred ? 'Unstar board' : 'Star board'}>

            <Star
              className={`w-5 h-5 ${isStarred ? 'fill-amber-400 text-amber-400' : ''}`} />

          </button>
        </div>

        <nav className="flex items-center gap-1 ml-4">
          {tabs.map((tab) =>
            <Link
              key={tab.tab}
              to={tab.href}
              className={`px-3 py-1.5 text-sm font-medium rounded-md transition-colors ${tab.isActive ? 'bg-slate-100 text-slate-900' : 'text-slate-600 hover:text-slate-900 hover:bg-slate-50'}`}>

              {tab.label}
            </Link>
          )}
        </nav>
      </div>

      <div className="flex items-center gap-3">
        {isOwner && (
          <button
            onClick={() => setInviteOpen(true)}
            disabled={!board}
            className="flex items-center gap-1.5 px-3 py-2 text-sm font-medium bg-red-50 text-red-700 hover:bg-red-100 disabled:opacity-50 rounded-lg transition-colors">
            <UserPlus className="w-4 h-4" />
            Invite
          </button>
        )}


        {isOwner && board?.boardCode && (
          <div

            onClick={async () => {
              try {
                await navigator.clipboard.writeText(board.boardCode!);
                setCopiedCode(true);
                setTimeout(() => setCopiedCode(false), 1200);
              } catch {}
            }}
            title="Copy board code to share"
            className="flex items-center gap-1.5 text-xs font-mono text-slate-600 bg-slate-50 border border-slate-200 hover:bg-slate-100 px-2.5 py-2 rounded-lg cursor-pointer transition-colors group relative"
          >
            <span>{board.boardCode.toUpperCase()}</span>
            <Copy className="w-3.5 h-3.5 opacity-40 group-hover:opacity-100 transition-opacity" />
            {copiedCode && (
              <span className="absolute -top-8 left-1/2 -translate-x-1/2 bg-slate-800 text-white text-[10px] px-2 py-0.5 rounded shadow-md whitespace-nowrap z-10">
                Copied!
              </span>
            )}
          </div>
        )}

        <button
          onClick={() => setExportOpen(true)}
          className="flex items-center gap-2 px-3 py-2 bg-white border border-slate-200 hover:bg-slate-50 text-slate-700 text-sm font-medium rounded-lg transition-colors">
          <FileText className="w-4 h-4" />
          Export
        </button>

        <button
          onClick={() => setShareOpen(true)}
          disabled={!board}
          className="flex items-center gap-2 px-4 py-2 bg-red-600 hover:bg-red-700 text-white text-sm font-medium rounded-lg transition-colors disabled:opacity-50">
          <Share2 className="w-4 h-4" />
          Share
        </button>

        {board && (
          <Link
            to={`/boards/${board.id}/settings`}
            className="text-slate-400 hover:text-slate-600 p-2 rounded-lg hover:bg-slate-100 transition-colors"
            title="Board settings"
          >
            <Settings className="w-4.5 h-4.5" />
          </Link>
        )}
      </div>

      <ExportModal
        open={exportOpen}
        onClose={() => setExportOpen(false)}
        columns={columns}
        tasks={tasks}
        boardTitle={board?.title || 'Board'}
      />
      <InviteMembersModal
        open={inviteOpen}
        boardName={board?.title || 'Board'}
        boardId={board?.id}
        boardCode={board?.boardCode}
        onClose={() => setInviteOpen(false)}
      />
      <ShareBoardDialog open={shareOpen} onClose={() => setShareOpen(false)} boardId={board?.id} />
    </div>
  );
}