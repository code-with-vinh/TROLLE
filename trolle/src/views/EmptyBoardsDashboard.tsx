import React, { useState } from 'react';
import { Link } from '@/lib/navigation';
import {
  Plus,
  LayoutTemplate,
  PlayCircle,
  Code,
  Megaphone,
  User } from
'lucide-react';
import { motion } from 'framer-motion';
import { CreateBoardModal } from '../components/CreateBoardModal';
import { useCurrentUser } from '@/hooks/useCurrentUser';
import { currentUserToMember } from '@/lib/task-mappers';
export function EmptyBoardsDashboard() {
  const [createOpen, setCreateOpen] = useState(false);
  const { user } = useCurrentUser();
  const firstName = currentUserToMember(user).name.split(' ')[0];
  return (
    <div className="p-8 max-w-5xl mx-auto min-h-full flex flex-col items-center justify-center text-center">
      <motion.div
        initial={{
          opacity: 0,
          y: 20
        }}
        animate={{
          opacity: 1,
          y: 0
        }}
        transition={{
          duration: 0.5
        }}
        className="mb-10 flex gap-4">
        
        {[1, 2, 3].map((col) =>
        <div
          key={col}
          className="w-32 h-48 border-2 border-dashed border-slate-200 rounded-xl p-2 flex flex-col gap-2 bg-slate-50/50">
          
            <div className="w-1/2 h-3 bg-slate-200 rounded-full mb-2" />
            <div className="w-full h-12 bg-white border border-slate-100 rounded-lg shadow-sm" />
            {col !== 2 &&
          <div className="w-full h-16 bg-white border border-slate-100 rounded-lg shadow-sm" />
          }
            {col === 1 &&
          <div className="w-full h-10 bg-white border border-slate-100 rounded-lg shadow-sm" />
          }
          </div>
        )}
      </motion.div>

      <motion.h1
        initial={{
          opacity: 0,
          y: 10
        }}
        animate={{
          opacity: 1,
          y: 0
        }}
        transition={{
          duration: 0.5,
          delay: 0.1
        }}
        className="text-3xl font-bold text-slate-900 mb-3 tracking-tight">
        
        Welcome to Trolle, {firstName}!
      </motion.h1>

      <motion.p
        initial={{
          opacity: 0,
          y: 10
        }}
        animate={{
          opacity: 1,
          y: 0
        }}
        transition={{
          duration: 0.5,
          delay: 0.2
        }}
        className="text-lg text-slate-500 mb-8 max-w-md">
        
        Create your first board to start organizing work.
      </motion.p>

      <motion.div
        initial={{
          opacity: 0,
          y: 10
        }}
        animate={{
          opacity: 1,
          y: 0
        }}
        transition={{
          duration: 0.5,
          delay: 0.3
        }}
        className="flex flex-col sm:flex-row items-center gap-4 mb-16">
        
        <button
          onClick={() => setCreateOpen(true)}
          className="flex items-center gap-2 bg-red-600 hover:bg-red-700 text-white px-6 py-3 rounded-xl font-semibold transition-colors shadow-sm text-lg">
          
          <Plus className="w-5 h-5" />
          Create your first board
        </button>
        <Link
          to="/boards/templates"
          className="flex items-center gap-2 bg-white hover:bg-slate-50 border border-slate-200 text-slate-700 px-6 py-3 rounded-xl font-semibold transition-colors shadow-sm text-lg">
          
          <LayoutTemplate className="w-5 h-5" />
          Browse templates
        </Link>
      </motion.div>

      <motion.div
        initial={{
          opacity: 0,
          y: 10
        }}
        animate={{
          opacity: 1,
          y: 0
        }}
        transition={{
          duration: 0.5,
          delay: 0.4
        }}
        className="w-full max-w-3xl text-left">
        
        <h2 className="text-sm font-semibold text-slate-500 uppercase tracking-wider mb-4">
          Quick start templates
        </h2>
        <div className="grid grid-cols-1 sm:grid-cols-3 gap-4 mb-12">
          {[
          {
            title: 'Engineering',
            icon: Code,
            color: 'text-emerald-600 bg-emerald-50'
          },
          {
            title: 'Marketing',
            icon: Megaphone,
            color: 'text-rose-600 bg-rose-50'
          },
          {
            title: 'Personal',
            icon: User,
            color: 'text-sky-600 bg-sky-50'
          }].
          map((t) =>
          <Link
            key={t.title}
            to="/boards/templates"
            className="flex items-center gap-3 p-4 bg-white border border-slate-200 rounded-xl hover:border-red-300 hover:shadow-md transition-all group">
            
              <div className={`p-2 rounded-lg ${t.color}`}>
                <t.icon className="w-5 h-5" />
              </div>
              <span className="font-semibold text-slate-700 group-hover:text-red-600 transition-colors">
                {t.title}
              </span>
            </Link>
          )}
        </div>
      </motion.div>

      <motion.div
        initial={{
          opacity: 0
        }}
        animate={{
          opacity: 1
        }}
        transition={{
          duration: 0.5,
          delay: 0.5
        }}>
        
        <button className="flex items-center gap-2 text-sm font-medium text-slate-500 hover:text-red-600 transition-colors">
          <PlayCircle className="w-4 h-4" />
          Need inspiration? Watch a 2-min product tour
        </button>
      </motion.div>

      <CreateBoardModal
        open={createOpen}
        onClose={() => setCreateOpen(false)} />
      
    </div>);

}