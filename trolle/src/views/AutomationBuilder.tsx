"use client";

import React, { useCallback, useEffect, useMemo, useState } from 'react';
import { Link, useParams } from '@/lib/navigation';
import {
  ArrowLeft,
  Zap,
  Plus,
  ArrowRight,
  CheckCircle2,
  PlusCircle,
  UserPlus,
  ListChecks,
  Trash2,
  Loader2,
  Sparkles,
  X,
} from 'lucide-react';
import {
  createAutomationRule,
  deleteAutomationRule,
  getAutomationRules,
  updateAutomationRule,
} from '@/lib/api/automations';
import type { AutomationActionType, AutomationRuleResponse, AutomationTriggerType } from '@/lib/api/types';
import { Switch } from '../components/ui/Switch';

type Meta = { label: string; desc: string; icon: React.ComponentType<{ className?: string }> };

const TRIGGERS: Record<AutomationTriggerType, Meta> = {
  TASK_CREATED: { label: 'Task is created', desc: 'When a new task is added to this board', icon: PlusCircle },
  TASK_MOVED_TO_DONE: { label: 'Task moved to Done', desc: 'When a task enters a Done column', icon: CheckCircle2 },
};

const ACTIONS: Record<AutomationActionType, Meta> = {
  ASSIGN_TO_CREATOR: { label: 'Assign to creator', desc: 'Sets the assignee to whoever created the task', icon: UserPlus },
  COMPLETE_CHECKLIST: { label: 'Complete checklist', desc: 'Marks every checklist item as done', icon: ListChecks },
};

const ACTION_FOR_TRIGGER: Record<AutomationTriggerType, AutomationActionType> = {
  TASK_CREATED: 'ASSIGN_TO_CREATOR',
  TASK_MOVED_TO_DONE: 'COMPLETE_CHECKLIST',
};

const TEMPLATES: { name: string; trigger: AutomationTriggerType }[] = [
  { name: 'Auto-assign to creator', trigger: 'TASK_CREATED' },
  { name: 'Complete checklist when Done', trigger: 'TASK_MOVED_TO_DONE' },
];

