import React, { useState } from 'react';
import { Comment } from '@/types/board';
import { MemberAvatar } from './ui/MemberAvatar';
type CommentThreadProps =
  | {
      comment: Comment;
      comments?: never;
      onUpdate?: (commentId: string, content: string) => Promise<void> | void;
      onDelete?: (commentId: string) => Promise<void> | void;
    }
  | {
      comment?: never;
      comments: Comment[];
      onUpdate?: (commentId: string, content: string) => Promise<void> | void;
      onDelete?: (commentId: string) => Promise<void> | void;
    };

export function CommentThread({ comment, comments, onUpdate, onDelete }: CommentThreadProps) {
  if (comments) {
    return (
      <>
        {comments.map((item) => (
          <CommentItem key={item.id} comment={item} onUpdate={onUpdate} onDelete={onDelete} />
        ))}
      </>
    );
  }

  return <CommentItem comment={comment} onUpdate={onUpdate} onDelete={onDelete} />;
}

type CommentItemProps = {
  comment: Comment;
  onUpdate?: (commentId: string, content: string) => Promise<void> | void;
  onDelete?: (commentId: string) => Promise<void> | void;
};

function CommentItem({ comment, onUpdate, onDelete }: CommentItemProps) {
  const [isEditing, setIsEditing] = useState(false);
  const [draft, setDraft] = useState(comment.content);
  const [saving, setSaving] = useState(false);

  const formattedTime = new Date(comment.createdAt).toLocaleDateString(
    'en-US',
    {
      month: 'short',
      day: 'numeric',
      hour: 'numeric',
      minute: '2-digit'
    }
  );
  const handleSave = async () => {
    const nextContent = draft.trim();
    if (!nextContent || nextContent === comment.content) {
      setIsEditing(false);
      setDraft(comment.content);
      return;
    }

    setSaving(true);
    try {
      await onUpdate?.(comment.id, nextContent);
      setIsEditing(false);
    } finally {
      setSaving(false);
    }
  };

  return (
    <div className="flex gap-3 mb-4">
      <MemberAvatar user={comment.author} size="md" className="flex-shrink-0" />
      <div className="flex-1">
        <div className="flex items-baseline gap-2 mb-1">
          <span className="font-semibold text-sm text-slate-900">
            {comment.author.name}
          </span>
          <span className="text-xs text-slate-500">{formattedTime}</span>
          {comment.isEdited &&
          <span className="text-xs text-slate-400">(edited)</span>
          }
        </div>
        {isEditing ?
        <div className="bg-white border border-red-200 rounded-lg p-2 shadow-sm">
          <textarea
            value={draft}
            onChange={(event) => setDraft(event.target.value)}
            className="w-full min-h-[80px] resize-none border-0 bg-transparent p-1 text-sm text-slate-700 outline-none"
            autoFocus />
          <div className="flex items-center gap-2 border-t border-slate-100 pt-2">
            <button
              onClick={handleSave}
              disabled={saving || !draft.trim()}
              className="rounded-md bg-red-600 px-3 py-1 text-xs font-medium text-white transition-colors hover:bg-red-700 disabled:bg-red-300">
              {saving ? 'Saving...' : 'Save'}
            </button>
            <button
              onClick={() => {
                setDraft(comment.content);
                setIsEditing(false);
              }}
              className="rounded-md px-3 py-1 text-xs font-medium text-slate-500 transition-colors hover:bg-slate-100 hover:text-slate-900">
              Cancel
            </button>
          </div>
        </div> :
        <div className="bg-white border border-slate-200 rounded-lg p-3 text-sm text-slate-700 shadow-sm">
          {comment.content}
        </div>
        }
        <div className="flex gap-3 mt-1 ml-1">
          <button className="text-xs font-medium text-slate-500 hover:text-slate-900 underline decoration-slate-300 underline-offset-2">
            Reply
          </button>
          <button
            onClick={() => setIsEditing(true)}
            className="text-xs font-medium text-slate-500 hover:text-slate-900 underline decoration-slate-300 underline-offset-2">
            Edit
          </button>
          {onDelete &&
          <button
            onClick={() => onDelete(comment.id)}
            className="text-xs font-medium text-slate-500 hover:text-rose-700 underline decoration-slate-300 underline-offset-2">
            Delete
          </button>
          }
        </div>

        {/* Replies */}
        {comment.replies && comment.replies.length > 0 &&
        <div className="mt-4 space-y-4">
            {comment.replies.map((reply) =>
          <CommentItem key={reply.id} comment={reply} onUpdate={onUpdate} onDelete={onDelete} />
          )}
          </div>
        }
      </div>
    </div>);

}
