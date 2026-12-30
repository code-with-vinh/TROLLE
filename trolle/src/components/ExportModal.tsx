import React, { useState } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import { X, FileText, Download, CheckCircle2 } from 'lucide-react';
import type { Column, Task } from '@/types/board';

interface ExportModalProps {
  open: boolean;
  onClose: () => void;
  columns?: Column[];
  tasks?: Task[];
  boardTitle?: string;
}

export function ExportModal({ open, onClose, columns = [], tasks = [], boardTitle = 'Board' }: ExportModalProps) {
  const [isExporting, setIsExporting] = useState(false);
  const [isDone, setIsDone] = useState(false);
  const [includeDescriptions, setIncludeDescriptions] = useState(true);
  const [includeChecklists, setIncludeChecklists] = useState(true);
  const [includeComments, setIncludeComments] = useState(false);

  const handleExport = () => {
    setIsExporting(true);
    setTimeout(() => {
      setIsExporting(false);
      setIsDone(true);
      window.print();
      setTimeout(() => {
        onClose();
        setTimeout(() => setIsDone(false), 300);
      }, 1000);
    }, 1500);
  };

  return (
    <>
      <AnimatePresence>
        {open && (
          <>
            <motion.div
              initial={{ opacity: 0 }}
              animate={{ opacity: 1 }}
              exit={{ opacity: 0 }}
              className="fixed inset-0 bg-slate-900/40 backdrop-blur-sm z-50 print:hidden"
              onClick={onClose}
            />

            <motion.div
              initial={{ opacity: 0, scale: 0.95, y: 20 }}
              animate={{ opacity: 1, scale: 1, y: 0 }}
              exit={{ opacity: 0, scale: 0.95, y: 20 }}
              className="fixed left-1/2 top-1/2 -translate-x-1/2 -translate-y-1/2 w-full max-w-md bg-white rounded-xl shadow-2xl z-50 overflow-hidden print:hidden"
            >
              <div className="flex items-center justify-between px-6 py-4 border-b border-slate-100">
                <h2 className="text-lg font-bold text-slate-900 flex items-center gap-2">
                  <FileText className="w-5 h-5 text-red-600" />
                  Export Board to PDF
                </h2>
                <button
                  onClick={onClose}
                  className="p-2 text-slate-400 hover:text-slate-600 hover:bg-slate-100 rounded-lg transition-colors"
                >
                  <X className="w-5 h-5" />
                </button>
              </div>

              <div className="p-6">
                {isDone ? (
                  <div className="text-center py-8">
                    <div className="w-16 h-16 bg-emerald-100 text-emerald-600 rounded-full flex items-center justify-center mx-auto mb-4">
                      <CheckCircle2 className="w-8 h-8" />
                    </div>
                    <h3 className="text-lg font-bold text-slate-900 mb-1">
                      Export Complete
                    </h3>
                    <p className="text-sm text-slate-500">
                      Your PDF is downloading.
                    </p>
                  </div>
                ) : (
                  <>
                    <div className="space-y-4 mb-8">
                      <label className="flex items-center gap-3 p-3 border border-slate-200 rounded-lg cursor-pointer hover:bg-slate-50 transition-colors">
                        <input
                          type="checkbox"
                          checked={includeDescriptions}
                          onChange={(e) => setIncludeDescriptions(e.target.checked)}
                          className="rounded border-slate-300 text-red-600 focus:ring-red-500"
                        />
                        <div>
                          <div className="text-sm font-medium text-slate-900">
                            Include descriptions
                          </div>
                          <div className="text-xs text-slate-500">
                            Full task descriptions will be printed
                          </div>
                        </div>
                      </label>
                      <label className="flex items-center gap-3 p-3 border border-slate-200 rounded-lg cursor-pointer hover:bg-slate-50 transition-colors">
                        <input
                          type="checkbox"
                          checked={includeChecklists}
                          onChange={(e) => setIncludeChecklists(e.target.checked)}
                          className="rounded border-slate-300 text-red-600 focus:ring-red-500"
                        />
                        <div>
                          <div className="text-sm font-medium text-slate-900">
                            Include checklists
                          </div>
                          <div className="text-xs text-slate-500">
                            Checklist items and their status
                          </div>
                        </div>
                      </label>
                      <label className="flex items-center gap-3 p-3 border border-slate-200 rounded-lg cursor-pointer hover:bg-slate-50 transition-colors">
                        <input
                          type="checkbox"
                          checked={includeComments}
                          onChange={(e) => setIncludeComments(e.target.checked)}
                          className="rounded border-slate-300 text-red-600 focus:ring-red-500"
                        />
                        <div>
                          <div className="text-sm font-medium text-slate-900">
                            Include comments
                          </div>
                          <div className="text-xs text-slate-500">
                            May significantly increase PDF length
                          </div>
                        </div>
                      </label>
                    </div>

                    <div className="flex justify-end gap-3">
                      <button
                        onClick={onClose}
                        className="px-4 py-2 text-sm font-medium text-slate-700 bg-white border border-slate-300 hover:bg-slate-50 rounded-lg transition-colors"
                      >
                        Cancel
                      </button>
                      <button
                        onClick={handleExport}
                        disabled={isExporting}
                        className="flex items-center gap-2 px-4 py-2 text-sm font-medium text-white bg-red-600 hover:bg-red-700 disabled:bg-red-400 rounded-lg transition-colors"
                      >
                        {isExporting ? (
                          <>
                            <div className="w-4 h-4 border-2 border-white/30 border-t-white rounded-full animate-spin" />
                            Generating...
                          </>
                        ) : (
                          <>
                            <Download className="w-4 h-4" />
                            Generate PDF
                          </>
                        )}
                      </button>
                    </div>
                  </>
                )}
              </div>
            </motion.div>
          </>
        )}
      </AnimatePresence>

      {/* Hidden Print-Only Layout */}
      <div className="hidden print:block p-8 max-w-4xl mx-auto text-slate-900 bg-white">
        <div className="border-b-2 border-slate-950 pb-4 mb-8">
          <h1 className="text-3xl font-extrabold tracking-tight text-slate-900">{boardTitle}</h1>
          <p className="text-sm text-slate-500 mt-1 font-medium">
            Exported on {new Date().toLocaleDateString()} • Trolle Kanban Management Tool
          </p>
        </div>

        <div className="space-y-8">
          {columns.map((column) => {
            const columnTasks = tasks.filter((t) => t.columnId === column.id);
            if (columnTasks.length === 0) return null;
            return (
              <div key={column.id} className="page-break-inside-avoid">
                <h2 className="text-xl font-bold border-b border-slate-300 pb-1 mb-4 text-slate-800 tracking-wide uppercase text-xs">
                  {column.title} ({columnTasks.length})
                </h2>
                <div className="space-y-6">
                  {columnTasks.map((task) => (
                    <div key={task.id} className="border border-slate-200 rounded-lg p-5 bg-slate-50/50 page-break-inside-avoid shadow-sm">
                      <div className="flex justify-between items-start gap-4">
                        <div>
                          <h3 className="font-bold text-base text-slate-900 leading-snug">{task.title}</h3>
                          {task.dueDate && (
                            <div className="text-xs text-slate-500 mt-1 font-medium">
                              Due: {new Date(task.dueDate).toLocaleDateString()}
                            </div>
                          )}
                        </div>
                        <span className="text-[10px] font-bold px-2 py-0.5 rounded-full bg-slate-200 text-slate-800 uppercase tracking-wider">
                          {task.priority}
                        </span>
                      </div>

                      {includeDescriptions && task.description && (
                        <p className="text-sm text-slate-600 mt-3 whitespace-pre-wrap leading-relaxed">{task.description}</p>
                      )}

                      {includeChecklists && task.checklist && task.checklist.length > 0 && (
                        <div className="mt-4">
                          <h4 className="text-[10px] font-bold text-slate-400 uppercase tracking-widest mb-2">Checklist</h4>
                          <ul className="space-y-1.5">
                            {task.checklist.map((item) => (
                              <li key={item.id} className="flex items-center gap-2 text-sm text-slate-700">
                                <span className={item.isDone ? "text-emerald-600 font-bold" : "text-slate-400"}>
                                  {item.isDone ? "✓" : "○"}
                                </span>
                                <span className={item.isDone ? "line-through text-slate-400" : ""}>{item.title}</span>
                              </li>
                            ))}
                          </ul>
                        </div>
                      )}

                      {includeComments && task.comments && task.comments.length > 0 && (
                        <div className="mt-5 border-t border-slate-100 pt-4">
                          <h4 className="text-[10px] font-bold text-slate-400 uppercase tracking-widest mb-2.5">Comments</h4>
                          <div className="space-y-3">
                            {task.comments.map((comment) => (
                              <div key={comment.id} className="text-xs text-slate-600">
                                <span className="font-semibold text-slate-800">{comment.author.name}</span>
                                <span className="text-slate-400 mx-1">•</span>
                                <span className="text-[10px] text-slate-400">{new Date(comment.createdAt).toLocaleString()}</span>
                                <p className="mt-0.5 text-slate-700">{comment.content}</p>
                              </div>
                            ))}
                          </div>
                        </div>
                      )}
                    </div>
                  ))}
                </div>
              </div>
            );
          })}
        </div>
      </div>
    </>
  );
}