export function AutomationBuilder({ embedded = false }: { embedded?: boolean } = {}) {
  const params = useParams();
  const boardId = Array.isArray(params.id) ? params.id[0] : params.id;
  const [rules, setRules] = useState<AutomationRuleResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const [formOpen, setFormOpen] = useState(false);
  const [name, setName] = useState('');
  const [trigger, setTrigger] = useState<AutomationTriggerType>('TASK_CREATED');
  const [saving, setSaving] = useState(false);

  const load = useCallback(() => {
    if (!boardId) return;
    setLoading(true);
    getAutomationRules(boardId)
      .then((data) => {
        setRules(data);
        setError(null);
      })
      .catch((err: Error) => setError(err.message))
      .finally(() => setLoading(false));
  }, [boardId]);

  useEffect(() => {
    load();
  }, [load]);

  const activeCount = useMemo(() => rules.filter((r) => r.active).length, [rules]);

  const openForm = (presetName = '', presetTrigger: AutomationTriggerType = 'TASK_CREATED') => {
    setName(presetName);
    setTrigger(presetTrigger);
    setFormOpen(true);
  };

  const submit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!boardId || !name.trim()) return;
    setSaving(true);
    setError(null);
    try {
      await createAutomationRule({
        boardId,
        name: name.trim(),
        triggerType: trigger,
        actionType: ACTION_FOR_TRIGGER[trigger],
        active: true,
      });
      setFormOpen(false);
      setName('');
      load();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to create rule.');
    } finally {
      setSaving(false);
    }
  };

  const toggleActive = async (rule: AutomationRuleResponse) => {
    setRules((prev) => prev.map((r) => (r.id === rule.id ? { ...r, active: !r.active } : r)));
    try {
      await updateAutomationRule(rule.id, { active: !rule.active });
    } catch {
      load();
    }
  };

  const remove = async (rule: AutomationRuleResponse) => {
    setRules((prev) => prev.filter((r) => r.id !== rule.id));
    try {
      await deleteAutomationRule(rule.id);
    } catch {
      load();
    }
  };

  const previewAction = ACTIONS[ACTION_FOR_TRIGGER[trigger]];

  return (
    <div className="max-w-5xl mx-auto p-8">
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
            <span className="w-9 h-9 rounded-lg bg-amber-50 flex items-center justify-center">
              <Zap className="w-5 h-5 text-amber-500" />
            </span>
            Automations
          </h1>
          <p className="text-slate-500 mt-1.5 text-sm">
            {rules.length === 0
              ? 'Create rules that run automatically on your board.'
              : `${rules.length} ${rules.length === 1 ? 'rule' : 'rules'} · ${activeCount} active`}
          </p>
        </div>
        <button
          onClick={() => openForm()}
          className="bg-red-600 hover:bg-red-700 text-white px-4 py-2 rounded-lg text-sm font-medium shadow-sm transition-colors flex items-center gap-2">
          <Plus className="w-4 h-4" /> New rule
        </button>
      </div>

      {error && <p className="mb-4 rounded-lg bg-rose-50 border border-rose-200 px-3 py-2 text-sm font-medium text-rose-700">{error}</p>}

      {/* Create form */}
      {formOpen && (
        <form onSubmit={submit} className="bg-white border border-slate-200 rounded-xl shadow-sm p-6 mb-6">
          <div className="flex items-center justify-between mb-5">
            <h2 className="text-sm font-semibold text-slate-900">New automation</h2>
            <button type="button" onClick={() => setFormOpen(false)} className="p-1 text-slate-400 hover:text-slate-700 rounded">
              <X className="w-4 h-4" />
            </button>
          </div>

          <label className="block text-xs font-semibold text-slate-600 uppercase tracking-wider mb-1.5">Rule name</label>
          <input
            autoFocus
            value={name}
            onChange={(e) => setName(e.target.value)}
            placeholder="e.g. Auto-assign to creator"
            className="w-full px-3 py-2 border border-slate-300 rounded-lg text-sm focus:outline-none focus:ring-1 focus:ring-red-500 focus:border-red-500 mb-5"
          />

          <label className="block text-xs font-semibold text-slate-600 uppercase tracking-wider mb-2">When…</label>
          <div className="grid sm:grid-cols-2 gap-3 mb-5">
            {(Object.keys(TRIGGERS) as AutomationTriggerType[]).map((key) => {
              const t = TRIGGERS[key];
              const selected = trigger === key;
              return (
                <button
                  type="button"
                  key={key}
                  onClick={() => setTrigger(key)}
                  className={`text-left p-3 rounded-lg border transition-colors ${
                    selected ? 'border-red-400 bg-red-50/40 ring-1 ring-red-200' : 'border-slate-200 hover:border-slate-300'
                  }`}>
                  <div className="flex items-center gap-2 mb-1">
                    <t.icon className={`w-4 h-4 ${selected ? 'text-red-600' : 'text-slate-500'}`} />
                    <span className={`text-sm font-semibold ${selected ? 'text-red-700' : 'text-slate-800'}`}>{t.label}</span>
                  </div>
                  <p className="text-xs text-slate-500 leading-snug">{t.desc}</p>
                </button>
              );
            })}
          </div>

          <label className="block text-xs font-semibold text-slate-600 uppercase tracking-wider mb-2">Then automatically…</label>
          <div className="flex items-center gap-3 rounded-lg border border-slate-100 bg-slate-50 p-3">
            <span className="w-8 h-8 rounded-lg bg-white border border-slate-200 flex items-center justify-center flex-shrink-0">
              <previewAction.icon className="w-4 h-4 text-violet-600" />
            </span>
            <div>
              <div className="text-sm font-semibold text-slate-800">{previewAction.label}</div>
              <div className="text-xs text-slate-500">{previewAction.desc}</div>
            </div>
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
              disabled={saving || !name.trim()}
              className="inline-flex items-center gap-2 px-4 py-2 rounded-lg text-sm font-medium text-white bg-red-600 hover:bg-red-700 disabled:bg-red-300">
              {saving && <Loader2 className="w-4 h-4 animate-spin" />}
              Create rule
            </button>
          </div>
        </form>
      )}

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Rules */}
        <div className="lg:col-span-2 space-y-3">
          {loading ? (
            <div className="p-12 flex justify-center text-slate-400">
              <Loader2 className="w-6 h-6 animate-spin" />
            </div>
          ) : rules.length === 0 ? (
            <div className="bg-white border border-dashed border-slate-300 rounded-xl p-12 text-center">
              <div className="w-12 h-12 rounded-full bg-amber-50 flex items-center justify-center mx-auto mb-3">
                <Sparkles className="w-6 h-6 text-amber-500" />
              </div>
              <h3 className="text-sm font-semibold text-slate-800">No automations yet</h3>
              <p className="text-sm text-slate-500 mt-1 mb-4">Create a rule or start from a template on the right.</p>
              <button
                onClick={() => openForm()}
                className="inline-flex items-center gap-1.5 text-sm font-medium text-red-600 hover:text-red-700">
                <Plus className="w-4 h-4" /> New rule
              </button>
            </div>
          ) : (
            rules.map((rule) => {
              const t = TRIGGERS[rule.triggerType];
              const a = ACTIONS[rule.actionType];
              return (
                <div
                  key={rule.id}
                  className={`bg-white border rounded-xl shadow-sm p-4 transition-colors group ${
                    rule.active ? 'border-slate-200' : 'border-slate-200 opacity-70'
                  }`}>
                  <div className="flex items-center justify-between mb-3">
                    <div className="flex items-center gap-2.5 min-w-0">
                      <div
                        className={`w-9 h-9 rounded-lg flex items-center justify-center flex-shrink-0 ${
                          rule.active ? 'bg-amber-100 text-amber-600' : 'bg-slate-100 text-slate-400'
                        }`}>
                        <Zap className="w-5 h-5" />
                      </div>
                      <div className="min-w-0">
                        <h3 className="text-sm font-semibold text-slate-900 truncate">{rule.name}</h3>
                        <span className={`text-xs font-medium ${rule.active ? 'text-emerald-600' : 'text-slate-400'}`}>
                          {rule.active ? 'Active' : 'Paused'}
                        </span>
                      </div>
                    </div>
                    <div className="flex items-center gap-2 flex-shrink-0">
                      <Switch checked={rule.active} onChange={() => toggleActive(rule)} label={rule.active ? 'Pause rule' : 'Activate rule'} />
                      <button
                        onClick={() => remove(rule)}
                        title="Delete rule"
                        className="p-1.5 text-slate-400 hover:text-rose-600 hover:bg-rose-50 rounded-md transition-colors opacity-0 group-hover:opacity-100">
                        <Trash2 className="w-4 h-4" />
                      </button>
                    </div>
                  </div>

                  {/* IF → THEN */}
                  <div className="flex items-stretch gap-2 text-sm">
                    <Step badge="IF" icon={t?.icon ?? PlusCircle} tone="slate" title={t?.label ?? rule.triggerType} />
                    <div className="flex items-center text-slate-300">
                      <ArrowRight className="w-4 h-4" />
                    </div>
                    <Step badge="THEN" icon={a?.icon ?? UserPlus} tone="violet" title={a?.label ?? rule.actionType} />
                  </div>
                </div>
              );
            })
          )}
        </div>

        {/* Templates + help */}
        <div className="space-y-4">
          <div className="bg-white border border-slate-200 rounded-xl shadow-sm p-5">
            <h3 className="text-xs font-bold text-slate-500 uppercase tracking-wider mb-3">Templates</h3>
            <div className="space-y-2.5">
              {TEMPLATES.map((template) => {
                const added = rules.some((r) => r.triggerType === template.trigger);
                const t = TRIGGERS[template.trigger];
                return (
                  <button
                    key={template.trigger}
                    onClick={() => !added && openForm(template.name, template.trigger)}
                    disabled={added}
                    className={`w-full text-left p-3 rounded-lg border transition-colors flex items-start gap-2.5 ${
                      added ? 'border-slate-100 bg-slate-50 cursor-default' : 'border-slate-200 hover:border-red-300 hover:bg-red-50/30'
                    }`}>
                    <t.icon className={`w-4 h-4 mt-0.5 flex-shrink-0 ${added ? 'text-slate-400' : 'text-amber-500'}`} />
                    <div className="min-w-0 flex-1">
                      <div className="text-sm font-medium text-slate-800">{template.name}</div>
                      <div className="text-xs text-slate-500">{t.desc}</div>
                    </div>
                    {added ? (
                      <span className="text-[10px] font-semibold text-emerald-600 bg-emerald-50 px-1.5 py-0.5 rounded flex-shrink-0">Added</span>
                    ) : (
                      <Plus className="w-4 h-4 text-slate-300 flex-shrink-0" />
                    )}
                  </button>
                );
              })}
            </div>
          </div>

          <div className="bg-slate-50 border border-slate-200 rounded-xl p-5">
            <h3 className="text-sm font-bold text-slate-900 mb-1.5 flex items-center gap-1.5">
              <Zap className="w-4 h-4 text-amber-500" /> How it works
            </h3>
            <p className="text-xs text-slate-500 leading-relaxed">
              Active rules run automatically on the server the moment their trigger happens — no manual steps. Pause a rule to stop it
              without deleting it.
            </p>
          </div>
        </div>
      </div>
    </div>
  );
}

function Step({
  badge,
  icon: Icon,
  tone,
  title,
}: {
  badge: string;
  icon: React.ComponentType<{ className?: string }>;
  tone: 'slate' | 'violet';
  title: string;
}) {
  const toneCls = tone === 'violet' ? 'text-violet-600 bg-violet-50' : 'text-slate-600 bg-slate-100';
  return (
    <div className="flex-1 min-w-0 rounded-lg border border-slate-100 bg-slate-50/60 p-2.5">
      <div className="flex items-center gap-1.5 mb-1">
        <span className={`text-[10px] font-bold uppercase tracking-wider px-1.5 py-0.5 rounded ${toneCls}`}>{badge}</span>
        <Icon className="w-3.5 h-3.5 text-slate-400" />
      </div>
      <div className="text-xs font-medium text-slate-700 leading-snug">{title}</div>
    </div>
  );
}

