import React, { ComponentType, useCallback, useEffect, useState } from 'react';
import { motion } from 'framer-motion';
import {
  ArrowRight,
  UserPlus,
  PlusCircle,
  Edit3,
  Trash2,
  RotateCcw,
  Move,
  Activity as ActivityIcon,
  Loader2 } from
'lucide-react';
import { getMyBoards } from '@/lib/api/boards';
import { getBoardActivities } from '@/lib/api/tasks';
import { getCurrentUser, getPublicUser } from '@/lib/api/users';
import type { TaskActivityResponse } from '@/lib/api/types';

type ActivityHit = TaskActivityResponse & { boardTitle: string };

const actionConfig: Record<string, { verb: string; icon: ComponentType<any>; color: string; bg: string }> = {
  TASK_CREATED: { verb: 'created a task', icon: PlusCircle, color: 'text-emerald-600', bg: 'bg-emerald-50' },
  TASK_UPDATED: { verb: 'updated a task', icon: Edit3, color: 'text-slate-600', bg: 'bg-slate-100' },
  TASK_DELETED: { verb: 'deleted a task', icon: Trash2, color: 'text-rose-600', bg: 'bg-rose-50' },
  TASK_RESTORED: { verb: 'restored a task', icon: RotateCcw, color: 'text-emerald-600', bg: 'bg-emerald-50' },
  TASK_MOVED: { verb: 'moved a task', icon: ArrowRight, color: 'text-red-600', bg: 'bg-red-50' },
  TASK_REORDERED: { verb: 'reordered a task', icon: Move, color: 'text-slate-600', bg: 'bg-slate-100' },
  TASK_ASSIGNED: { verb: 'assigned a task', icon: UserPlus, color: 'text-violet-600', bg: 'bg-violet-50' },
  TASK_UNASSIGNED: { verb: 'unassigned a task', icon: UserPlus, color: 'text-slate-600', bg: 'bg-slate-100' },
};

function configFor(action: string) {
  return (
    actionConfig[action] || {
      verb: action.toLowerCase().replace(/_/g, ' '),
      icon: ActivityIcon,
      color: 'text-slate-600',
      bg: 'bg-slate-100',
    }
  );
}


function avatarUrl(name: string) {
  return `https://ui-avatars.com/api/?name=${encodeURIComponent(name)}&background=fee2e2&color=b91c1c`;
}

function formatDay(date?: string | null) {
  if (!date) return 'Earlier';
  const d = new Date(date);
  const now = new Date();
  const yesterday = new Date(now.getTime() - 24 * 60 * 60 * 1000);
  if (d.toDateString() === now.toDateString()) return 'Today';
  if (d.toDateString() === yesterday.toDateString()) return 'Yesterday';
  return d.toLocaleDateString('en-US', { weekday: 'long', month: 'short', day: 'numeric' });
}

