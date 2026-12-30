import React, { useCallback, useEffect, useState } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import { X, Trash2 } from 'lucide-react';
import { Label } from '@/types/board';
import { LabelPill } from './ui/LabelPill';
interface LabelEditorModalProps {
  open: boolean;
  label?: Label | null; // null/undefined = create mode
  onClose: () => void;
  onSave?: (label: Label) => void;
  onDelete?: (label: Label) => void;
}
const colorOptions: Label['color'][] = [
'emerald',
'sky',
'amber',
'rose',
'violet',
'slate'];

export function LabelEditorModal({
  open,
  label,
  onClose,
  onSave,
  onDelete
}: LabelEditorModalProps) {
  const [name, setName] = useState('');
  const [color, setColor] = useState<Label['color']>('sky');
  const isEdit = !!label;
  useEffect(() => {
    if (open) {
      setName(label?.name ?? '');
      setColor(label?.color ?? 'sky');
    }
  }, [open, label]);
  const handleSave = useCallback(() => {
    if (!name.trim()) return;
    onSave?.({
      id: label?.id ?? `l-${Date.now()}`,
      name: name.trim(),
      color
    });
    onClose();
  }, [color, label, name, onClose, onSave]);
  useEffect(() => {
    const handleKeyDown = (e: KeyboardEvent) => {
      if (!open) return;
      if (e.key === 'Escape') onClose();
      if ((e.ctrlKey || e.metaKey) && e.key === 'Enter' && name.trim()) {
        handleSave();
      }
    };
    document.addEventListener('keydown', handleKeyDown);
    return () => document.removeEventListener('keydown', handleKeyDown);
  }, [handleSave, name, onClose, open]);
  const previewLabel: Label = {
    id: 'preview',
    name: name.trim() || 'Preview',
    color
  };
  return (
    <AnimatePresence>
      {open &&
      <motion.div
        initial={{
          opacity: 0
        }}
        animate={{
          opacity: 1
        }}
        exit={{
          opacity: 0
        }}
        transition={{
          duration: 0.15
        }}
        className="fixed inset-0 bg-slate-900/20 backdrop-blur-sm z-50 flex items-center justify-center p-4"
        onClick={onClose}>
        
          <motion.div
          initial={{
            opacity: 0,
            scale: 0.95,
            y: 10
          }}
          animate={{
            opacity: 1,
            scale: 1,
            y: 0
          }}
          exit={{
            opacity: 0,
            scale: 0.95,
            y: 10
          }}
          transition={{
            type: 'spring',
            damping: 25,
            stiffness: 300
          }}
          className="bg-white rounded-xl shadow-2xl w-full max-w-md overflow-hidden flex flex-col"
          onClick={(e) => e.stopPropagation()}>
          
            <div className="flex items-center justify-between px-6 py-4 border-b border-slate-100">
              <h2 className="text-lg font-semibold text-slate-800">
                {isEdit ? 'Edit label' : 'Create label'}
              </h2>
              <button
              onClick={onClose}
              className="p-1.5 text-slate-400 hover:text-slate-700 hover:bg-slate-100 rounded-md transition-colors">
              
                <X className="w-5 h-5" />
              </button>
            </div>

            <div className="p-6 space-y-5">
              {/* Preview */}
              <div className="flex items-center justify-center py-6 bg-slate-50 rounded-lg border border-slate-100">
                <LabelPill label={previewLabel} size="md" />
              </div>

              {/* Name */}
              <div>
                <label className="block text-xs font-semibold text-slate-500 uppercase tracking-wider mb-2">
                  Name
                </label>
                <input
                type="text"
                value={name}
                onChange={(e) => setName(e.target.value)}
                placeholder="e.g. Frontend"
                autoFocus
                className="w-full px-3 py-2 text-sm bg-slate-50 border border-slate-200 rounded-lg focus:bg-white focus:border-red-500 focus:ring-1 focus:ring-red-500 transition-all" />
              
              </div>

              {/* Color */}
              <div>
                <label className="block text-xs font-semibold text-slate-500 uppercase tracking-wider mb-2">
                  Color
                </label>
                <div className="grid grid-cols-3 gap-2">
                  {colorOptions.map((c) => {
                  const swatch: Label = {
                    id: c,
                    name: name.trim() || 'Preview',
                    color: c
                  };
                  return (
                    <button
                      key={c}
                      onClick={() => setColor(c)}
                      className={`p-2 rounded-md flex items-center justify-center transition-all ${color === c ? 'ring-2 ring-offset-2 ring-slate-900' : 'hover:scale-[1.02]'}`}>
                      
                        <LabelPill label={swatch} size="md" />
                      </button>);

                })}
                </div>
              </div>
            </div>

            <div className="px-6 py-4 bg-slate-50 border-t border-slate-100 flex items-center justify-between">
              <div>
                {isEdit && label && onDelete &&
              <button
                onClick={() => {
                  onDelete(label);
                  onClose();
                }}
                className="flex items-center gap-1.5 text-sm font-medium text-rose-600 hover:text-rose-700 transition-colors">
                
                    <Trash2 className="w-4 h-4" />
                    Delete label
                  </button>
              }
              </div>
              <div className="flex items-center gap-3">
                <button
                onClick={onClose}
                className="px-4 py-2 text-sm font-medium text-slate-600 hover:text-slate-900 hover:bg-slate-200 rounded-lg transition-colors">
                
                  Cancel
                </button>
                <button
                onClick={handleSave}
                disabled={!name.trim()}
                className="px-4 py-2 text-sm font-medium text-white bg-red-600 hover:bg-red-700 disabled:bg-red-300 disabled:cursor-not-allowed rounded-lg transition-colors shadow-sm">
                
                  {isEdit ? 'Save changes' : 'Create label'}
                </button>
              </div>
            </div>
          </motion.div>
        </motion.div>
      }
    </AnimatePresence>);

}
