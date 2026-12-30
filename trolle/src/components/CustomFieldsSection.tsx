"use client";

import React, { useCallback, useEffect, useState } from 'react';
import { Database } from 'lucide-react';
import { getTaskCustomFields, setTaskCustomField } from '@/lib/api/customFields';
import type { TaskCustomFieldValueResponse } from '@/lib/api/types';

type Props = {
  taskId: string;
};

/**
 * Renders the board's custom fields for a task and lets the user edit each value
 * (text / number / date / dropdown). Self-contained: loads and saves its own data.
 * Renders nothing when the board has no custom fields.
 */
export function CustomFieldsSection({ taskId }: Props) {
  const [fields, setFields] = useState<TaskCustomFieldValueResponse[]>([]);
  const [saving, setSaving] = useState<string | null>(null);

  const load = useCallback(() => {
    if (!taskId) return;
    getTaskCustomFields(taskId)
      .then(setFields)
      .catch(() => setFields([]));
  }, [taskId]);

  useEffect(() => { load(); }, [load]);

  const setLocal = (fieldId: string, value: string) =>
    setFields((prev) => prev.map((f) => f.fieldId === fieldId ? { ...f, value } : f));

  const save = async (fieldId: string, value: string) => {
    setSaving(fieldId);
    try {
      await setTaskCustomField(taskId, fieldId, value.trim() ? value : null);
    } catch {
      load();
    } finally {
      setSaving(null);
    }
  };

  if (fields.length === 0) {
    return null;
  }

  const inputClass =
    'w-full px-3 py-2 border border-slate-300 rounded-md text-sm focus:ring-red-500 focus:border-red-500 disabled:opacity-60';

  return (
    <div className="mt-8">
      <div className="flex items-center gap-2 mb-4">
        <Database className="w-5 h-5 text-slate-700" />
        <h3 className="text-base font-semibold text-slate-900">Custom Fields</h3>
      </div>
      <div className="grid grid-cols-2 gap-4">
        {fields.map((field) => {
          const value = field.value ?? '';
          const disabled = saving === field.fieldId;
          return (
            <div key={field.fieldId}>
              <label className="block text-xs font-medium text-slate-600 mb-1">{field.name}</label>
              {field.type === 'DROPDOWN' ?
              <select
                value={value}
                disabled={disabled}
                onChange={(e) => { setLocal(field.fieldId, e.target.value); save(field.fieldId, e.target.value); }}
                className={`${inputClass} bg-white`}>
                <option value="">—</option>
                {field.options.map((opt) =>
                <option key={opt} value={opt}>{opt}</option>
                )}
              </select> :
              <input
                type={field.type === 'NUMBER' ? 'number' : field.type === 'DATE' ? 'date' : 'text'}
                value={value}
                disabled={disabled}
                onChange={(e) => setLocal(field.fieldId, e.target.value)}
                onBlur={(e) => save(field.fieldId, e.target.value)}
                className={inputClass} />
              }
            </div>);
        })}
      </div>
    </div>);
}
