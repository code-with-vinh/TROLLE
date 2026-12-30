import React, { useState } from 'react';
import { Lock, Check } from 'lucide-react';
import { Link } from '@/lib/navigation';
export function AccountLocked() {
  const [sent, setSent] = useState(false);
  return (
    <div className="min-h-screen bg-slate-50 flex items-center justify-center p-6">
      <div className="bg-white border border-slate-200 rounded-2xl shadow-xl max-w-md w-full p-8 text-center">
        <div className="mx-auto w-16 h-16 bg-rose-100 rounded-full flex items-center justify-center mb-6">
          <Lock className="w-8 h-8 text-rose-600" />
        </div>
        <h1 className="text-2xl font-bold text-slate-900 mb-3 tracking-tight">
          Account temporarily locked
        </h1>
        <p className="text-sm text-slate-500 mb-6">
          For your security, we've locked your account after multiple failed
          sign-in attempts. You can unlock it now via email.
        </p>

        <div className="space-y-3 mb-8">
          <button
            onClick={() => setSent(true)}
            disabled={sent}
            className={`w-full flex justify-center items-center gap-2 py-2.5 px-4 border border-transparent rounded-lg shadow-sm text-sm font-medium text-white transition-colors ${sent ? 'bg-emerald-600 cursor-default' : 'bg-red-600 hover:bg-red-700'}`}>
            
            {sent ?
            <>
                <Check className="w-4 h-4" /> Check your email
              </> :

            'Send unlock link to email'
            }
          </button>
          <button className="w-full flex justify-center py-2.5 px-4 text-sm font-medium text-slate-600 hover:text-slate-900 transition-colors">
            Contact support
          </button>
        </div>

        <div className="pt-6 border-t border-slate-100">
          <Link
            to="/login"
            className="text-sm font-medium text-red-600 hover:text-red-700">
            
            Not you? Sign out
          </Link>
        </div>
      </div>
    </div>);

}