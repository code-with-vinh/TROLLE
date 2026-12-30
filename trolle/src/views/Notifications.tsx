import React, { useCallback, useEffect, useState } from 'react';
import {
  Check,
  Trash2,
  UserPlus,
  MessageSquare,
  ArrowRight,
  PlusCircle,
  AtSign,
  X,
  Loader2 } from
'lucide-react';
import { motion } from 'framer-motion';
import {
  deleteNotification,
  getNotifications,
  markAllNotificationsRead,
  markNotificationRead,
  markNotificationUnread,
} from '@/lib/api/notifications';
import { getMyBoards, declineInvitation, acceptInvitation, getInvitationStatus } from '@/lib/api/boards';
import { getPublicUser } from '@/lib/api/users';
import { encodeToken } from '@/lib/utils/crypto';

import type { BoardResponse, NotificationResponse } from '@/lib/api/types';


const tabs = ['All', 'Unread', 'Mentions', 'Assigned'] as const;
type Tab = (typeof tabs)[number];

const typeFilters: { value: string; label: string }[] = [
  { value: 'TASK_ASSIGNED', label: 'Assigned' },
  { value: 'USER_MENTIONED', label: 'Mentions' },
  { value: 'TASK_MOVED', label: 'Moved' },
  { value: 'TASK_CREATED', label: 'Created' },
];

function getIconForType(type: string) {
  switch (type) {
    case 'TASK_ASSIGNED':
      return <UserPlus className="w-4 h-4 text-red-500" />;
    case 'USER_MENTIONED':
      return <AtSign className="w-4 h-4 text-amber-500" />;
    case 'TASK_MOVED':
      return <ArrowRight className="w-4 h-4 text-slate-500" />;
    case 'TASK_CREATED':
      return <PlusCircle className="w-4 h-4 text-emerald-500" />;
    default:
      return <MessageSquare className="w-4 h-4 text-slate-500" />;
  }
}

function avatarUrl(name?: string | null) {
  const label = name || 'User';
  return `https://ui-avatars.com/api/?name=${encodeURIComponent(label)}&background=fee2e2&color=b91c1c`;
}

