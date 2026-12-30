import React from 'react';
interface TrolleLogoProps {
  className?: string;
}
/**
 * Trolle brand mark — inspired by the Trello two-bar logo but flipped
 * (horizontal bars instead of vertical) and rendered in red.
 */
export function TrolleLogo({ className = 'w-5 h-5' }: TrolleLogoProps) {
  return (
    <svg
      viewBox="0 0 24 24"
      fill="none"
      xmlns="http://www.w3.org/2000/svg"
      className={className}
      aria-hidden="true">
      
      <rect x="2" y="2" width="20" height="20" rx="4" fill="#DC2626" />
      <rect x="5" y="5" width="14" height="5" rx="1.2" fill="#FFFFFF" />
      <rect x="5" y="12" width="9" height="5" rx="1.2" fill="#FFFFFF" />
    </svg>);

}