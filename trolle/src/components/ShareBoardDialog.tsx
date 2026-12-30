import React, { useEffect, useState } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import {
  X,
  Lock,
  Users,
  Globe,
  Copy,
  Check,
  Code2,
  ChevronDown } from
'lucide-react';
import { Link } from '@/lib/navigation';
import { getBoard, updateBoard } from '@/lib/api/boards';
import type { BoardVisibility } from '@/lib/api/types';
interface ShareBoardDialogProps {
  open: boolean;
  onClose: () => void;
  boardId?: string;
}
// Ids must match the backend BoardVisibility enum.
const visibilityOptions = [
{
  id: 'PRIVATE',
  label: 'Private',
  icon: Lock,
  description: 'Only invited members can access this board'
},
{
  id: 'LINK',
  label: 'Link',
  icon: Users,
  description: 'Anyone with the board code or link can join'
},
{
  id: 'PUBLIC',
  label: 'Public',
  icon: Globe,
  description: 'Anyone with the link can view this board'
}] as
const;

export function ShareBoardDialog({ open, onClose, boardId }: ShareBoardDialogProps) {
  const [visibility, setVisibility] = useState<BoardVisibility>('PRIVATE');
  const [savingVisibility, setSavingVisibility] = useState(false);
  const [visibilityError, setVisibilityError] = useState<string | null>(null);
  const [copiedLink, setCopiedLink] = useState(false);
  const [copiedEmbed, setCopiedEmbed] = useState(false);
  const [embedExpanded, setEmbedExpanded] = useState(false);
  const [origin, setOrigin] = useState('');
  useEffect(() => {
    setOrigin(window.location.origin);
  }, []);

  // Load the board's real visibility instead of assuming one.
  useEffect(() => {
    if (!open || !boardId) return;
    let cancelled = false;
    getBoard(boardId).
      then((board) => {
        if (!cancelled) setVisibility(board.visibility);
      }).
      catch(() => {});
    return () => {
      cancelled = true;
    };
  }, [open, boardId]);

  const handleChangeVisibility = async (next: BoardVisibility) => {
    if (!boardId || savingVisibility || next === visibility) return;
    const previous = visibility;
    setVisibility(next); // optimistic
    setSavingVisibility(true);
    setVisibilityError(null);
    try {
      await updateBoard(boardId, { visibility: next });
    } catch (err) {
      setVisibility(previous);
      setVisibilityError(err instanceof Error ? err.message : 'Unable to change visibility.');
    } finally {
      setSavingVisibility(false);
    }
  };
  const boardUrl = boardId && origin ? `${origin}/boards/${boardId}` : '';
  const embedUrl = boardId && origin ? `${origin}/embed/boards/${boardId}` : '';
  const embedCode = embedUrl
    ? `<iframe src="${embedUrl}" width="100%" height="600" frameborder="0"></iframe>`
    : '';
  useEffect(() => {
    const handleKeyDown = (e: KeyboardEvent) => {
      if (!open) return;
      if (e.key === 'Escape') onClose();
    };
    document.addEventListener('keydown', handleKeyDown);
    return () => document.removeEventListener('keydown', handleKeyDown);
  }, [open, onClose]);
  const copyToClipboard = async (
  text: string,
  setState: (v: boolean) => void) =>
  {
    try {
      await navigator.clipboard.writeText(text);
      setState(true);
      setTimeout(() => setState(false), 1200);
    } catch {}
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
          className="bg-white rounded-xl shadow-2xl w-full max-w-lg overflow-hidden flex flex-col max-h-[90vh]"
          onClick={(e) => e.stopPropagation()}>
          
            <div className="flex items-center justify-between px-6 py-4 border-b border-slate-100">
              <h2 className="text-lg font-semibold text-slate-800">
                Share board
              </h2>
              <button
              onClick={onClose}
              className="p-1.5 text-slate-400 hover:text-slate-700 hover:bg-slate-100 rounded-md transition-colors">
              
                <X className="w-5 h-5" />
              </button>
            </div>

            <div className="p-6 overflow-y-auto flex-1 space-y-6">
              {/* Visibility */}
              <div>
                <label className="block text-xs font-semibold text-slate-500 uppercase tracking-wider mb-3">
                  Who can access
                </label>
                <div className="space-y-2">
                  {visibilityOptions.map((opt) => {
                  const selected = visibility === opt.id;
                  return (
                    <button
                      key={opt.id}
                      onClick={() => handleChangeVisibility(opt.id)}
                      disabled={savingVisibility || !boardId}
                      className={`w-full flex items-start gap-3 p-3 rounded-lg border text-left transition-all disabled:opacity-60 ${selected ? 'border-red-500 bg-red-50' : 'border-slate-200 bg-white hover:bg-slate-50'}`}>
                      
                        <div
                        className={`p-1.5 rounded-md ${selected ? 'bg-red-100 text-red-600' : 'bg-slate-100 text-slate-500'}`}>
                        
                          <opt.icon className="w-5 h-5" />
                        </div>
                        <div className="flex-1">
                          <div
                          className={`text-sm font-semibold ${selected ? 'text-red-700' : 'text-slate-800'}`}>
                          
                            {opt.label}
                          </div>
                          <div className="text-xs text-slate-500 mt-0.5">
                            {opt.description}
                          </div>
                        </div>
                        {selected &&
                      <div className="w-5 h-5 bg-red-600 text-white rounded-full flex items-center justify-center flex-shrink-0">
                            <Check className="w-3 h-3" />
                          </div>
                      }
                      </button>);

                })}
                </div>
                {visibilityError &&
                <p className="mt-2 text-xs font-medium text-rose-600">{visibilityError}</p>
                }
              </div>

              {/* Link sharing */}
              <div>
                <label className="block text-xs font-semibold text-slate-500 uppercase tracking-wider mb-2">
                  Share with link
                </label>
                <div className="flex items-center gap-2">
                  <input
                  type="text"
                  readOnly
                  value={boardUrl}
                  className="flex-1 px-3 py-2 text-sm font-mono text-slate-700 bg-slate-50 border border-slate-200 rounded-md focus:outline-none" />
                
                  <button
                  onClick={() => copyToClipboard(boardUrl, setCopiedLink)}
                  className={`p-2 border rounded-md transition-colors ${copiedLink ? 'bg-emerald-50 border-emerald-200 text-emerald-700' : 'bg-white border-slate-200 text-slate-600 hover:bg-slate-50'}`}>
                  
                    {copiedLink ?
                  <Check className="w-4 h-4" /> :

                  <Copy className="w-4 h-4" />
                  }
                  </button>
                </div>

                <p className="text-xs text-slate-500 mt-2">
                  Access is controlled by the board visibility above. Per-link
                  permissions are not supported yet.
                </p>
              </div>

              {/* Embed (collapsed) */}
              <div className="border-t border-slate-100 pt-4">
                <button
                onClick={() => setEmbedExpanded(!embedExpanded)}
                className="w-full flex items-center justify-between text-sm font-medium text-slate-700 hover:text-slate-900 transition-colors">
                
                  <span className="flex items-center gap-2">
                    <Code2 className="w-4 h-4 text-slate-500" />
                    Embed this board
                  </span>
                  <ChevronDown
                  className={`w-4 h-4 transition-transform ${embedExpanded ? 'rotate-180' : ''}`} />
                
                </button>
                <AnimatePresence>
                  {embedExpanded &&
                <motion.div
                  initial={{
                    opacity: 0,
                    height: 0
                  }}
                  animate={{
                    opacity: 1,
                    height: 'auto'
                  }}
                  exit={{
                    opacity: 0,
                    height: 0
                  }}
                  transition={{
                    duration: 0.2
                  }}
                  className="overflow-hidden">
                  
                      <div className="pt-3 flex items-start gap-2">
                        <textarea
                      readOnly
                      value={embedCode}
                      rows={3}
                      className="flex-1 px-3 py-2 text-xs font-mono text-slate-700 bg-slate-50 border border-slate-200 rounded-md focus:outline-none resize-none" />
                    
                        <button
                      onClick={() =>
                      copyToClipboard(embedCode, setCopiedEmbed)
                      }
                      className={`p-2 border rounded-md transition-colors ${copiedEmbed ? 'bg-emerald-50 border-emerald-200 text-emerald-700' : 'bg-white border-slate-200 text-slate-600 hover:bg-slate-50'}`}>
                      
                          {copiedEmbed ?
                      <Check className="w-4 h-4" /> :

                      <Copy className="w-4 h-4" />
                      }
                        </button>
                      </div>
                    </motion.div>
                }
                </AnimatePresence>
              </div>
            </div>

            <div className="px-6 py-4 bg-slate-50 border-t border-slate-100 flex items-center justify-between">
              <Link
              to={boardId ? `/boards/${boardId}/members` : '/boards'}
              onClick={onClose}
              className="text-sm font-medium text-slate-500 hover:text-red-600 transition-colors">
              
                Manage members →
              </Link>
              <button
              onClick={onClose}
              className="px-4 py-2 text-sm font-medium text-white bg-red-600 hover:bg-red-700 rounded-lg transition-colors shadow-sm">
              
                Done
              </button>
            </div>
          </motion.div>
        </motion.div>
      }
    </AnimatePresence>);

}
