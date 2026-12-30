"use client";

import React, { useCallback, useEffect, useMemo, useState } from 'react';
import { Link, useParams } from '@/lib/navigation';
import { ArrowLeft, Database, Plus, Type, Hash, Calendar, List, Pencil, Trash2, Loader2, X } from 'lucide-react';
import { createCustomField, deleteCustomField, getCustomFields, updateCustomField } from '@/lib/api/customFields';
import type { CustomFieldResponse, CustomFieldType } from '@/lib/api/types';
import { Switch } from '../components/ui/Switch';

const TYPE_META: Record<CustomFieldType, { icon: React.ComponentType<{ className?: string }>; label: string; desc: string; color: string; bg: string }> = {
  TEXT: { icon: Type, label: 'Text', desc: 'Freeform text', color: 'text-blue-600', bg: 'bg-blue-50' },
  NUMBER: { icon: Hash, label: 'Number', desc: 'Numeric value', color: 'text-emerald-600', bg: 'bg-emerald-50' },
  DATE: { icon: Calendar, label: 'Date', desc: 'A calendar date', color: 'text-amber-600', bg: 'bg-amber-50' },
  DROPDOWN: { icon: List, label: 'Dropdown', desc: 'Pick from options', color: 'text-violet-600', bg: 'bg-violet-50' },
};
const TYPE_ORDER: CustomFieldType[] = ['TEXT', 'NUMBER', 'DATE', 'DROPDOWN'];

type FormState = { name: string; type: CustomFieldType; optionsText: string; showOnCard: boolean };
const EMPTY_FORM: FormState = { name: '', type: 'TEXT', optionsText: '', showOnCard: false };