function NotificationItem({ notif, boards, processedInvites, dbInvitationStatuses, handleToggleRead, handleDelete, setProcessedInvites }: any) {
  const [avatar, setAvatar] = useState<string | null>(null);
  const [userName, setUserName] = useState<string | null>(notif.actor?.name || null);

  useEffect(() => {
    if (notif.actor?.id) {
      getPublicUser(notif.actor.id)
        .then((res) => {
          if (res.avatarUrl) setAvatar(res.avatarUrl);
          if (res.displayName) setUserName(res.displayName);
        })
        .catch(() => {});
    }
  }, [notif.actor?.id]);

  let displayTitle = notif.title;
  if (notif.actor?.id && displayTitle.includes(notif.actor.id) && userName) {
    displayTitle = displayTitle.replace(notif.actor.id, userName);
  } else if (notif.actor?.name && displayTitle.includes(notif.actor.name) && userName && notif.actor.name !== userName) {
    displayTitle = displayTitle.replace(notif.actor.name, userName);
  }

  return (
    <div className={`p-4 border-b border-slate-100 hover:bg-slate-50 transition-colors flex gap-4 group cursor-pointer ${notif.isRead ? 'opacity-70' : 'bg-red-50/30'}`}>
      <div className="relative">
        <img src={avatar || avatarUrl(userName)} alt={userName || 'User'} className="h-10 w-10 rounded-full object-cover bg-slate-100" />
        <div className="absolute -bottom-1 -right-1 bg-white rounded-full p-0.5 shadow-sm border border-slate-100">
          {getIconForType(notif.type)}
        </div>
      </div>
      <div className="flex-1 min-w-0">
        <div className="flex items-start justify-between gap-4">
          <p className="text-sm text-slate-800 leading-snug">
            {displayTitle}
          </p>
          <span className="text-xs text-slate-400 whitespace-nowrap">
            {notif.createdAt ? new Date(notif.createdAt).toLocaleDateString() : ''}
          </span>
        </div>
        {notif.message && <div className="mt-1 text-xs text-slate-500 truncate">{notif.message}</div>}
        {notif.type === 'BOARD_INVITATION' && Boolean(notif.metadata?.inviteToken) && (
          <div className="mt-3">
            {processedInvites[notif.id] === 'accepting' && (
              <span className="inline-flex items-center gap-1.5 px-2.5 py-1 bg-red-50 text-red-700 border border-red-200 rounded-md text-xs font-semibold">
                <Loader2 className="w-3.5 h-3.5 animate-spin" /> Accepting…
              </span>
            )}
            {processedInvites[notif.id] === 'declining' && (
              <span className="inline-flex items-center gap-1.5 px-2.5 py-1 bg-slate-50 text-slate-500 border border-slate-200 rounded-md text-xs font-semibold">
                <Loader2 className="w-3.5 h-3.5 animate-spin" /> Declining…
              </span>
            )}
            {(processedInvites[notif.id] === 'accepted' || dbInvitationStatuses[notif.id] === 'ACCEPTED' || (notif.reference?.boardId && boards.some((b: any) => b.id === notif.reference?.boardId))) && (
              <span className="inline-flex items-center gap-1.5 px-2.5 py-1 bg-green-50 text-green-700 border border-green-200 rounded-md text-xs font-semibold">
                <Check className="w-3.5 h-3.5" /> Accepted
              </span>
            )}
            {(processedInvites[notif.id] === 'declined' || dbInvitationStatuses[notif.id] === 'DECLINED') && (
              <span className="inline-flex items-center gap-1.5 px-2.5 py-1 bg-slate-50 text-slate-500 border border-slate-200 rounded-md text-xs font-semibold">
                <X className="w-3.5 h-3.5" /> Declined
              </span>
            )}
            {!processedInvites[notif.id] && dbInvitationStatuses[notif.id] !== 'ACCEPTED' && dbInvitationStatuses[notif.id] !== 'DECLINED' && !(notif.reference?.boardId && boards.some((b: any) => b.id === notif.reference?.boardId)) && (
              <div className="flex gap-2">
                <button
                  onClick={async (e) => {
                    e.stopPropagation();
                    setProcessedInvites((prev: any) => ({ ...prev, [notif.id]: 'accepting' }));
                    try {
                      const res = await acceptInvitation(notif.metadata?.inviteToken as string);
                      setProcessedInvites((prev: any) => ({ ...prev, [notif.id]: 'accepted' }));
                      if (res && res.boardId) window.location.href = `/boards/${res.boardId}`;
                    } catch {
                      setProcessedInvites((prev: any) => { const copy = { ...prev }; delete copy[notif.id]; return copy; });
                    }
                  }}
                  className="inline-flex items-center gap-1.5 px-3 py-1.5 bg-red-600 hover:bg-red-700 text-white rounded-md text-xs font-semibold shadow-sm transition-colors cursor-pointer"
                >
                  <Check className="w-3.5 h-3.5" /> Accept
                </button>
                <button
                  onClick={async (e) => {
                    e.stopPropagation();
                    setProcessedInvites((prev: any) => ({ ...prev, [notif.id]: 'declining' }));
                    try {
                      await declineInvitation(notif.metadata?.inviteToken as string);
                      setProcessedInvites((prev: any) => ({ ...prev, [notif.id]: 'declined' }));
                    } catch {
                      setProcessedInvites((prev: any) => { const copy = { ...prev }; delete copy[notif.id]; return copy; });
                    }
                  }}
                  className="inline-flex items-center gap-1.5 px-3 py-1.5 bg-white hover:bg-slate-50 border border-slate-200 text-slate-700 rounded-md text-xs font-semibold transition-colors cursor-pointer"
                >
                  <X className="w-3.5 h-3.5" /> Decline
                </button>
              </div>
            )}
          </div>
        )}
      </div>
      <div className="flex items-center gap-2 opacity-0 group-hover:opacity-100 transition-opacity">
        {!notif.isRead && <div className="w-2 h-2 bg-red-600 rounded-full mr-2"></div>}
        <button onClick={(e) => { e.stopPropagation(); handleToggleRead(notif); }} className="p-1.5 text-slate-400 hover:text-red-600 hover:bg-red-50 rounded transition-colors" title={notif.isRead ? 'Mark as unread' : 'Mark as read'}>
          <Check className="w-4 h-4" />
        </button>
        <button onClick={(e) => { e.stopPropagation(); handleDelete(notif.id); }} className="p-1.5 text-slate-400 hover:text-rose-600 hover:bg-rose-50 rounded transition-colors" title="Delete">
          <Trash2 className="w-4 h-4" />
        </button>
      </div>
    </div>
  );
}

