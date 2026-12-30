import React, { useCallback, useEffect, useRef, useState } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import { X, Lock, Globe, Check } from 'lucide-react';
import { createBoard } from '@/lib/api/boards';
import type { BoardResponse, BoardVisibility } from '@/lib/api/types';
import { ApiError } from '@/lib/api/client';
interface CreateBoardModalProps {
  open: boolean;
  onClose: () => void;
  onCreate?: (board: BoardResponse) => void;
}

const visibilityToApi: Record<string, BoardVisibility> = {
  private: 'PRIVATE',
  public: 'PUBLIC',
};
const colors = [
'bg-red-500',
'bg-emerald-500',
'bg-rose-500',
'bg-violet-500',
'bg-amber-500',
'bg-sky-500',
'bg-slate-500',
'bg-orange-500'];

const visibilityOptions = [
{
  id: 'private',
  label: 'Private',
  icon: Lock,
  description: 'Only invited members can access'
},
{
  id: 'public',
  label: 'Public',
  icon: Globe,
  description: 'Anyone with the link can view'
}];

const templates = [
{
  id: 'blank',
  label: 'Blank',
  columns: 0
},
{
  id: 'kanban',
  label: 'Kanban',
  columns: 4
},
{
  id: 'scrum',
  label: 'Scrum',
  columns: 5
},
{
  id: 'roadmap',
  label: 'Roadmap',
  columns: 3
}];

