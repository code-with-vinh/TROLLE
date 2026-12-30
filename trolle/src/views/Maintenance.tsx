import React from 'react';
import { Wrench, ExternalLink } from 'lucide-react';
export function Maintenance() {
  return (
    <div className="min-h-screen bg-slate-50 flex items-center justify-center p-6">
      <div className="text-center max-w-md">
        <div className="mx-auto w-24 h-24 bg-amber-100 rounded-full flex items-center justify-center mb-6">
          <Wrench className="w-10 h-10 text-amber-600" />
        </div>
        <h1 className="text-3xl font-bold text-slate-900 mb-3 tracking-tight">
          Scheduled maintenance
        </h1>
        <p className="text-slate-500 mb-6 leading-relaxed">
          Trolle is currently down for scheduled maintenance to upgrade our
          infrastructure. We apologize for the inconvenience.
        </p>

        <div className="inline-block bg-white border border-slate-200 rounded-lg px-4 py-3 shadow-sm mb-8">
          <div className="flex items-center justify-between py-3 border-b border-slate-100">
            <span className="text-slate-500">Estimated completion</span>
            <span className="text-red-600">3:00 PM UTC</span>
          </div>
        </div>

        <div className="flex items-center justify-center gap-6 text-sm">
          <button
            onClick={() => window.location.reload()}
            className="font-medium text-red-600 hover:text-red-500 transition-colors">
            
            Refresh page
          </button>
          <a
            href="#"
            className="inline-flex items-center gap-1.5 font-medium text-slate-500 hover:text-slate-700 transition-colors">
            
            Check status page <ExternalLink className="w-3.5 h-3.5" />
          </a>
        </div>
      </div>
    </div>);

}