import React, { useState } from 'react';
import { useQueryClient } from '@tanstack/react-query';
import { boardKeys } from '@/hooks/useBoardData';
import { useNavigate } from '@/lib/navigation';
import { motion } from 'framer-motion';
import { Search, Plus, ArrowRight, Loader2 } from 'lucide-react';
import { createBoard } from '@/lib/api/boards';

const categories = ['All', 'Engineering', 'Design', 'Marketing', 'Product', 'Personal'];

type Template = {
  id: string;
  title: string;
  cat: string;
  color: string;
  desc: string;
  columns: string[];
};

const templates: Template[] = [
  { id: 't1', title: 'Engineering Sprint', cat: 'Engineering', color: 'bg-red-500', desc: 'Track stories, bugs, and tech debt in agile sprints.', columns: ['Backlog', 'To Do', 'In Progress', 'Review', 'Done'] },
  { id: 't2', title: 'Bug Tracker', cat: 'Engineering', color: 'bg-rose-500', desc: 'Triage, prioritize, and fix bugs efficiently.', columns: ['Reported', 'Triaged', 'In Progress', 'Fixed', 'Verified'] },
  { id: 't3', title: 'Product Roadmap', cat: 'Product', color: 'bg-emerald-500', desc: 'High-level planning for upcoming features and epics.', columns: ['Ideas', 'Planned', 'In Progress', 'Shipped'] },
  { id: 't4', title: 'Marketing Calendar', cat: 'Marketing', color: 'bg-amber-500', desc: 'Plan campaigns, social posts, and content releases.', columns: ['Ideas', 'Scheduled', 'In Progress', 'Published'] },
  { id: 't5', title: 'Content Pipeline', cat: 'Marketing', color: 'bg-orange-500', desc: 'Manage blog posts and articles from idea to published.', columns: ['Backlog', 'Writing', 'Editing', 'Review', 'Published'] },
  { id: 't6', title: 'Personal To-Dos', cat: 'Personal', color: 'bg-sky-500', desc: 'Simple board for daily tasks and personal goals.', columns: ['To Do', 'Doing', 'Done'] },
  { id: 't7', title: 'OKRs Tracker', cat: 'Product', color: 'bg-violet-500', desc: 'Align team objectives and track key results.', columns: ['Objectives', 'In Progress', 'Done'] },
  { id: 't8', title: 'Design Reviews', cat: 'Design', color: 'bg-fuchsia-500', desc: 'Manage design requests, feedback, and approvals.', columns: ['Requested', 'In Review', 'Approved'] },
  { id: 't9', title: 'Hiring Pipeline', cat: 'Personal', color: 'bg-teal-500', desc: 'Track candidates through the interview process.', columns: ['Applied', 'Screening', 'Interview', 'Offer', 'Hired'] },
  { id: 't10', title: 'Customer Feedback', cat: 'Product', color: 'bg-blue-500', desc: 'Collect and triage feedback from users.', columns: ['New', 'Reviewing', 'Resolved'] },
];

const SCRATCH_COLUMNS = ['To Do', 'In Progress', 'Done'];

