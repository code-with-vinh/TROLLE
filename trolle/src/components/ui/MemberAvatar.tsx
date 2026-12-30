import React from 'react';
import { User } from '@/types/board';
interface MemberAvatarProps {
  user: User;
  size?: 'sm' | 'md' | 'lg';
  className?: string;
  showTooltip?: boolean;
}
export function MemberAvatar({
  user,
  size = 'md',
  className = '',
  showTooltip = true
}: MemberAvatarProps) {
  const sizeClasses = {
    sm: 'w-6 h-6 text-xs',
    md: 'w-8 h-8 text-sm',
    lg: 'w-10 h-10 text-base'
  };
  return (
    <div className={`relative group inline-block ${className}`}>
      <img
        src={user.avatar}
        alt={user.name}
        className={`${sizeClasses[size]} rounded-full border-2 border-white object-cover bg-slate-200`} />
      
      {showTooltip &&
      <div className="absolute bottom-full left-1/2 -translate-x-1/2 mb-2 px-2 py-1 bg-slate-800 text-white text-xs rounded opacity-0 group-hover:opacity-100 transition-opacity whitespace-nowrap pointer-events-none z-50">
          {user.name}
        </div>
      }
    </div>);

}