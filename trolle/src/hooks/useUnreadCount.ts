import { useEffect, useState } from 'react';
import { getUnreadCount } from '@/lib/api/notifications';

/**
 * Unread notification count, shared by the sidebar badge and the top-bar bell so
 * both always agree. Refetches whenever something dispatches the
 * `unreadCountChanged` window event (e.g. after marking notifications read).
 */
export function useUnreadCount(): number {
  const [count, setCount] = useState(0);

  useEffect(() => {
    let cancelled = false;
    const fetchCount = () => {
      getUnreadCount()
        .then((data) => {
          if (!cancelled) setCount(data.unreadCount);
        })
        .catch(() => undefined);
    };

    fetchCount();
    window.addEventListener('unreadCountChanged', fetchCount);
    return () => {
      cancelled = true;
      window.removeEventListener('unreadCountChanged', fetchCount);
    };
  }, []);

  return count;
}