export function CreateBoardModal({
  open,
  onClose,
  onCreate
}: CreateBoardModalProps) {
  const [title, setTitle] = useState('');
  const [visibility, setVisibility] = useState('private');
  const [coverColor, setCoverColor] = useState(colors[0]);
  const [template, setTemplate] = useState('blank');
  const [submitting, setSubmitting] = useState(false);
  // The Ctrl+Enter listener closes over handleSubmit from an older render, so the
  // `submitting` state alone cannot guard re-entry. A ref is always current.
  const submittingRef = useRef(false);
  const [error, setError] = useState<string | null>(null);
  useEffect(() => {
    if (!open) {
      // Reset state when closed
      setTimeout(() => {
        setTitle('');
        setVisibility('private');
        setCoverColor(colors[0]);
        setTemplate('blank');
        submittingRef.current = false;
        setSubmitting(false);
        setError(null);
      }, 200);
    }
  }, [open]);
  const handleSubmit = useCallback(async () => {
    if (!title.trim() || submittingRef.current) return;
    submittingRef.current = true;
    setSubmitting(true);
    setError(null);
    try {
      const board = await createBoard({
        title: title.trim(),
        visibility: visibilityToApi[visibility] ?? 'PRIVATE',
        backgroundType: 'COLOR',
        backgroundValue: coverColor,
      });
      onCreate?.(board);
      onClose();
    } catch (err) {
      setError(err instanceof ApiError ? err.message : 'Failed to create board. Please try again.');
      submittingRef.current = false;
      setSubmitting(false);
    }
  }, [coverColor, onClose, onCreate, title, visibility]);
  useEffect(() => {
    const handleKeyDown = (e: KeyboardEvent) => {
      if (!open) return;
      if (e.key === 'Escape') onClose();
      if ((e.ctrlKey || e.metaKey) && e.key === 'Enter' && title.trim()) {
        handleSubmit();
      }
    };
    document.addEventListener('keydown', handleKeyDown);
    return () => document.removeEventListener('keydown', handleKeyDown);
  }, [handleSubmit, onClose, open, title]);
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
          className="bg-white rounded-xl shadow-2xl w-full max-w-xl overflow-hidden flex flex-col max-h-[90vh]"
          onClick={(e) => e.stopPropagation()}>
          
            {/* Header with cover preview */}
            <div className="relative">
              <div className={`h-20 ${coverColor} transition-colors`} />
              <button
              onClick={onClose}
              className="absolute top-3 right-3 p-1.5 text-white/80 hover:text-white hover:bg-black/20 rounded-md transition-colors backdrop-blur-sm">
              
                <X className="w-5 h-5" />
              </button>
            </div>

            <div className="px-6 py-5 border-b border-slate-100">
              <h2 className="text-lg font-semibold text-slate-900">
                Create board
              </h2>
            </div>

            {/* Body */}
            <div className="p-6 overflow-y-auto flex-1 space-y-6">
              {/* Title */}
              <div>
                <label className="block text-xs font-semibold text-slate-500 uppercase tracking-wider mb-2">
                  Board title
                </label>
                <input
                type="text"
                value={title}
                onChange={(e) => setTitle(e.target.value)}
                placeholder="e.g. Q3 Marketing Campaign"
                autoFocus
                className="w-full px-3 py-2 text-base font-medium text-slate-900 bg-slate-50 border border-slate-200 rounded-lg focus:bg-white focus:border-red-500 focus:ring-1 focus:ring-red-500 transition-all" />
              
              </div>

              {/* Cover color */}
              <div>
                <label className="block text-xs font-semibold text-slate-500 uppercase tracking-wider mb-2">
                  Cover color
                </label>
                <div className="flex flex-wrap gap-2">
                  {colors.map((c) =>
                <button
                  key={c}
                  onClick={() => setCoverColor(c)}
                  className={`w-9 h-9 rounded-lg ${c} transition-all ${coverColor === c ? 'ring-2 ring-offset-2 ring-red-600 scale-105' : 'hover:scale-105'}`} />

                )}
                </div>
              </div>

              {/* Visibility */}
              <div>
                <label className="block text-xs font-semibold text-slate-500 uppercase tracking-wider mb-2">
                  Visibility
                </label>
                <div className="grid grid-cols-2 gap-2">
                  {visibilityOptions.map((opt) => {
                  const Icon = opt.icon;
                  const selected = visibility === opt.id;
                  return (
                    <button
                      key={opt.id}
                      onClick={() => setVisibility(opt.id as any)}
                      className={`p-3 rounded-lg border text-left transition-all ${selected ? 'border-red-500 bg-red-50 ring-1 ring-red-500' : 'border-slate-200 bg-white hover:bg-slate-50'}`}>
                      
                        <Icon
                        className={`w-4 h-4 mb-2 ${selected ? 'text-red-600' : 'text-slate-500'}`} />
                      
                        <div
                        className={`text-sm font-semibold ${selected ? 'text-red-700' : 'text-slate-800'}`}>
                        
                          {opt.label}
                        </div>
                        <div className="text-[11px] text-slate-500 mt-0.5 leading-tight">
                          {opt.description}
                        </div>
                      </button>);

                })}
                </div>
              </div>

              {/* Template */}
              <div>
                <label className="block text-xs font-semibold text-slate-500 uppercase tracking-wider mb-2">
                  Start from a template
                </label>
                <div className="grid grid-cols-4 gap-2">
                  {templates.map((t) => {
                  const selected = template === t.id;
                  return (
                    <button
                      key={t.id}
                      onClick={() => setTemplate(t.id)}
                      className={`relative p-2 rounded-lg border transition-all ${selected ? 'border-red-500 bg-red-50 ring-1 ring-red-500' : 'border-slate-200 bg-white hover:bg-slate-50'}`}>
                      
                        {/* Mini mockup */}
                        <div className="h-12 bg-white border border-slate-200 rounded mb-2 p-1 flex gap-0.5 overflow-hidden">
                          {t.columns === 0 ?
                        <div className="flex-1 bg-slate-100 rounded-sm" /> :

                        Array.from({
                          length: t.columns
                        }).map((_, i) =>
                        <div
                          key={i}
                          className="flex-1 bg-slate-200 rounded-sm flex flex-col gap-0.5 p-0.5">
                          
                                <div className="h-1 bg-slate-300 rounded-full" />
                                <div className="h-1 bg-slate-300 rounded-full" />
                              </div>
                        )
                        }
                        </div>
                        <div
                        className={`text-xs font-medium text-center ${selected ? 'text-red-700' : 'text-slate-700'}`}>
                        
                          {t.label}
                        </div>
                        {selected &&
                      <div className="absolute top-1 right-1 w-4 h-4 bg-red-600 text-white rounded-full flex items-center justify-center">
                            <Check className="w-3 h-3" />
                          </div>
                      }
                      </button>);

                })}
                </div>
              </div>
            </div>

            {/* Footer */}
            <div className="px-6 py-4 bg-slate-50 border-t border-slate-100 flex items-center justify-between">
              <div className="text-xs font-medium">
                {error ? (
                  <span className="text-red-600">{error}</span>
                ) : (
                  <span className="text-slate-400">
                    <kbd className="bg-slate-200 text-slate-600 px-1.5 py-0.5 rounded">⌘</kbd>{' '}
                    +{' '}
                    <kbd className="bg-slate-200 text-slate-600 px-1.5 py-0.5 rounded">Enter</kbd>{' '}
                    to create
                  </span>
                )}
              </div>
              <div className="flex items-center gap-3">
                <button
                onClick={onClose}
                className="px-4 py-2 text-sm font-medium text-slate-600 hover:text-slate-900 hover:bg-slate-200 rounded-lg transition-colors">
                
                  Cancel
                </button>
                <button
                onClick={handleSubmit}
                disabled={!title.trim() || submitting}
                className="px-4 py-2 text-sm font-medium text-white bg-red-600 hover:bg-red-700 disabled:bg-red-300 disabled:cursor-not-allowed rounded-lg transition-colors shadow-sm">
                
                  {submitting ? 'Creating…' : 'Create board'}
                </button>
              </div>
            </div>
          </motion.div>
        </motion.div>
      }
    </AnimatePresence>);

}
