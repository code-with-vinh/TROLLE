import React from 'react';
import { useNavigate } from '@/lib/navigation';
import { Bell } from 'lucide-react';
import { MemberAvatar } from './ui/MemberAvatar';
import { useCurrentUser } from '@/hooks/useCurrentUser';
import { useUnreadCount } from '@/hooks/useUnreadCount';

export function TopBar() {
  const navigate = useNavigate();
  const { user: currentUser } = useCurrentUser();
  const unreadCount = useUnreadCount();
  
  const accountAvatar = currentUser ?
  {
    id: currentUser.id,
    name: currentUser.profile?.displayName || currentUser.email,
    avatar: currentUser.profile?.avatarUrl || `https://ui-avatars.com/api/?name=${encodeURIComponent(currentUser.profile?.displayName || currentUser.email)}&background=fee2e2&color=b91c1c`
  } :
  {
    id: 'u1',
    name: 'User',
    avatar: 'https://ui-avatars.com/api/?name=User&background=fee2e2&color=b91c1c'
  };

  return (
    <header className="h-14 bg-white border-b border-slate-200 flex items-center justify-between px-4 flex-shrink-0">
      {/* Left side: Logo */}
      <div className="flex items-center gap-4">
        <div className="flex items-center gap-2 pl-2">
          <span className="text-lg font-extrabold bg-gradient-to-r from-red-600 to-rose-500 bg-clip-text text-transparent">
            Trolle
          </span>
        </div>
      </div>

      {/* Right side: Actions */}
      <div className="flex items-center gap-3">
        <button
          onClick={() => navigate('/notifications')}
          title={unreadCount > 0 ? `${unreadCount} unread notifications` : 'Notifications'}
          className="text-slate-500 hover:text-slate-700 p-1.5 rounded-md hover:bg-slate-100 transition-colors relative">

          <Bell className="w-5 h-5" />
          {unreadCount > 0 && (
            <span className="absolute -top-0.5 -right-0.5 min-w-4 h-4 px-1 bg-rose-500 text-white text-[10px] font-bold rounded-full border border-white flex items-center justify-center tabular-nums">
              {unreadCount > 99 ? '99+' : unreadCount}
            </span>
          )}
        </button>

        <div className="h-6 w-px bg-slate-300 mx-1"></div>

        <div onClick={() => navigate('/settings')} className="cursor-pointer">
          <MemberAvatar
            user={accountAvatar}
            size="md"
            className="cursor-pointer"
            showTooltip={false} />
        </div>
      </div>
    </header>
  );
}
