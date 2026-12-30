import React, { useEffect, useState } from 'react';
import { useQueryClient } from '@tanstack/react-query';
import { boardKeys } from '@/hooks/useBoardData';
import { Link, useParams, useNavigate } from '@/lib/navigation';
import {
  ArrowLeft,
  Globe,
  Lock,
  Link as LinkIcon,
  Copy,
  Check,
  RefreshCw,
  Archive,
  Trash2,
  AlertTriangle,
  Palette
} from
  'lucide-react';
import {
  getBoard,
  updateBoard,
  regenerateBoardCode,
  archiveBoard,
  deleteBoard
} from '@/lib/api/boards';
import type { BoardVisibility } from '@/lib/api/types';

const BACKGROUND_COLORS = [
  'bg-red-500',
  'bg-emerald-500',
  'bg-sky-500',
  'bg-amber-500',
  'bg-violet-500',
  'bg-rose-500',
  'bg-slate-500'];


const VISIBILITY_OPTIONS = [
{
  id: 'PRIVATE',
  icon: Lock,
  label: 'Private',
  desc: 'Only invited members can access this board.'
},
{
  id: 'LINK',
  icon: LinkIcon,
  label: 'Link',
  desc: 'Anyone with the board code or link can join.'
},
{
  id: 'PUBLIC',
  icon: Globe,
  label: 'Public',
  desc: 'Anyone with the link can find and view this board.'
}] as
const;