export function CustomFieldsManager({ embedded = false }: { embedded?: boolean } = {}) {
  const params = useParams();
  const boardId = Array.isArray(params.id) ? params.id[0] : params.id;
  const [fields, setFields] = useState<CustomFieldResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const [formOpen, setFormOpen] = useState(false);
  const [editing, setEditing] = useState<CustomFieldResponse | null>(null);
  const [form, setForm] = useState<FormState>(EMPTY_FORM);
  const [saving, setSaving] = useState(false);

  const load = useCallback(() => {
    if (!boardId) return;
    setLoading(true);
    getCustomFields(boardId)
      .then((data) => {
        setFields(data);
        setError(null);
      })
      .catch((err: Error) => setError(err.message))
      .finally(() => setLoading(false));
  }, [boardId]);

  useEffect(() => {
    load();
  }, [load]);

  const shownCount = useMemo(() => fields.filter((f) => f.showOnCard).length, [fields]);

  const openCreate = () => {
    setEditing(null);
    setForm(EMPTY_FORM);
    setFormOpen(true);
  };
  const openEdit = (field: CustomFieldResponse) => {
    setEditing(field);
    setForm({ name: field.name, type: field.type, optionsText: (field.options ?? []).join('\n'), showOnCard: field.showOnCard });
    setFormOpen(true);
  };

  const submit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!boardId || !form.name.trim()) return;
    setSaving(true);
    setError(null);
    const options = form.type === 'DROPDOWN' ? form.optionsText.split('\n').map((o) => o.trim()).filter(Boolean) : [];
    try {
      if (editing) {
        await updateCustomField(editing.id, { name: form.name.trim(), type: form.type, options, showOnCard: form.showOnCard });
      } else {
        await createCustomField({ boardId, name: form.name.trim(), type: form.type, options, showOnCard: form.showOnCard });
      }
      setFormOpen(false);
      load();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to save field.');
    } finally {
      setSaving(false);
    }
  };

  const toggleShowOnCard = async (field: CustomFieldResponse) => {
    setFields((prev) => prev.map((f) => (f.id === field.id ? { ...f, showOnCard: !f.showOnCard } : f)));
    try {
      await updateCustomField(field.id, { showOnCard: !field.showOnCard });
    } catch {
      load();
    }
  };

  const remove = async (field: CustomFieldResponse) => {
    setFields((prev) => prev.filter((f) => f.id !== field.id));
    try {
      await deleteCustomField(field.id);
    } catch {
      load();
    }
  };

  const optionPreview = useMemo(
    () => form.optionsText.split('\n').map((o) => o.trim()).filter(Boolean),
    [form.optionsText],
  );

  return (
    <div className="max-w-4xl mx-auto p-8">
      <div className="flex items-start justify-between gap-4 mb-8 flex-wrap">
        <div>
          {!embedded && (
            <Link
              to={`/boards/${boardId}`}
              className="inline-flex items-center gap-2 text-sm font-medium text-slate-500 hover:text-slate-900 transition-colors mb-4">
              <ArrowLeft className="w-4 h-4" /> Back to board
            </Link>
          )}
          <h1 className="text-2xl font-bold text-slate-900 flex items-center gap-2.5">
            <span className="w-9 h-9 rounded-lg bg-indigo-50 flex items-center justify-center">
              <Database className="w-5 h-5 text-indigo-500" />
            </span>
            Custom fields
          </h1>
          <p className="text-slate-500 mt-1.5 text-sm">
            {fields.length === 0
              ? 'Add structured data to your tasks with custom fields.'
              : `${fields.length} ${fields.length === 1 ? 'field' : 'fields'} · ${shownCount} shown on cards`}
          </p>
        </div>
        <button
          onClick={openCreate}
          className="bg-red-600 hover:bg-red-700 text-white px-4 py-2 rounded-lg text-sm font-medium shadow-sm transition-colors flex items-center gap-2">
          <Plus className="w-4 h-4" /> New field
        </button>
      </div>

      {error && <p className="mb-4 rounded-lg bg-rose-50 border border-rose-200 px-3 py-2 text-sm font-medium text-rose-700">{error}</p>}

      {/* Create / edit form */}
      {formOpen && (
        <form onSubmit={submit} className="bg-white border border-slate-200 rounded-xl shadow-sm p-6 mb-6">
          <div className="flex items-center justify-between mb-5">
            <h2 className="text-sm font-semibold text-slate-900">{editing ? 'Edit field' : 'New field'}</h2>
            <button type="button" onClick={() => setFormOpen(false)} className="p-1 text-slate-400 hover:text-slate-700 rounded">
              <X className="w-4 h-4" />
            </button>
          </div>

          <label className="block text-xs font-semibold text-slate-600 uppercase tracking-wider mb-1.5">Field name</label>
          <input
            autoFocus
            value={form.name}
            onChange={(e) => setForm((f) => ({ ...f, name: e.target.value }))}
            placeholder="e.g. Story points"
            className="w-full px-3 py-2 border border-slate-300 rounded-lg text-sm focus:outline-none focus:ring-1 focus:ring-red-500 focus:border-red-500 mb-5"
          />

          <label className="block text-xs font-semibold text-slate-600 uppercase tracking-wider mb-2">Type</label>
          <div className="grid grid-cols-2 sm:grid-cols-4 gap-2 mb-5">
            {TYPE_ORDER.map((key) => {
              const meta = TYPE_META[key];
              const selected = form.type === key;
              return (
                <button
                  type="button"
                  key={key}
                  onClick={() => setForm((f) => ({ ...f, type: key }))}
                  className={`p-3 rounded-lg border text-center transition-colors ${
                    selected ? 'border-red-400 bg-red-50/40 ring-1 ring-red-200' : 'border-slate-200 hover:border-slate-300'
                  }`}>
                  <span className={`w-8 h-8 rounded-lg ${meta.bg} flex items-center justify-center mx-auto mb-1.5`}>
                    <meta.icon className={`w-4 h-4 ${meta.color}`} />
                  </span>
                  <div className={`text-xs font-semibold ${selected ? 'text-red-700' : 'text-slate-700'}`}>{meta.label}</div>
                </button>
              );
            })}
          </div>

          {form.type === 'DROPDOWN' && (
            <div className="mb-5">
              <label className="block text-xs font-semibold text-slate-600 uppercase tracking-wider mb-1.5">Options (one per line)</label>
              <textarea
                value={form.optionsText}
                onChange={(e) => setForm((f) => ({ ...f, optionsText: e.target.value }))}
                rows={4}
                placeholder={'Development\nStaging\nProduction'}
                className="w-full px-3 py-2 border border-slate-300 rounded-lg text-sm font-mono focus:outline-none focus:ring-1 focus:ring-red-500 focus:border-red-500"
              />
              {optionPreview.length > 0 && (
                <div className="flex flex-wrap gap-1.5 mt-2">
                  {optionPreview.map((o, i) => (
                    <span key={`${o}-${i}`} className="inline-flex items-center px-2 py-0.5 rounded-full text-xs font-medium bg-violet-50 text-violet-700 border border-violet-100">
                      {o}
                    </span>
                  ))}
                </div>
              )}
            </div>
          )}

          <div className="flex items-center justify-between rounded-lg border border-slate-100 bg-slate-50 px-3 py-2.5">
            <div>
              <div className="text-sm font-medium text-slate-800">Show on card front</div>
              <div className="text-xs text-slate-500">Display this field on the task card without opening it</div>
            </div>
            <Switch checked={form.showOnCard} onChange={() => setForm((f) => ({ ...f, showOnCard: !f.showOnCard }))} label="Show on card front" />
          </div>

          <div className="flex justify-end gap-3 mt-6">
            <button
              type="button"
              onClick={() => setFormOpen(false)}
              className="px-4 py-2 rounded-lg text-sm font-medium border border-slate-300 text-slate-700 hover:bg-slate-50">
              Cancel
            </button>
            <button
              type="submit"
              disabled={saving || !form.name.trim()}
              className="inline-flex items-center gap-2 px-4 py-2 rounded-lg text-sm font-medium text-white bg-red-600 hover:bg-red-700 disabled:bg-red-300">
              {saving && <Loader2 className="w-4 h-4 animate-spin" />}
              {editing ? 'Save changes' : 'Create field'}
            </button>
          </div>
        </form>
      )}

      {/* Field list */}
      {loading ? (
        <div className="p-12 flex justify-center text-slate-400">
          <Loader2 className="w-6 h-6 animate-spin" />
        </div>
      ) : fields.length === 0 ? (
        <div className="bg-white border border-dashed border-slate-300 rounded-xl p-12 text-center">
          <div className="w-12 h-12 rounded-full bg-indigo-50 flex items-center justify-center mx-auto mb-3">
            <Database className="w-6 h-6 text-indigo-500" />
          </div>
          <h3 className="text-sm font-semibold text-slate-800">No custom fields yet</h3>
          <p className="text-sm text-slate-500 mt-1 mb-4">Create fields like Story points, Sprint, or Environment to enrich your tasks.</p>
          <button onClick={openCreate} className="inline-flex items-center gap-1.5 text-sm font-medium text-red-600 hover:text-red-700">
            <Plus className="w-4 h-4" /> New field
          </button>
        </div>
      ) : (
        <div className="space-y-2">
          {fields.map((field) => {
            const meta = TYPE_META[field.type] ?? TYPE_META.TEXT;
            return (
              <div
                key={field.id}
                className="bg-white border border-slate-200 rounded-xl shadow-sm p-4 flex items-center gap-4 hover:border-slate-300 transition-colors group">
                <span className={`w-10 h-10 rounded-lg ${meta.bg} flex items-center justify-center flex-shrink-0`}>
                  <meta.icon className={`w-5 h-5 ${meta.color}`} />
                </span>
                <div className="flex-1 min-w-0">
                  <div className="flex items-center gap-2 flex-wrap">
                    <span className="font-semibold text-slate-900">{field.name}</span>
                    <span className="inline-flex items-center px-2 py-0.5 rounded-full text-[11px] font-medium bg-slate-100 text-slate-600">
                      {meta.label}
                    </span>
                  </div>
                  {field.type === 'DROPDOWN' && field.options && field.options.length > 0 && (
                    <div className="flex flex-wrap gap-1 mt-1.5">
                      {field.options.slice(0, 5).map((o, i) => (
                        <span key={`${o}-${i}`} className="inline-flex items-center px-1.5 py-0.5 rounded text-[11px] text-violet-700 bg-violet-50 border border-violet-100">
                          {o}
                        </span>
                      ))}
                      {field.options.length > 5 && <span className="text-[11px] text-slate-400">+{field.options.length - 5}</span>}
                    </div>
                  )}
                </div>

                <label className="flex items-center gap-2 cursor-pointer flex-shrink-0" title="Show on card front">
                  <span className="text-xs text-slate-500 hidden sm:inline">On card</span>
                  <Switch checked={field.showOnCard} onChange={() => toggleShowOnCard(field)} label="Show on card front" />
                </label>

                <div className="flex items-center gap-1 flex-shrink-0 opacity-0 group-hover:opacity-100 transition-opacity">
                  <button
                    onClick={() => openEdit(field)}
                    title="Edit field"
                    className="p-1.5 text-slate-400 hover:text-slate-700 hover:bg-slate-100 rounded-md transition-colors">
                    <Pencil className="w-4 h-4" />
                  </button>
                  <button
                    onClick={() => remove(field)}
                    title="Delete field"
                    className="p-1.5 text-slate-400 hover:text-rose-600 hover:bg-rose-50 rounded-md transition-colors">
                    <Trash2 className="w-4 h-4" />
                  </button>
                </div>
              </div>
            );
          })}
        </div>
      )}
    </div>
  );
}
