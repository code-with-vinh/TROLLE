import { useEffect, useMemo, useState } from 'react';
import { getPublicUser } from '@/lib/api/users';
import { useBoardMembers } from './useBoardData';
import type { User } from '@/types/board';

const avatarFor = (name: string) =>
  `https://ui-avatars.com/api/?name=${encodeURIComponent(name)}&background=fee2e2&color=b91c1c`;

const fallbackMember = (userId: string): User => {
  const name = `User ${userId.slice(0, 6)}`;
  return { id: userId, name, avatar: avatarFor(name) };
};

/**
 * Resolve a board's members into full {@link User} profiles (display name + avatar),
 * fetching each public profile once. This is the single source of truth for the
 * "who is on this board" list used by task assignee pickers and detail panels.
 *
 * The current user is seeded directly (no network) so their name shows instantly.
 */
export function useBoardMemberProfiles(boardId: string, currentMember?: User | null): User[] {
  const { data: membersResponse } = useBoardMembers(boardId);
  const [profiles, setProfiles] = useState<Record<string, User>>({});

  useEffect(() => {
    if (!membersResponse) return;
    let cancelled = false;

    const resolve = async () => {
      const next: Record<string, User> = {};
      if (currentMember) next[currentMember.id] = currentMember;

      await Promise.all(
        membersResponse.map(async (m) => {
          if (currentMember && m.userId === currentMember.id) return;
          try {
            const u = await getPublicUser(m.userId);
            const name = u.displayName || u.fullName || u.email || `User ${m.userId.slice(0, 6)}`;
            next[m.userId] = { id: m.userId, name, avatar: u.avatarUrl || avatarFor(name) };
          } catch {
            next[m.userId] = fallbackMember(m.userId);
          }
        }),
      );

      if (!cancelled) setProfiles(next);
    };

    resolve();
    return () => {
      cancelled = true;
    };
  }, [membersResponse, currentMember]);

  return useMemo(() => {
    if (!membersResponse) return [];
    return membersResponse.map(
      (m) =>
        profiles[m.userId] ??
        (currentMember && m.userId === currentMember.id ? currentMember : fallbackMember(m.userId)),
    );
  }, [membersResponse, profiles, currentMember]);
}
