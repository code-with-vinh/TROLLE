import React, { useMemo, useRef, useState } from 'react';
import type { User } from '@/types/board';
import { MemberAvatar } from './ui/MemberAvatar';

/**
 * Matches the mention being typed: an "@" at the start or after whitespace,
 * followed by the partial name up to the caret. One inner space is allowed so
 * full names like "@Nguyen Huu Tung" keep matching while being typed.
 */
const MENTION_QUERY = /(?:^|\s)@([^\n@]{0,30})$/;
const MAX_SUGGESTIONS = 6;

/** Board members explicitly named with "@Name" in the text. */
export function extractMentions(text: string, members: User[]): User[] {
  return members.filter((m) => m.name && text.includes(`@${m.name}`));
}

/**
 * Textarea with an "@" autocomplete over board members. Picking a name inserts
 * "@Full Name " so {@link extractMentions} can recover the mention list from the
 * text alone — editing or deleting the name drops the mention automatically.
 */
export function MentionTextarea({
  value,
  onChange,
  members,
  placeholder,
  className,
  disabled,
}: {
  value: string;
  onChange: (value: string) => void;
  members: User[];
  placeholder?: string;
  className?: string;
  disabled?: boolean;
}) {
  const ref = useRef<HTMLTextAreaElement>(null);
  const [query, setQuery] = useState<string | null>(null);
  const [atIndex, setAtIndex] = useState(0);
  const [active, setActive] = useState(0);

  const suggestions = useMemo(() => {
    if (query === null) return [];
    const q = query.trim().toLowerCase();
    return members.filter((m) => m.name?.toLowerCase().includes(q)).slice(0, MAX_SUGGESTIONS);
  }, [query, members]);

  const open = query !== null && suggestions.length > 0;

  const syncQuery = (text: string, caret: number) => {
    const match = text.slice(0, caret).match(MENTION_QUERY);
    if (!match) {
      setQuery(null);
      return;
    }
    setQuery(match[1]);
    // Index of the "@" itself: end of the match minus the captured name and the "@".
    setAtIndex(caret - match[1].length - 1);
    setActive(0);
  };

  const handleChange = (e: React.ChangeEvent<HTMLTextAreaElement>) => {
    onChange(e.target.value);
    syncQuery(e.target.value, e.target.selectionStart ?? e.target.value.length);
  };

  const pick = (member: User) => {
    const el = ref.current;
    const caret = el?.selectionStart ?? value.length;
    const inserted = `@${member.name} `;
    const before = value.slice(0, atIndex);
    const next = before + inserted + value.slice(caret);
    onChange(next);
    setQuery(null);
    // Put the caret straight after the inserted name so typing can continue.
    requestAnimationFrame(() => {
      const pos = before.length + inserted.length;
      el?.focus();
      el?.setSelectionRange(pos, pos);
    });
  };

  const handleKeyDown = (e: React.KeyboardEvent<HTMLTextAreaElement>) => {
    if (!open) return;
    if (e.key === 'ArrowDown') {
      e.preventDefault();
      setActive((i) => (i + 1) % suggestions.length);
    } else if (e.key === 'ArrowUp') {
      e.preventDefault();
      setActive((i) => (i - 1 + suggestions.length) % suggestions.length);
    } else if (e.key === 'Enter' || e.key === 'Tab') {
      e.preventDefault();
      pick(suggestions[active]);
    } else if (e.key === 'Escape') {
      e.preventDefault();
      setQuery(null);
    }
  };

  return (
    <div className="relative">
      <textarea
        ref={ref}
        value={value}
        disabled={disabled}
        onChange={handleChange}
        onKeyDown={handleKeyDown}
        onClick={(e) => syncQuery(value, e.currentTarget.selectionStart ?? 0)}
        onBlur={() => setTimeout(() => setQuery(null), 120)}
        placeholder={placeholder}
        className={className}
      />

      {open && (
        <ul
          role="listbox"
          className="absolute left-2 bottom-2 z-30 w-64 max-h-56 overflow-y-auto rounded-lg border border-slate-200 bg-white shadow-xl py-1">
          {suggestions.map((member, i) => (
            <li key={member.id}>
              <button
                type="button"
                role="option"
                aria-selected={i === active}
                onMouseDown={(e) => e.preventDefault()}
                onMouseEnter={() => setActive(i)}
                onClick={() => pick(member)}
                className={`flex w-full items-center gap-2 px-2.5 py-1.5 text-left transition-colors ${
                  i === active ? 'bg-red-50' : 'hover:bg-slate-50'
                }`}>
                <MemberAvatar user={member} size="sm" showTooltip={false} />
                <span className="truncate text-sm font-medium text-slate-700">{member.name}</span>
              </button>
            </li>
          ))}
        </ul>
      )}
    </div>
  );
}