export function Activity() {
  const [filter, setFilter] = useState<'all' | 'mine'>('all');
  const [items, setItems] = useState<ActivityHit[]>([]);
  const [currentUserId, setCurrentUserId] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [actorProfiles, setActorProfiles] = useState<Record<string, { name: string; email?: string; avatar?: string }>>({});

  const load = useCallback(async () => {
    setLoading(true);
    try {
      const [boards, me] = await Promise.all([
        getMyBoards(),
        getCurrentUser().catch(() => null),
      ]);
      setCurrentUserId(me?.id ?? null);
      const pages = await Promise.all(
        boards.map((b) =>
          getBoardActivities(b.id, 0, 20)
            .then((page) => page.content.map((a) => ({ ...a, boardTitle: b.title })))
            .catch(() => [] as ActivityHit[]),
        ),
      );
      const all = pages.flat().sort((a, b) => {
        const ta = a.occurredAt ? new Date(a.occurredAt).getTime() : 0;
        const tb = b.occurredAt ? new Date(b.occurredAt).getTime() : 0;
        return tb - ta;
      });
      setItems(all);
      setError(null);

      const uniqueActorIds = Array.from(new Set(all.map((a) => a.actorId).filter(Boolean))) as string[];
      const profiles: Record<string, { name: string; email?: string; avatar?: string }> = {};
      await Promise.all(
        uniqueActorIds.map(async (actorId) => {
          try {
            const u = await getPublicUser(actorId);
            const name = u.displayName || u.fullName || `User ${actorId.slice(0, 6)}`;
            profiles[actorId] = {
              name,
              email: u.email || undefined,
              avatar: u.avatarUrl || `https://ui-avatars.com/api/?name=${encodeURIComponent(name)}&background=fee2e2&color=b91c1c`,
            };
          } catch (err) {
            console.error('Failed to load profile for actor:', actorId, err);
          }
        })
      );
      setActorProfiles((prev) => ({ ...prev, ...profiles }));
    } catch (err) {
      setError((err as Error).message);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    load();
  }, [load]);

  const visible = filter === 'mine' && currentUserId ? items.filter((a) => a.actorId === currentUserId) : items;

  const grouped = visible.reduce((acc, item) => {
    const day = formatDay(item.occurredAt);
    (acc[day] ||= []).push(item);
    return acc;
  }, {} as Record<string, ActivityHit[]>);

  return (
    <div className="max-w-4xl mx-auto p-8">
      <div className="mb-8">
        <h1 className="text-2xl font-bold text-slate-900 flex items-center gap-3">
          <ActivityIcon className="w-7 h-7 text-red-600" />
          Global Activity
        </h1>
        <p className="text-slate-500 mt-1 ml-10">Everything happening across all your boards.</p>
      </div>

      <div className="flex items-center justify-between mb-6">
        <div className="flex items-center gap-1 bg-slate-100 p-1 rounded-lg">
          <button
            onClick={() => setFilter('all')}
            className={`px-3 py-1.5 text-sm font-medium rounded-md transition-colors ${filter === 'all' ? 'bg-white text-slate-900 shadow-sm' : 'text-slate-500'}`}>
            All activity
          </button>
          <button
            onClick={() => setFilter('mine')}
            className={`px-3 py-1.5 text-sm font-medium rounded-md transition-colors ${filter === 'mine' ? 'bg-white text-slate-900 shadow-sm' : 'text-slate-500'}`}>
            My activity
          </button>
        </div>
      </div>

      {loading ? (
        <div className="flex items-center justify-center gap-2 p-12 text-slate-500">
          <Loader2 className="w-5 h-5 animate-spin" /> Loading activity…
        </div>
      ) : error ? (
        <div className="bg-white border border-slate-200 rounded-xl p-10 text-center text-sm text-rose-600">{error}</div>
      ) : visible.length === 0 ? (
        <div className="bg-white border border-slate-200 rounded-xl p-12 text-center text-sm text-slate-400">
          No activity yet.
        </div>
      ) : (
        <div className="space-y-8">
          {Object.entries(grouped).map(([day, dayItems]) => (
            <div key={day}>
              <div className="sticky top-0 bg-slate-50 py-2 mb-3 z-10">
                <h3 className="text-xs font-semibold text-slate-500 uppercase tracking-wider">{day}</h3>
              </div>
              <div className="bg-white border border-slate-200 rounded-xl shadow-sm overflow-hidden">
                {dayItems.map((entry, idx) => {
                  const config = configFor(entry.action);
                  const Icon = config.icon;
                  const profile = actorProfiles[entry.actorId];
                  const name = profile?.name || entry.actorName || entry.actorId || 'Someone';
                  return (
                    <motion.div
                      key={entry.id}
                      initial={{ opacity: 0, x: -10 }}
                      animate={{ opacity: 1, x: 0 }}
                      transition={{ delay: Math.min(idx * 0.04, 0.3) }}
                      className="flex gap-4 p-4 border-b border-slate-100 last:border-b-0 hover:bg-slate-50/50 transition-colors">
                      <div className="relative">
                        <img
                          src={profile?.avatar || avatarUrl(name)}
                          alt={name}
                          className="h-9 w-9 rounded-full object-cover bg-slate-100" />
                        <div className={`absolute -bottom-1 -right-1 ${config.bg} rounded-full p-1 border border-white shadow-sm`}>
                          <Icon className={`w-3 h-3 ${config.color}`} />
                        </div>
                      </div>
                      <div className="flex-1 min-w-0">
                        <p className="text-sm text-slate-800 leading-snug">
                          <span className="font-semibold text-slate-900">{name}</span>{' '}
                          {profile?.email && (
                            <span className="text-xs text-slate-500 font-normal">({profile.email})</span>
                          )}{' '}
                          <span className="text-slate-600">{config.verb}</span>
                        </p>
                        <div className="flex items-center gap-2 mt-1">
                          <span className="text-xs font-medium text-slate-500 bg-slate-100 px-2 py-0.5 rounded">
                            {entry.boardTitle}
                          </span>
                          {entry.occurredAt && (
                            <span className="text-xs text-slate-400">
                              {new Date(entry.occurredAt).toLocaleTimeString('en-US', {
                                hour: 'numeric',
                                minute: '2-digit',
                              })}
                            </span>
                          )}
                        </div>
                      </div>
                    </motion.div>
                  );
                })}
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
