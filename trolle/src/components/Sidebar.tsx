import React, { useMemo, useState } from 'react';
import { useQueryClient } from '@tanstack/react-query';
import { NavLink, useParams } from '@/lib/navigation';
import {
  LayoutDashboard,
  ListChecks,
  Bell,
  Settings,
  Plus,
  SquareKanban,
  Archive,
  Trash2,
  Tag,
  Activity,
  ChevronDown,
  ChevronUp,
  Star } from
'lucide-react';
import { TrolleLogo } from './ui/TrolleLogo';
import { CreateBoardModal } from './CreateBoardModal';
import { useMyBoards, boardKeys } from '@/hooks/useBoardData';
import { useUnreadCount } from '@/hooks/useUnreadCount';

const iconColors = ['text-red-500', 'text-emerald-500', 'text-rose-500', 'text-sky-500', 'text-violet-500', 'text-amber-500'];

const navItemClass = (isActive: boolean) =>
`flex items-center gap-3 px-3 py-2 text-sm font-medium rounded-md transition-colors ${isActive ? 'bg-red-50 text-red-700' : 'text-slate-600 hover:bg-slate-100 hover:text-slate-900'}`;
const boardLinkClass = (isActive: boolean) =>
`flex items-center gap-3 px-3 py-2 text-sm font-medium rounded-md transition-colors ${isActive ? 'bg-slate-200/60 text-slate-900' : 'text-slate-600 hover:bg-slate-100 hover:text-slate-900'}`;
const subItemClass = (isActive: boolean) =>
`flex items-center gap-3 px-3 py-1.5 text-xs font-medium rounded-md transition-colors ${isActive ? 'bg-slate-200/60 text-slate-900' : 'text-slate-500 hover:bg-slate-100 hover:text-slate-700'}`;

type SidebarBoard = { id: string; title: string; favorite: boolean };