export function Notifications() {
  const [activeTab, setActiveTab] = useState<Tab>('All');
  const [items, setItems] = useState<NotificationResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [boards, setBoards] = useState<BoardResponse[]>([]);
  const [boardFilter, setBoardFilter] = useState<string>('');
  const [typeFilter, setTypeFilter] = useState<string>('');
  const [processedInvites, setProcessedInvites] = useState<Record<string, 'accepting' | 'accepted' | 'declining' | 'declined'>>({});
  const [dbInvitationStatuses, setDbInvitationStatuses] = useState<Record<string, string>>({});



  const load = useCallback(() => {
    setLoading(true);
    const isRead = activeTab === 'Unread' ? false : undefined;
    getNotifications({
      isRead,
      boardId: boardFilter || undefined,
      type: typeFilter || undefined,
      page: 0,
      size: 50,
    })
      .then(async (page) => {
        setItems(page.content);
        setError(null);
        const inviteNotifs = page.content.filter(
          (n) => n.type === 'BOARD_INVITATION' && n.metadata?.inviteToken
        );
        if (inviteNotifs.length > 0) {
          const statusMap: Record<string, string> = {};
          await Promise.all(
            inviteNotifs.map(async (n) => {
              try {
                const statusRes = await getInvitationStatus(n.metadata?.inviteToken as string);
                statusMap[n.id] = statusRes.status;
              } catch {}
            })
          );
          setDbInvitationStatuses((prev) => ({ ...prev, ...statusMap }));
        }
      })

      .catch((err: Error) => setError(err.message))
      .finally(() => setLoading(false));
  }, [activeTab, boardFilter, typeFilter]);

  useEffect(() => {
    load();
  }, [load]);

  useEffect(() => {
    getMyBoards()
      .then((data) => setBoards(data.filter((b) => !b.archived)))
      .catch(() => setBoards([]));
  }, []);

  const visibleItems = items.filter((n) => {
    if (activeTab === 'Unread') return !n.isRead;
    if (activeTab === 'Mentions') return n.type === 'USER_MENTIONED';
    if (activeTab === 'Assigned') return n.type === 'TASK_ASSIGNED';
    return true;
  });

  const handleToggleRead = async (notif: NotificationResponse) => {
    const next = !notif.isRead;
    setItems((prev) => prev.map((n) => (n.id === notif.id ? { ...n, isRead: next } : n)));
    try {
      if (next) await markNotificationRead(notif.id);
      else await markNotificationUnread(notif.id);
      window.dispatchEvent(new Event('unreadCountChanged'));
    } catch {
      setItems((prev) => prev.map((n) => (n.id === notif.id ? { ...n, isRead: !next } : n)));
    }
  };

  const handleDelete = async (id: string) => {
    const snapshot = items;
    setItems((prev) => prev.filter((n) => n.id !== id));
    try {
      await deleteNotification(id);
      window.dispatchEvent(new Event('unreadCountChanged'));
    } catch {
      setItems(snapshot);
    }
  };

  const handleMarkAllRead = async () => {
    const snapshot = items;
    setItems((prev) => prev.map((n) => ({ ...n, isRead: true })));
    try {
      await markAllNotificationsRead();
      window.dispatchEvent(new Event('unreadCountChanged'));
    } catch {
      setItems(snapshot);
    }
  };

  const hasActiveFilter = boardFilter !== '' || typeFilter !== '';

  return (
    <div className="max-w-6xl mx-auto p-8">
      <div className="flex items-center justify-between mb-8">
        <h1 className="text-2xl font-bold text-slate-900">Inbox</h1>
        <div className="flex gap-2">
          <button
            onClick={handleMarkAllRead}
            className="text-sm font-medium text-slate-600 hover:text-slate-900 bg-white border border-slate-200 hover:bg-slate-50 px-3 py-1.5 rounded-md transition-colors shadow-sm flex items-center gap-2">
            <Check className="w-4 h-4" />
            Mark all as read
          </button>
        </div>
      </div>

      <div className="flex gap-6 items-start">
      <div className="flex-1 min-w-0 bg-white border border-slate-200 rounded-xl shadow-sm overflow-hidden flex flex-col h-[calc(100vh-12rem)]">
        {/* Tabs */}
        <div className="flex border-b border-slate-200 px-4">
          {tabs.map((tab) =>
          <button
            key={tab}
            onClick={() => setActiveTab(tab)}
            className={`px-4 py-3 text-sm font-medium border-b-2 transition-colors ${activeTab === tab ? 'border-red-600 text-red-600' : 'border-transparent text-slate-500 hover:text-slate-700 hover:border-slate-300'}`}>
            {tab}
          </button>
          )}
        </div>

        {/* Notification List */}
        <div className="flex-1 overflow-y-auto">
          {loading ?
          <div className="flex items-center justify-center gap-2 p-10 text-slate-500">
            <Loader2 className="w-5 h-5 animate-spin" /> Loading notifications…
          </div> :
          error ?
          <div className="p-10 text-center text-sm text-rose-600">{error}</div> :
          visibleItems.length === 0 ?
          <div className="p-10 text-center text-sm text-slate-400">You&apos;re all caught up.</div> :
          visibleItems.map((notif, i) =>
          <motion.div initial={{ opacity: 0, y: 10 }} animate={{ opacity: 1, y: 0 }} transition={{ delay: Math.min(i * 0.04, 0.3) }} key={notif.id}><NotificationItem notif={notif} boards={boards} processedInvites={processedInvites} dbInvitationStatuses={dbInvitationStatuses} handleToggleRead={handleToggleRead} handleDelete={handleDelete} setProcessedInvites={setProcessedInvites} /></motion.div>
          )}
        </div>
      </div>

      {/* Right filter panel — board & type (server-side via getNotifications) */}
      <aside className="w-64 shrink-0 bg-white border border-slate-200 rounded-xl shadow-sm p-4 space-y-5">
        <div className="flex items-center justify-between">
          <h2 className="text-sm font-semibold text-slate-900">Filters</h2>
          {hasActiveFilter &&
          <button
            onClick={() => {
              setBoardFilter('');
              setTypeFilter('');
            }}
            className="text-xs font-medium text-slate-500 hover:text-red-600 flex items-center gap-1">
            <X className="w-3 h-3" /> Clear
          </button>
          }
        </div>

        <div>
          <label className="block text-xs font-medium text-slate-500 mb-1.5">Board</label>
          <select
            value={boardFilter}
            onChange={(e) => setBoardFilter(e.target.value)}
            className="w-full text-sm border border-slate-200 rounded-md px-2.5 py-2 bg-white text-slate-700 focus:outline-none focus:ring-2 focus:ring-red-500/30 focus:border-red-400">
            <option value="">All boards</option>
            {boards.map((b) =>
            <option key={b.id} value={b.id}>{b.title}</option>
            )}
          </select>
        </div>

        <div>
          <span className="block text-xs font-medium text-slate-500 mb-1.5">Type</span>
          <div className="space-y-1">
            <button
              onClick={() => setTypeFilter('')}
              className={`w-full text-left text-sm px-2.5 py-1.5 rounded-md transition-colors ${typeFilter === '' ? 'bg-red-50 text-red-600 font-medium' : 'text-slate-600 hover:bg-slate-50'}`}>
              All types
            </button>
            {typeFilters.map((t) =>
            <button
              key={t.value}
              onClick={() => setTypeFilter(t.value)}
              className={`w-full text-left text-sm px-2.5 py-1.5 rounded-md transition-colors flex items-center gap-2 ${typeFilter === t.value ? 'bg-red-50 text-red-600 font-medium' : 'text-slate-600 hover:bg-slate-50'}`}>
              {getIconForType(t.value)}
              {t.label}
            </button>
            )}
          </div>
        </div>
      </aside>
      </div>
    </div>);

}


