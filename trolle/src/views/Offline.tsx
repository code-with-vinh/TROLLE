import React from 'react';
import { WifiOff } from 'lucide-react';
import { motion } from 'framer-motion';
export function Offline() {
  return (
    <div className="min-h-screen bg-slate-50 flex items-center justify-center p-6">
      <div className="text-center max-w-md w-full">
        <div className="mx-auto w-24 h-24 bg-slate-100 rounded-full flex items-center justify-center mb-6">
          <WifiOff className="w-10 h-10 text-slate-500" />
        </div>
        <h1 className="text-3xl font-bold text-slate-900 mb-3 tracking-tight">
          You're offline
        </h1>
        <p className="text-slate-500 mb-8">
          Trolle needs an internet connection to sync your boards. Check your
          connection and we'll try again automatically.
        </p>

        <div className="flex items-center justify-center gap-1 mb-8 text-sm font-medium text-slate-500">
          Retrying
          <motion.span
            animate={{
              opacity: [0, 1, 0]
            }}
            transition={{
              repeat: Infinity,
              duration: 1.5,
              times: [0, 0.5, 1]
            }}>
            
            .
          </motion.span>
          <motion.span
            animate={{
              opacity: [0, 1, 0]
            }}
            transition={{
              repeat: Infinity,
              duration: 1.5,
              delay: 0.2,
              times: [0, 0.5, 1]
            }}>
            
            .
          </motion.span>
          <motion.span
            animate={{
              opacity: [0, 1, 0]
            }}
            transition={{
              repeat: Infinity,
              duration: 1.5,
              delay: 0.4,
              times: [0, 0.5, 1]
            }}>
            
            .
          </motion.span>
        </div>

        <button
          onClick={() => window.location.reload()}
          className="w-full flex justify-center py-2.5 px-4 border border-transparent rounded-lg shadow-sm text-sm font-medium text-white bg-red-600 hover:bg-red-700 transition-colors mb-6">
          
          Try again
        </button>

        <p className="text-xs text-slate-400">
          Some changes you made may be saved locally and will sync when you're
          back online.
        </p>
      </div>
    </div>);

}