import React from 'react';
import { Link } from '@/lib/navigation';
import { Compass, Home } from 'lucide-react';
export function NotFound() {
  return (
    <div className="min-h-screen bg-slate-50 flex items-center justify-center p-6">
      <div className="text-center max-w-md w-full">
        <div className="mx-auto w-24 h-24 bg-red-50 rounded-full flex items-center justify-center mb-6">
          <Compass className="w-10 h-10 text-red-600" />
        </div>
        <p className="text-sm font-semibold text-red-600 mb-2">Error 404</p>
        <h1 className="text-3xl font-bold text-slate-900 mb-3 tracking-tight">
          Page not found
        </h1>
        <p className="text-slate-500 mb-8">
          The page you're looking for doesn't exist or has been moved. Let's get
          you back on track.
        </p>
        <div className="flex items-center justify-center gap-3">
          <Link
            to="/boards"
            className="inline-flex items-center gap-2 bg-red-600 hover:bg-red-700 text-white px-4 py-2 rounded-md text-sm font-medium shadow-sm transition-colors">
            
            <Home className="w-4 h-4" />
            Back to Dashboard
          </Link>
        </div>
      </div>
    </div>);

}