export function BoardTemplates() {
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const [activeCat, setActiveCat] = useState('All');
  const [search, setSearch] = useState('');
  const [creating, setCreating] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);

  const filtered = templates.filter((t) => {
    const matchesCat = activeCat === 'All' || t.cat === activeCat;
    const matchesSearch = t.title.toLowerCase().includes(search.toLowerCase());
    return matchesCat && matchesSearch;
  });

  const create = async (key: string, title: string, seedColumns: string[]) => {
    if (creating) return;
    setCreating(key);
    setError(null);
    try {
      const board = await createBoard({ title, seedColumns });
      queryClient.invalidateQueries({ queryKey: boardKeys.mine });
      navigate(`/boards/${board.id}`);
    } catch (err) {
      setError((err as Error).message);
      setCreating(null);
    }
  };

  return (
    <div className="max-w-6xl mx-auto p-8">
      <div className="mb-8">
        <h1 className="text-3xl font-bold text-slate-900 tracking-tight">Create a board</h1>
        <p className="text-slate-500 mt-2">
          Start from scratch or choose a template to get up and running quickly.
        </p>
      </div>

      {error && (
        <div className="mb-6 bg-rose-50 border border-rose-200 rounded-lg p-3 text-sm text-rose-700">{error}</div>
      )}

      {/* Start from scratch */}
      <button
        onClick={() => create('scratch', 'Untitled board', SCRATCH_COLUMNS)}
        disabled={!!creating}
        className="w-full mb-10 bg-red-50/50 border-2 border-dashed border-red-200 rounded-2xl p-6 flex flex-col sm:flex-row items-center justify-between gap-4 cursor-pointer hover:bg-red-50 hover:border-red-300 transition-all group disabled:opacity-60 text-left">
        <div className="flex items-center gap-4">
          <div className="w-12 h-12 bg-red-100 text-red-600 rounded-xl flex items-center justify-center group-hover:scale-110 transition-transform">
            <Plus className="w-6 h-6" />
          </div>
          <div>
            <h3 className="text-lg font-bold text-slate-900">Start from scratch</h3>
            <p className="text-sm text-slate-600">
              Create a blank board with To Do / In Progress / Done columns.
            </p>
          </div>
        </div>
        <div className="flex items-center gap-2 text-red-600 font-medium text-sm">
          {creating === 'scratch' ? (
            <>
              Creating… <Loader2 className="w-4 h-4 animate-spin" />
            </>
          ) : (
            <>
              Start from scratch <ArrowRight className="w-4 h-4" />
            </>
          )}
        </div>
      </button>

      {/* Filters */}
      <div className="flex flex-col sm:flex-row items-start sm:items-center justify-between gap-4 mb-6">
        <div className="flex flex-wrap items-center gap-2">
          {categories.map((cat) => (
            <button
              key={cat}
              onClick={() => setActiveCat(cat)}
              className={`px-3 py-1.5 text-sm font-medium rounded-full transition-colors ${activeCat === cat ? 'bg-slate-800 text-white shadow-sm' : 'bg-white border border-slate-200 text-slate-600 hover:bg-slate-50'}`}>
              {cat}
            </button>
          ))}
        </div>
        <div className="relative w-full sm:w-64">
          <Search className="w-4 h-4 text-slate-400 absolute left-3 top-1/2 -translate-y-1/2" />
          <input
            type="text"
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            placeholder="Search templates..."
            className="w-full pl-9 pr-3 py-2 border border-slate-300 rounded-lg shadow-sm focus:ring-2 focus:ring-red-500 focus:border-red-500 sm:text-sm" />
        </div>
      </div>

      {/* Grid */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
        {filtered.map((t, i) => (
          <motion.button
            key={t.id}
            initial={{ opacity: 0, y: 10 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: Math.min(i * 0.05, 0.4) }}
            onClick={() => create(t.id, t.title, t.columns)}
            disabled={!!creating}
            className="bg-white border border-slate-200 rounded-2xl overflow-hidden shadow-sm hover:shadow-md hover:-translate-y-1 transition-all cursor-pointer group flex flex-col text-left disabled:opacity-60">
            <div className={`h-24 w-full ${t.color} relative overflow-hidden`}>
              <div className="absolute bottom-0 left-1/2 -translate-x-1/2 flex gap-2 items-end opacity-80 group-hover:opacity-100 transition-opacity">
                {t.columns.map((col, idx) => (
                  <div
                    key={col}
                    className={`w-10 rounded-t-md bg-white/60 ${idx % 4 === 0 ? 'h-16' : idx % 4 === 1 ? 'h-12' : idx % 4 === 2 ? 'h-20' : 'h-10'}`} />
                ))}
              </div>
            </div>
            <div className="p-5 flex-1 flex flex-col">
              <div className="flex items-start justify-between gap-2 mb-2">
                <h3 className="font-bold text-slate-900 text-lg leading-tight group-hover:text-red-600 transition-colors">
                  {t.title}
                </h3>
                <span className="inline-flex items-center px-2 py-0.5 rounded text-[10px] font-semibold uppercase tracking-wider bg-slate-100 text-slate-600">
                  {t.cat}
                </span>
              </div>
              <p className="text-sm text-slate-500 flex-1">{t.desc}</p>
              <div className="mt-3 text-xs text-slate-400">{t.columns.join(' · ')}</div>
              <div className="mt-4 pt-4 border-t border-slate-100 text-sm font-medium text-red-600 flex items-center gap-1">
                {creating === t.id ? (
                  <>
                    Creating… <Loader2 className="w-4 h-4 animate-spin" />
                  </>
                ) : (
                  <span className="opacity-0 group-hover:opacity-100 transition-opacity flex items-center gap-1">
                    Use template <ArrowRight className="w-4 h-4" />
                  </span>
                )}
              </div>
            </div>
          </motion.button>
        ))}
      </div>

      {filtered.length === 0 && (
        <div className="text-center py-12 text-slate-500">No templates found matching your search.</div>
      )}
    </div>
  );
}
