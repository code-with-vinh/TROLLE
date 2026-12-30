"use client";

import React, { useState } from 'react';
import { Link } from '@/lib/navigation';
import { TrolleLogo } from '../ui/TrolleLogo';
import { Quote } from 'lucide-react';

export function AuthLayout({ children }: {children: React.ReactNode;}) {
  const [leftWidth, setLeftWidth] = useState(500);

  const handleMouseDown = (e: React.MouseEvent) => {
    e.preventDefault();
    const startX = e.clientX;
    const startWidth = leftWidth;

    const handleMouseMove = (moveEvent: MouseEvent) => {
      const newWidth = Math.max(400, Math.min(800, startWidth + (moveEvent.clientX - startX)));
      setLeftWidth(newWidth);
    };

    const handleMouseUp = () => {
      document.removeEventListener('mousemove', handleMouseMove);
      document.removeEventListener('mouseup', handleMouseUp);
    };

    document.addEventListener('mousemove', handleMouseMove);
    document.addEventListener('mouseup', handleMouseUp);
  };

  return (
    <div className="min-h-screen flex bg-white select-none">
      {/* Left side - Form */}
      <div 
        className="flex-shrink-0 flex flex-col justify-center px-4 sm:px-6 lg:px-20 xl:px-24 w-full lg:w-[var(--left-width)]"
        style={{ '--left-width': `${leftWidth}px` } as React.CSSProperties}
      >
        <div className="mx-auto w-full max-w-sm lg:w-96">
          <Link
            to="/"
            className="inline-flex items-center gap-2 mb-10 hover:opacity-80 transition-opacity">
            
            <TrolleLogo className="w-8 h-8" />
            <span className="text-xl font-bold text-slate-900 tracking-tight">
              Trolle
            </span>
          </Link>
          {children}
        </div>
      </div>

      {/* Splitter Bar */}
      <div
        onMouseDown={handleMouseDown}
        className="hidden lg:block w-1 hover:w-1.5 bg-slate-200 hover:bg-red-500 cursor-col-resize transition-all select-none relative z-50 flex-shrink-0"
      />

      {/* Right side - Brand panel */}
      <div className="hidden lg:block relative w-0 flex-1 bg-slate-900 overflow-hidden">
        {/* Decorative blobs */}
        <div
          className="absolute inset-0 opacity-60"
          style={{
            backgroundImage:
            'radial-gradient(circle at 20% 30%, rgba(220,38,38,0.4), transparent 50%), radial-gradient(circle at 80% 70%, rgba(244,63,94,0.3), transparent 50%)'
          }} />
        

        <div className="absolute inset-0 flex flex-col justify-between p-12">
          {/* Top: floating mini-board mockup */}
          <div className="flex justify-end">
            <div className="bg-white/5 backdrop-blur-md border border-white/10 rounded-2xl p-4 w-72 shadow-2xl">
              <div className="flex items-center gap-2 mb-3">
                <div className="w-1.5 h-1.5 rounded-full bg-rose-400" />
                <div className="w-1.5 h-1.5 rounded-full bg-amber-400" />
                <div className="w-1.5 h-1.5 rounded-full bg-emerald-400" />
              </div>
              <div className="space-y-2">
                <div className="bg-white/10 rounded-lg p-2.5">
                  <div className="flex gap-1 mb-1.5">
                    <div className="h-1.5 w-8 rounded-full bg-rose-400/60" />
                    <div className="h-1.5 w-6 rounded-full bg-amber-400/60" />
                  </div>
                  <div className="h-1.5 bg-white/20 rounded-full w-full mb-1" />
                  <div className="h-1.5 bg-white/20 rounded-full w-2/3" />
                </div>
                <div className="bg-white/10 rounded-lg p-2.5">
                  <div className="flex gap-1 mb-1.5">
                    <div className="h-1.5 w-10 rounded-full bg-emerald-400/60" />
                  </div>
                  <div className="h-1.5 bg-white/20 rounded-full w-full mb-1" />
                  <div className="h-1.5 bg-white/20 rounded-full w-3/4" />
                </div>
              </div>
            </div>
          </div>

          {/* Bottom: testimonial */}
          <div className="max-w-md">
            <Quote className="w-8 h-8 text-red-500 mb-4" strokeWidth={2.5} />
            <p className="text-2xl font-medium text-white leading-snug tracking-tight mb-6">
              Trolle replaced three tools for us. Our team actually enjoys
              planning sprints now.
            </p>
            <div className="flex items-center gap-3">
              <img
                src="https://i.pravatar.cc/150?u=testimonial"
                alt=""
                className="w-10 h-10 rounded-full ring-2 ring-white/20" />
              
              <div>
                <div className="font-semibold text-white text-sm">
                  Maya Patel
                </div>
                <div className="text-xs text-slate-400">
                  Head of Engineering, Pixel.io
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>);

}