export function BoardSettings() {
  const { id } = useParams();
  const boardId = typeof id === 'string' ? id : '';
  const navigate = useNavigate();
  const queryClient = useQueryClient();

  const [loading, setLoading] = useState(Boolean(boardId));
  const [error, setError] = useState<string | null>(null);
  const [saving, setSaving] = useState(false);
  const [saved, setSaved] = useState(false);

  const [title, setTitle] = useState('');
  const [description, setDescription] = useState('');
  const [visibility, setVisibility] = useState<BoardVisibility>('PRIVATE');
  const [coverColor, setCoverColor] = useState<string>(BACKGROUND_COLORS[0]);
  const [boardCode, setBoardCode] = useState('');

  const [copied, setCopied] = useState(false);
  const [regenerating, setRegenerating] = useState(false);
  const [archiving, setArchiving] = useState(false);
  const [deleting, setDeleting] = useState(false);
  const [confirmDelete, setConfirmDelete] = useState(false);
  const [deleteInput, setDeleteInput] = useState('');

  useEffect(() => {
    if (!boardId) {
      setLoading(false);
      return;
    }

    let cancelled = false;
    setLoading(true);
    getBoard(boardId).
      then((board) => {
        if (cancelled) return;
        setTitle(board.title);
        setDescription(board.description ?? '');
        setVisibility(board.visibility);
        setBoardCode(board.boardCode);
        if (board.backgroundValue) setCoverColor(board.backgroundValue);
        setError(null);
      }).
      catch((err: Error) => {
        if (!cancelled) setError(err.message);
      }).
      finally(() => {
        if (!cancelled) setLoading(false);
      });

    return () => {
      cancelled = true;
    };
  }, [boardId]);

  const handleSave = async () => {
    if (!boardId || saving || !title.trim()) return;
    setSaving(true);
    setError(null);
    try {
      await updateBoard(boardId, {
        title: title.trim(),
        description: description.trim(),
        visibility,
        backgroundType: 'COLOR',
        backgroundValue: coverColor
      });
      setSaved(true);
      setTimeout(() => setSaved(false), 2000);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to save board settings.');
    } finally {
      setSaving(false);
    }
  };

  const handleCopyCode = async () => {
    try {
      await navigator.clipboard.writeText(boardCode);
      setCopied(true);
      setTimeout(() => setCopied(false), 1200);
    } catch {}
  };

  const handleRegenerate = async () => {
    if (!boardId || regenerating) return;
    setRegenerating(true);
    setError(null);
    try {
      const board = await regenerateBoardCode(boardId);
      setBoardCode(board.boardCode);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to regenerate the board code.');
    } finally {
      setRegenerating(false);
    }
  };

  const handleArchive = async () => {
    if (!boardId || archiving) return;
    setArchiving(true);
    setError(null);
    try {
      await archiveBoard(boardId);
      queryClient.invalidateQueries({ queryKey: boardKeys.mine });
      navigate('/boards');
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to archive this board.');
      setArchiving(false);
    }
  };

  const handleDelete = async () => {
    if (!boardId || deleting || deleteInput !== 'DELETE') return;
    setDeleting(true);
    setError(null);
    try {
      await deleteBoard(boardId);
      queryClient.invalidateQueries({ queryKey: boardKeys.mine });
      navigate('/boards');
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to delete this board.');
      setDeleting(false);
      setConfirmDelete(false);
    }
  };

  return (
    <div className="max-w-3xl mx-auto p-8">
      <div className="mb-6">
        <Link
          to={boardId ? `/boards/${boardId}` : '/boards'}
          className="inline-flex items-center gap-2 text-sm font-medium text-slate-500 hover:text-slate-900 transition-colors mb-4">

          <ArrowLeft className="w-4 h-4" /> Back to board
        </Link>
        <h1 className="text-2xl font-bold text-slate-900">Board Settings</h1>
        <p className="text-slate-500 mt-1">
          Configure how this board behaves and who can access it.
        </p>
      </div>

      {error &&
      <div className="mb-6 rounded-lg border border-rose-200 bg-rose-50 px-4 py-2 text-sm font-medium text-rose-700">
        {error}
      </div>
      }

      {loading ?
      <div className="rounded-xl border border-slate-200 bg-white p-12 text-center text-sm text-slate-500">
        Loading board settings...
      </div> :

      <>
        {/* General */}
        <section className="bg-white border border-slate-200 rounded-xl shadow-sm p-6 mb-6">
          <h2 className="text-base font-semibold text-slate-900 mb-4">General</h2>
          <div className="space-y-4">
            <div>
              <label className="block text-sm font-medium text-slate-700 mb-1">
                Board name
              </label>
              <input
                type="text"
                value={title}
                onChange={(e) => setTitle(e.target.value)}
                className="w-full px-3 py-2 border border-slate-300 rounded-md shadow-sm focus:ring-red-500 focus:border-red-500 sm:text-sm" />

            </div>
            <div>
              <label className="block text-sm font-medium text-slate-700 mb-1">
                Description
              </label>
              <textarea
                rows={3}
                value={description}
                onChange={(e) => setDescription(e.target.value)}
                className="w-full px-3 py-2 border border-slate-300 rounded-md shadow-sm focus:ring-red-500 focus:border-red-500 sm:text-sm" />

            </div>
          </div>
        </section>

        {/* Appearance */}
        <section className="bg-white border border-slate-200 rounded-xl shadow-sm p-6 mb-6">
          <h2 className="text-base font-semibold text-slate-900 mb-4 flex items-center gap-2">
            <Palette className="w-4 h-4 text-slate-500" /> Appearance
          </h2>
          <label className="block text-sm font-medium text-slate-700 mb-2">
            Background
          </label>
          <div className="grid grid-cols-6 gap-2">
            {BACKGROUND_COLORS.map((c) =>
            <button
              key={c}
              onClick={() => setCoverColor(c)}
              className={`h-16 rounded-lg ${c} hover:ring-2 hover:ring-offset-2 hover:ring-slate-400 transition-all ${coverColor === c ? 'ring-2 ring-offset-2 ring-slate-900' : ''}`} />

            )}
          </div>
        </section>

        {/* Visibility */}
        <section className="bg-white border border-slate-200 rounded-xl shadow-sm p-6 mb-6">
          <h2 className="text-base font-semibold text-slate-900 mb-1">
            Visibility
          </h2>
          <p className="text-sm text-slate-500 mb-4">
            Control who can see and join this board.
          </p>

          <div className="space-y-2">
            {VISIBILITY_OPTIONS.map((opt) => {
              const Icon = opt.icon;
              const active = visibility === opt.id;
              return (
                <button
                  key={opt.id}
                  onClick={() => setVisibility(opt.id)}
                  className={`w-full text-left flex items-start gap-3 p-3 rounded-lg border transition-all ${active ? 'border-red-500 bg-red-50/50 ring-1 ring-red-500' : 'border-slate-200 hover:bg-slate-50'}`}>

                  <div
                    className={`p-1.5 rounded-md ${active ? 'bg-red-100 text-red-600' : 'bg-slate-100 text-slate-500'}`}>

                    <Icon className="w-5 h-5" />
                  </div>
                  <div className="flex-1">
                    <div className="text-sm font-semibold text-slate-900">
                      {opt.label}
                    </div>
                    <div className="text-xs text-slate-500 mt-0.5">
                      {opt.desc}
                    </div>
                  </div>
                  <div
                    className={`w-4 h-4 rounded-full border-2 flex items-center justify-center ${active ? 'border-red-500' : 'border-slate-300'}`}>

                    {active &&
                    <div className="w-2 h-2 rounded-full bg-red-500" />
                    }
                  </div>
                </button>);

            })}
          </div>

          {/* Board code section */}
          {visibility === 'LINK' &&
          <div className="mt-5 pt-5 border-t border-slate-200">
              <label className="block text-sm font-medium text-slate-700 mb-2">
                Board code
              </label>
              <div className="flex items-center gap-2">
                <div className="flex-1 bg-slate-50 border border-slate-200 rounded-md px-3 py-2 font-mono text-lg tracking-widest text-center font-bold text-slate-700">
                  {boardCode || '—'}
                </div>
                <button
                onClick={handleCopyCode}
                className={`p-2.5 border rounded-md shadow-sm transition-colors ${copied ? 'bg-emerald-50 border-emerald-200 text-emerald-700' : 'bg-white border-slate-300 text-slate-600 hover:bg-slate-50'}`}
                title="Copy">

                  {copied ?
                <Check className="w-4 h-4" /> :

                <Copy className="w-4 h-4" />
                }
                </button>
                <button
                onClick={handleRegenerate}
                disabled={regenerating}
                className="p-2.5 bg-white border border-slate-300 rounded-md text-slate-600 hover:bg-slate-50 disabled:opacity-50 shadow-sm transition-colors"
                title="Regenerate">

                  <RefreshCw className={`w-4 h-4 ${regenerating ? 'animate-spin' : ''}`} />
                </button>
              </div>
              <p className="text-xs text-slate-500 mt-2">
                Regenerating will invalidate the old code immediately.
              </p>
            </div>
          }
        </section>

        {/* Save */}
        <div className="flex items-center justify-end gap-3 mb-6">
          {saved &&
          <span className="text-sm font-medium text-emerald-600">Saved</span>
          }
          <button
            onClick={handleSave}
            disabled={saving || !title.trim()}
            className="px-4 py-2 text-sm font-semibold text-white bg-red-600 hover:bg-red-700 disabled:bg-red-300 disabled:cursor-not-allowed rounded-lg shadow-sm transition-colors">

            {saving ? 'Saving…' : 'Save changes'}
          </button>
        </div>

        {/* Danger Zone */}
        <section className="bg-white border border-rose-200 rounded-xl shadow-sm p-6">
          <h2 className="text-base font-semibold text-rose-700 mb-1 flex items-center gap-2">
            <AlertTriangle className="w-4 h-4" /> Danger zone
          </h2>
          <p className="text-sm text-slate-500 mb-5">
            These actions are not reversible. Proceed with caution.
          </p>

          <div className="space-y-3">
            <div className="flex items-center justify-between p-3 border border-slate-200 rounded-lg">
              <div>
                <div className="text-sm font-semibold text-slate-900">
                  Archive board
                </div>
                <div className="text-xs text-slate-500 mt-0.5">
                  Hide this board from your boards. You can restore it later.
                </div>
              </div>
              <button
                onClick={handleArchive}
                disabled={archiving}
                className="flex items-center gap-2 text-sm font-medium bg-white border border-slate-300 hover:bg-slate-50 disabled:opacity-50 text-slate-700 px-3 py-1.5 rounded-md shadow-sm transition-colors">

                <Archive className="w-4 h-4" /> {archiving ? 'Archiving…' : 'Archive'}
              </button>
            </div>

            <div className="flex items-center justify-between p-3 border border-rose-200 bg-rose-50/30 rounded-lg">
              <div>
                <div className="text-sm font-semibold text-rose-700">
                  Delete board permanently
                </div>
                <div className="text-xs text-slate-500 mt-0.5">
                  All tasks, comments, and attachments will be permanently
                  deleted.
                </div>
              </div>
              <button
                onClick={() => {
                  setDeleteInput('');
                  setConfirmDelete(true);
                }}
                className="flex items-center gap-2 text-sm font-medium bg-rose-600 hover:bg-rose-700 text-white px-3 py-1.5 rounded-md shadow-sm transition-colors">

                <Trash2 className="w-4 h-4" /> Delete
              </button>
            </div>
          </div>
        </section>
      </>
      }

      {/* Delete confirm modal */}
      {confirmDelete &&
      <div className="fixed inset-0 bg-slate-900/40 backdrop-blur-sm z-50 flex items-center justify-center p-4">
          <div className="bg-white rounded-xl shadow-2xl max-w-md w-full p-6">
            <div className="flex items-center gap-3 mb-4">
              <div className="p-2 bg-rose-100 text-rose-600 rounded-full">
                <AlertTriangle className="w-5 h-5" />
              </div>
              <h3 className="text-lg font-bold text-slate-900">
                Delete this board?
              </h3>
            </div>
            <p className="text-sm text-slate-600 mb-4">
              This will permanently delete{' '}
              <span className="font-semibold">{title}</span> and all
              of its tasks. This action cannot be undone.
            </p>
            <p className="text-sm text-slate-700 mb-2">
              Type <span className="font-mono font-bold">DELETE</span> to
              confirm.
            </p>
            <input
            type="text"
            value={deleteInput}
            onChange={(e) => setDeleteInput(e.target.value)}
            autoFocus
            placeholder="DELETE"
            className="w-full px-3 py-2 border border-slate-300 rounded-md mb-4 focus:ring-rose-500 focus:border-rose-500 sm:text-sm" />

            <div className="flex justify-end gap-2">
              <button
              onClick={() => setConfirmDelete(false)}
              className="px-4 py-2 text-sm font-medium text-slate-700 bg-white border border-slate-300 hover:bg-slate-50 rounded-md transition-colors">

                Cancel
              </button>
              <button
              onClick={handleDelete}
              disabled={deleteInput !== 'DELETE' || deleting}
              className="px-4 py-2 text-sm font-medium text-white bg-rose-600 hover:bg-rose-700 disabled:bg-rose-300 disabled:cursor-not-allowed rounded-md transition-colors">

                {deleting ? 'Deleting…' : 'Delete board'}
              </button>
            </div>
          </div>
        </div>
      }
    </div>);

}