export function Sidebar() {
  const [createBoardOpen, setCreateBoardOpen] = useState(false);
  const [expandedBoards, setExpandedBoards] = useState(false);
  const { id } = useParams() as { id?: string };
  const queryClient = useQueryClient();

  const currentBoardId = id;
  const unreadCount = useUnreadCount();

  // Shared query: creating or deleting a board anywhere refreshes this list.
  const { data: apiBoards } = useMyBoards();
  const boards: SidebarBoard[] = useMemo(
    () =>
      (apiBoards ?? [])
        .filter((b) => !b.archived)
        .map((b) => ({ id: b.id, title: b.title, favorite: b.favorite ?? false })),
    [apiBoards],
  );
  return (
    <>
      <aside className="w-64 bg-slate-50 border-r border-slate-200 flex flex-col h-full flex-shrink-0">
        {/* Brand */}
        <div className="p-4 border-b border-slate-200">
          <NavLink to="/boards" className="flex items-center gap-2">
            <TrolleLogo className="w-8 h-8" />
            <span className="text-base font-bold text-slate-900 tracking-tight">
              Trolle
            </span>
          </NavLink>
        </div>

        <div className="flex-1 overflow-y-auto py-4">
          {/* Primary Nav */}
          <nav className="px-3 space-y-1 mb-6">
            <NavLink
              to="/boards"
              end
              className={({ isActive }) => navItemClass(isActive)}>
              
              <LayoutDashboard className="w-4 h-4" />
              Boards
            </NavLink>
            <NavLink
              to="/my-tasks"
              className={({ isActive }) => navItemClass(isActive)}>
              
              <ListChecks className="w-4 h-4" />
              My tasks
            </NavLink>
            <NavLink
              to="/notifications"
              className={({ isActive }) => navItemClass(isActive)}>
              
              <Bell className="w-4 h-4" />
              Inbox
              {unreadCount > 0 &&
              <span className="ml-auto rounded-full bg-red-600 px-1.5 py-0.5 text-[10px] font-semibold leading-none text-white">
                {unreadCount > 99 ? '99+' : unreadCount}
              </span>
              }
            </NavLink>
            <NavLink
              to="/activity"
              className={({ isActive }) => navItemClass(isActive)}>
              
              <Activity className="w-4 h-4" />
              Activity
            </NavLink>
          </nav>

          {/* Your Boards */}
          <div className="px-3 mb-6">
            <div className="flex items-center justify-between px-3 mb-2">
              <h3 className="text-xs font-semibold text-slate-500 uppercase tracking-wider">
                Your Boards
              </h3>
              <button
                onClick={() => setCreateBoardOpen(true)}
                title="Create new board"
                className="text-slate-400 hover:text-red-600 hover:bg-slate-200 rounded p-0.5 transition-colors">
                
                <Plus className="w-4 h-4" />
              </button>
            </div>
            <div className="space-y-1">
              {(expandedBoards ? boards : boards.slice(0, 5)).map((board, index) => {
                const isActive = currentBoardId === board.id;
                const iconColor = iconColors[index % iconColors.length];
                return (
                  <React.Fragment key={board.id}>
                    <NavLink
                      to={`/boards/${board.id}`}
                      className={({ isActive }) => boardLinkClass(isActive)}>
                      <SquareKanban className={`w-4 h-4 flex-shrink-0 ${iconColor}`} />
                      <span className="truncate flex-1">{board.title}</span>
                      {board.favorite && (
                        <Star className="w-3.5 h-3.5 flex-shrink-0 fill-amber-400 text-amber-400" />
                      )}
                    </NavLink>
                    {isActive && (
                      <>
                        <NavLink
                          to={`/boards/${board.id}?tab=calendar`}
                          className={({ isActive }) => subItemClass(isActive)}>
                          <span className="w-4" /> Calendar view
                        </NavLink>
                        <NavLink
                          to={`/boards/${board.id}?tab=insights`}
                          className={({ isActive }) => subItemClass(isActive)}>
                          <span className="w-4" /> Insights
                        </NavLink>
                        <NavLink
                          to={`/boards/${board.id}?tab=automations`}
                          className={({ isActive }) => subItemClass(isActive)}>
                          <span className="w-4" /> Automations
                        </NavLink>
                        <NavLink
                          to={`/boards/${board.id}?tab=custom-fields`}
                          className={({ isActive }) => subItemClass(isActive)}>
                          <span className="w-4" /> Custom fields
                        </NavLink>
                      </>
                    )}
                  </React.Fragment>
                );
              })}

              {boards.length > 5 && (
                <button
                  onClick={() => setExpandedBoards(!expandedBoards)}
                  className="flex items-center gap-3 w-full px-3 py-2 text-xs font-semibold text-slate-500 hover:bg-slate-100 hover:text-slate-800 rounded-md transition-colors text-left cursor-pointer"
                >
                  {expandedBoards ? (
                    <>
                      <ChevronUp className="w-3.5 h-3.5" />
                      Show less
                    </>
                  ) : (
                    <>
                      <ChevronDown className="w-3.5 h-3.5" />
                      Show more ({boards.length - 5} more)
                    </>
                  )}
                </button>
              )}
            </div>

          </div>

          {/* Library */}
          <div className="px-3 mb-6">
            <h3 className="text-xs font-semibold text-slate-500 uppercase tracking-wider px-3 mb-2">
              Library
            </h3>
            <div className="space-y-1">
              <NavLink
                to="/boards/archived"
                className={({ isActive }) => navItemClass(isActive)}>
                
                <Archive className="w-4 h-4" />
                Archived
              </NavLink>
              <NavLink
                to="/labels"
                className={({ isActive }) => navItemClass(isActive)}>
                
                <Tag className="w-4 h-4" />
                Labels
              </NavLink>
              <NavLink
                to="/trash"
                className={({ isActive }) => navItemClass(isActive)}>

                <Trash2 className="w-4 h-4" />
                Trash
              </NavLink>
            </div>
          </div>
        </div>

        {/* Footer */}
        <div className="px-3 py-3 border-t border-slate-200 space-y-1">
          <NavLink
            to="/settings"
            className={({ isActive }) => navItemClass(isActive)}>
            
            <Settings className="w-4 h-4" />
            Settings
          </NavLink>
        </div>
      </aside>

      <CreateBoardModal
        open={createBoardOpen}
        onClose={() => setCreateBoardOpen(false)}
        onCreate={() => queryClient.invalidateQueries({ queryKey: boardKeys.mine })} />
      
    </>);

}
