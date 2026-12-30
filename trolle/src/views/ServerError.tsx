import React, { useState } from 'react';
import { Link } from '@/lib/navigation';
import {
  ServerCrash,
  ArrowLeft,
  RefreshCw,
  ChevronDown,
  ChevronUp } from
'lucide-react';
export function ServerError() {
  const [showDetails, setShowDetails] = useState(false);
  return (
    <div className="min-h-screen bg-slate-50 flex items-center justify-center p-6">
      <div className="text-center max-w-md w-full">
        <div className="mx-auto w-24 h-24 bg-rose-100 rounded-full flex items-center justify-center mb-6">
          <ServerCrash className="w-10 h-10 text-rose-600" />
        </div>
        <p className="text-sm font-semibold text-rose-600 mb-2">Error 500</p>
        <h1 className="text-3xl font-bold text-slate-900 mb-3 tracking-tight">
          Something went wrong
        </h1>
        <p className="text-slate-500 mb-8">
          Our servers encountered an unexpected error. Our engineering team has
          been notified and is looking into it.
        </p>

        <div className="flex items-center justify-center gap-3 mb-8">
          <button
            onClick={() => window.location.reload()}
            className="inline-flex items-center gap-2 bg-red-600 hover:bg-red-700 text-white px-4 py-2 rounded-md text-sm font-medium shadow-sm transition-colors">
            
            <RefreshCw className="w-4 h-4" /> Try again
          </button>
          <Link
            to="/boards"
            className="inline-flex items-center gap-2 bg-red-600 hover:bg-red-700 text-white px-4 py-2 rounded-md text-sm font-medium shadow-sm transition-colors">
            
            <ArrowLeft className="w-4 h-4" /> Back to boards
          </Link>
        </div>

        <div className="text-left border-t border-slate-200 pt-6">
          <button
            onClick={() => setShowDetails(!showDetails)}
            className="flex items-center gap-2 text-sm font-medium text-slate-500 hover:text-slate-700 transition-colors mx-auto">
            
            {showDetails ?
            <ChevronUp className="w-4 h-4" /> :

            <ChevronDown className="w-4 h-4" />
            }
            {showDetails ? 'Hide details' : 'Show details'}
          </button>

          {showDetails &&
          <div className="mt-4 p-4 bg-slate-100 rounded-lg border border-slate-200 overflow-x-auto text-left">
              <pre className="text-[10px] font-mono text-slate-600 leading-relaxed">
                {`Error: Connection timeout at /api/v1/boards
    at async fetchBoards (services/api.ts:42:12)
    at async loadDashboard (pages/BoardsDashboard.tsx:18:5)
    
Request ID: req_98x2j4k1l5m
Timestamp: ${new Date().toISOString()}`}
              </pre>
            </div>
          }
        </div>
      </div>
    </div>);

}