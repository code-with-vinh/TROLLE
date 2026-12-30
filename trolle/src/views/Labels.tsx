import React, { useCallback, useEffect, useState } from 'react';
import { Tag, Plus, Edit2, Trash2, Search, X, Loader2 } from 'lucide-react';
import { getMyBoards } from '@/lib/api/boards';
import { createLabel, deleteLabel, getTaskLabels, updateLabel } from '@/lib/api/tasks';
import { ConfirmDialog } from '../components/ConfirmDialog';
import type { BoardResponse, TaskLabelResponse } from '@/lib/api/types';

type LabelHit = TaskLabelResponse & { boardTitle: string };

const COLOR_PRESETS = ['#ef4444', '#10b981', '#0ea5e9', '#f59e0b', '#8b5cf6', '#64748b'];

function LabelPillReal({ name, color }: { name: string; color?: string | null }) {
  return (
    <span className="inline-flex items-center gap-1.5 rounded-md border border-slate-200 bg-slate-50 px-2.5 py-1 text-xs font-medium text-slate-700">
      <span className="w-2.5 h-2.5 rounded-full" style={{ backgroundColor: color || '#94a3b8' }} />
      {name}
    </span>
  );
}

export function Labels() {
  const [search, setSearch] = useState('');
  const [boards, setBoards] = useState<BoardResponse[]>([]);
  const [labels, setLabels] = useState<LabelHit[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [deleteTarget, setDeleteTarget] = useState<LabelHit | null>(null);

  // editor state
  const [editorOpen, setEditorOpen] = useState(false);
  const [editing, setEditing] = useState<LabelHit | null>(null);
  const [formName, setFormName] = useState('');
  const [formColor, setFormColor] = useState(COLOR_PRESETS[0]);
  const [formBoardId, setFormBoardId] = useState('');
  const [saving, setSaving] = useState(false);

  const load = useCallback(async () => {
    setLoading(true);
    try {
      const myBoards = await getMyBoards();
      setBoards(myBoards);
      const perBoard = await Promise.all(
        myBoards.map((b) =>
          getTaskLabels(b.id)
            .then((ls) => ls.map((l) => ({ ...l, boardTitle: b.title })))
            .catch(() => [] as LabelHit[]),
        ),
      );
      setLabels(perBoard.flat());
      setError(null);
    } catch (err) {
      setError((err as Error).message);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    load();
  }, [load]);

  const filtered = labels.filter((l) => l.name.toLowerCase().includes(search.toLowerCase()));

  const openCreate = () => {
    setEditing(null);
    setFormName('');
    setFormColor(COLOR_PRESETS[0]);
    setFormBoardId(boards[0]?.id ?? '');
    setEditorOpen(true);
  };

  const openEdit = (label: LabelHit) => {
    setEditing(label);
    setFormName(label.name);
    setFormColor(label.color || COLOR_PRESETS[0]);
    setFormBoardId(label.boardId);
    setEditorOpen(true);
  };

  const handleSave = async () => {
    if (!formName.trim()) return;
    setSaving(true);
    try {
      if (editing) {
        await updateLabel(editing.id, { name: formName.trim(), color: formColor });
      } else {
        if (!formBoardId) return;
        await createLabel(formBoardId, formName.trim(), formColor);
      }
      setEditorOpen(false);
      await load();
    } catch (err) {
      setError((err as Error).message);
    } finally {
      setSaving(false);
    }
  };

  const handleDelete = async (target: LabelHit) => {
    setLabels((prev) => prev.filter((l) => l.id !== target.id));
    try {
      await deleteLabel(target.id);
    } catch {
      load();
    }
  };

  return (
    <div className="max-w-4xl mx-auto p-8">
      <div className="flex items-center justify-between mb-8">
        <div>
          <h1 className="text-2xl font-bold text-slate-900 flex items-center gap-3">
            <Tag className="w-7 h-7 text-red-600" />
            Labels
          </h1>
          <p className="text-slate-500 mt-1 ml-10">Labels used across all your boards.</p>
        </div>
        <button
          onClick={openCreate}
          disabled={loading || boards.length === 0}
          className="flex items-center gap-2 bg-red-600 hover:bg-red-700 disabled:bg-red-300 text-white px-4 py-2 rounded-lg font-medium transition-colors shadow-sm">
          <Plus className="w-4 h-4" />
          Create label
        </button>
      </div>

      {error && (
        <div className="mb-4 bg-rose-50 border border-rose-200 rounded-lg p-3 text-sm text-rose-700">{error}</div>
      )}

      <div className="bg-white border border-slate-200 rounded-xl shadow-sm overflow-hidden">
        <div className="p-4 border-b border-slate-200 flex items-center justify-between bg-slate-50/50">
          <div className="relative w-64">
            <Search className="w-4 h-4 text-slate-400 absolute left-3 top-1/2 -translate-y-1/2" />
            <input
              type="text"
              value={search}
              onChange={(e) => setSearch(e.target.value)}
              placeholder="Search labels..."
              className="w-full pl-9 pr-3 py-2 border border-slate-300 rounded-md shadow-sm focus:ring-2 focus:ring-red-500 focus:border-red-500 sm:text-sm bg-white" />
          </div>
          <div className="text-sm text-slate-500">{filtered.length} labels</div>
        </div>

        <div className="divide-y divide-slate-100">
          {loading ? (
            <div className="p-12 flex items-center justify-center gap-2 text-slate-500">
              <Loader2 className="w-5 h-5 animate-spin" /> Loading labels…
            </div>
          ) : (
            <>
              {filtered.map((label) => (
                <div
                  key={`${label.boardId}-${label.id}`}
                  className="p-4 flex items-center gap-4 hover:bg-slate-50 transition-colors group">
                  <div className="w-48">
                    <LabelPillReal name={label.name} color={label.color} />
                  </div>
                  <div className="flex-1 text-sm text-slate-500">
                    in <span className="font-medium text-slate-700">{label.boardTitle}</span>
                  </div>
                  <div className="flex items-center gap-1 opacity-0 group-hover:opacity-100 transition-opacity">
                    <button
                      onClick={() => openEdit(label)}
                      className="p-2 text-slate-400 hover:text-red-600 hover:bg-red-50 rounded-md transition-colors"
                      title="Edit label">
                      <Edit2 className="w-4 h-4" />
                    </button>
                    <button
                      onClick={() => setDeleteTarget(label)}
                      className="p-2 text-slate-400 hover:text-rose-600 hover:bg-rose-50 rounded-md transition-colors"
                      title="Delete label">
                      <Trash2 className="w-4 h-4" />
                    </button>
                  </div>
                </div>
              ))}
              {filtered.length === 0 && (
                <div className="p-12 text-center text-slate-500">
                  {search ? 'No labels found.' : 'No labels yet. Create one to get started.'}
                </div>
              )}
            </>
          )}
        </div>
      </div>

      {/* Editor modal */}
      {editorOpen && (
        <div
          className="fixed inset-0 bg-slate-900/20 backdrop-blur-sm z-50 flex items-center justify-center p-4"
          onClick={() => setEditorOpen(false)}>
          <div
            className="bg-white rounded-xl shadow-2xl w-full max-w-md overflow-hidden"
            onClick={(e) => e.stopPropagation()}>
            <div className="flex items-center justify-between px-6 py-4 border-b border-slate-100">
              <h2 className="text-lg font-semibold text-slate-800">{editing ? 'Edit label' : 'Create label'}</h2>
              <button
                onClick={() => setEditorOpen(false)}
                className="p-1.5 text-slate-400 hover:text-slate-700 hover:bg-slate-100 rounded-md transition-colors">
                <X className="w-5 h-5" />
              </button>
            </div>
            <div className="p-6 space-y-5">
              <div className="flex items-center justify-center py-6 bg-slate-50 rounded-lg border border-slate-100">
                <LabelPillReal name={formName.trim() || 'Preview'} color={formColor} />
              </div>
              <div>
                <label className="block text-xs font-semibold text-slate-500 uppercase tracking-wider mb-2">Name</label>
                <input
                  type="text"
                  value={formName}
                  onChange={(e) => setFormName(e.target.value)}
                  placeholder="e.g. Frontend"
                  autoFocus
                  className="w-full px-3 py-2 text-sm bg-slate-50 border border-slate-200 rounded-lg focus:bg-white focus:border-red-500 focus:ring-1 focus:ring-red-500 transition-all" />
              </div>
              {!editing && (
                <div>
                  <label className="block text-xs font-semibold text-slate-500 uppercase tracking-wider mb-2">Board</label>
                  <select
                    value={formBoardId}
                    onChange={(e) => setFormBoardId(e.target.value)}
                    className="w-full px-3 py-2 text-sm bg-slate-50 border border-slate-200 rounded-lg focus:bg-white focus:border-red-500 focus:ring-1 focus:ring-red-500">
                    {boards.map((b) => (
                      <option key={b.id} value={b.id}>{b.title}</option>
                    ))}
                  </select>
                </div>
              )}
              <div>
                <label className="block text-xs font-semibold text-slate-500 uppercase tracking-wider mb-2">Color</label>
                <div className="flex items-center gap-2">
                  {COLOR_PRESETS.map((c) => (
                    <button
                      key={c}
                      onClick={() => setFormColor(c)}
                      className={`w-8 h-8 rounded-full transition-all ${formColor === c ? 'ring-2 ring-offset-2 ring-slate-900' : 'hover:scale-105'}`}
                      style={{ backgroundColor: c }} />
                  ))}
                </div>
              </div>
            </div>
            <div className="px-6 py-4 bg-slate-50 border-t border-slate-100 flex items-center justify-end gap-3">
              <button
                onClick={() => setEditorOpen(false)}
                className="px-4 py-2 text-sm font-medium text-slate-600 hover:text-slate-900 hover:bg-slate-200 rounded-lg transition-colors">
                Cancel
              </button>
              <button
                onClick={handleSave}
                disabled={!formName.trim() || saving || (!editing && !formBoardId)}
                className="px-4 py-2 text-sm font-medium text-white bg-red-600 hover:bg-red-700 disabled:bg-red-300 rounded-lg transition-colors shadow-sm flex items-center gap-2">
                {saving && <Loader2 className="w-4 h-4 animate-spin" />}
                {editing ? 'Save changes' : 'Create label'}
              </button>
            </div>
          </div>
        </div>
      )}

      <ConfirmDialog
        open={!!deleteTarget}
        title="Delete this label?"
        description={
          deleteTarget
            ? `"${deleteTarget.name}" will be removed from all tasks using it. This cannot be undone.`
            : ''
        }
        confirmLabel="Delete label"
        onConfirm={() => {
          if (deleteTarget) handleDelete(deleteTarget);
          setDeleteTarget(null);
        }}
        onCancel={() => setDeleteTarget(null)} />
    </div>
  );
}
