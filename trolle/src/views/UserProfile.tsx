import React, { useEffect, useMemo, useState } from 'react';
import { useParams, Link } from '@/lib/navigation';
import {
  Mail,
  Briefcase,
  Calendar,
  AtSign } from
'lucide-react';
import { LabelPill } from '../components/ui/LabelPill';
import { PriorityBadge } from '../components/ui/PriorityBadge';
import { getPublicUser } from '@/lib/api/users';
import { getMyBoards } from '@/lib/api/boards';
import { searchTasks } from '@/lib/api/tasks';
import { currentUserToMember, taskFromApi } from '@/lib/task-mappers';
import { useCurrentUser } from '@/hooks/useCurrentUser';
import type { PublicUserResponse } from '@/lib/api/types';
import type { Task } from '@/types/board';

export function UserProfile() {
  const { id } = useParams();
  const userId = String(id ?? '');
  const { user } = useCurrentUser();
  const currentMember = useMemo(() => currentUserToMember(user), [user]);
  const [profile, setProfile] = useState<PublicUserResponse | null>(null);
  const [loading, setLoading] = useState(Boolean(userId));
  const [error, setError] = useState<string | null>(null);
  const [userTasks, setUserTasks] = useState<Task[]>([]);
  const displayName =
    profile?.displayName || profile?.fullName || profile?.email || 'Workspace member';
  const avatarUrl =
    profile?.avatarUrl ||
    `https://ui-avatars.com/api/?name=${encodeURIComponent(displayName)}&background=fee2e2&color=b91c1c`;

  // Tasks assigned to this user, gathered across the boards the viewer can see.
  useEffect(() => {
    if (!userId) return;

    let cancelled = false;
    getMyBoards()
      .then(async (boards) => {
        const perBoard = await Promise.all(
          boards.map((b) =>
            searchTasks({ boardId: b.id, assigneeId: userId, size: 50 })
              .then((page) => page.content ?? [])
              .catch(() => []),
          ),
        );
        if (!cancelled) {
          setUserTasks(perBoard.flat().map((t) => taskFromApi(t, currentMember)));
        }
      })
      .catch(() => {
        if (!cancelled) setUserTasks([]);
      });

    return () => {
      cancelled = true;
    };
  }, [userId, currentMember]);

  useEffect(() => {
    if (!userId) return;

    let cancelled = false;
    setLoading(true);
    getPublicUser(userId)
      .then((result) => {
        if (!cancelled) {
          setProfile(result);
          setError(null);
        }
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
  }, [userId]);

  return (
    <div className="max-w-4xl mx-auto p-8">
      <div className="bg-white border border-slate-200 rounded-xl shadow-sm overflow-hidden mb-6">
        <div className="h-32 bg-gradient-to-r from-red-500 via-rose-500 to-amber-500" />
        <div className="px-6 pb-6 -mt-12">
          <div className="flex items-end justify-between">
            <img
              src={avatarUrl}
              alt={displayName}
              className="w-24 h-24 rounded-2xl border-4 border-white shadow-lg object-cover bg-slate-200" />

            <div className="flex gap-2">
              <button className="bg-red-600 hover:bg-red-700 text-white px-3 py-1.5 rounded-md text-sm font-medium shadow-sm flex items-center gap-2 transition-colors">
                <Mail className="w-4 h-4" />
                Message
              </button>
              <button className="bg-red-600 hover:bg-red-700 text-white px-3 py-1.5 rounded-md text-sm font-medium shadow-sm flex items-center gap-2 transition-colors">
                <AtSign className="w-4 h-4" /> Mention
              </button>
            </div>
          </div>
          <div className="mt-4">
            <h1 className="text-2xl font-bold text-slate-900">{displayName}</h1>
            <p className="text-slate-500 mt-1">
              {profile?.jobTitle || 'Workspace member'}
            </p>
          </div>
          <div className="flex flex-wrap gap-x-6 gap-y-2 mt-4 text-sm text-slate-600">
            {profile?.jobTitle &&
            <span className="flex items-center gap-1.5">
              <Briefcase className="w-4 h-4 text-slate-400" /> {profile.jobTitle}
            </span>
            }
            <span className="flex items-center gap-1.5">
              <Calendar className="w-4 h-4 text-slate-400" /> Trolle member
            </span>
          </div>
        </div>
      </div>

      {error &&
      <div className="mb-6 rounded-md bg-amber-50 px-3 py-2 text-sm font-medium text-amber-700">
        {error}
      </div>
      }

      <div className="grid grid-cols-1 md:grid-cols-3 gap-6 mb-6">
        <div className="md:col-span-2 bg-white border border-slate-200 rounded-xl shadow-sm p-5">
          <h2 className="font-semibold text-slate-900 mb-2">About</h2>
          <p className="text-sm text-slate-600 leading-relaxed">
            {loading ? 'Loading profile...' : profile?.bio || 'No bio has been added yet.'}
          </p>
        </div>
        <div className="bg-white border border-slate-200 rounded-xl shadow-sm p-5">
          <h2 className="font-semibold text-slate-900 mb-3">Activity stats</h2>
          <div className="space-y-2 text-sm">
            <div className="flex justify-between">
              <span className="text-slate-500">Assigned tasks</span>
              <span className="font-semibold text-slate-900">
                {userTasks.length}
              </span>
            </div>
          </div>
        </div>
      </div>

      <div className="bg-white border border-slate-200 rounded-xl shadow-sm overflow-hidden">
        <div className="px-5 py-3 border-b border-slate-200">
          <h2 className="font-semibold text-slate-900">Assigned tasks</h2>
        </div>
        {userTasks.length === 0 ?
        <div className="p-8 text-center text-sm text-slate-500">
          No tasks assigned.
        </div> :
        <div className="divide-y divide-slate-100">
          {userTasks.map((task) =>
          <Link
            key={task.id}
            to={`/tasks/${task.id}`}
            className="flex items-center gap-3 px-5 py-3 hover:bg-slate-50 transition-colors group">
            <PriorityBadge priority={task.priority} />
            <div className="flex-1 min-w-0">
              <div className="text-sm font-medium text-slate-900 group-hover:text-red-600 transition-colors truncate">
                {task.title}
              </div>
              <div className="flex gap-1 mt-1">
                {task.labels.slice(0, 3).map((l) =>
                <LabelPill key={l.id} label={l} />
                )}
              </div>
            </div>
          </Link>
          )}
        </div>
        }
      </div>
    </div>);
}
