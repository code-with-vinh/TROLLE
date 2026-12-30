import React from 'react';
import { Link } from '@/lib/navigation';
import { motion } from 'framer-motion';
import {
  ArrowRight,
  Check,
  Zap,
  Users,
  BarChart3,
  Calendar,
  Sparkles,
  ChevronRight,
  Shield } from
'lucide-react';
import { TrolleLogo } from '../components/ui/TrolleLogo';
export function Landing() {
  return (
    <div className="min-h-screen bg-white text-slate-900">
      {/* Header */}
      <header className="border-b border-slate-200/80 sticky top-0 bg-white/80 backdrop-blur-md z-50">
        <div className="max-w-6xl mx-auto px-6 h-16 flex items-center justify-between">
          <Link to="/" className="flex items-center gap-2">
            <TrolleLogo className="w-7 h-7" />
            <span className="text-lg font-bold text-slate-900 tracking-tight">
              Trolle
            </span>
          </Link>

          <nav className="hidden md:flex items-center gap-8 text-sm font-medium text-slate-600">
            <a
              href="#features"
              className="hover:text-slate-900 transition-colors">
              
              Features
            </a>
            <a
              href="#workflow"
              className="hover:text-slate-900 transition-colors">
              
              How it works
            </a>
          </nav>

          <div className="flex items-center gap-2">
            <Link
              to="/login"
              className="px-3 py-1.5 text-sm font-medium text-slate-700 hover:bg-slate-100 rounded-md transition-colors">
              
              Log in
            </Link>
            <Link
              to="/register"
              className="px-3.5 py-1.5 text-sm font-semibold text-white bg-slate-900 hover:bg-slate-800 rounded-md shadow-sm transition-colors">
              
              Get started
            </Link>
          </div>
        </div>
      </header>

      {/* Hero */}
      <section className="relative overflow-hidden">
        <div className="max-w-6xl mx-auto px-6 pt-20 pb-16 md:pt-28 md:pb-24 text-center">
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
              duration: 0.5
            }}
            className="inline-flex items-center gap-2 bg-rose-50 border border-rose-100 text-rose-700 text-xs font-semibold px-3 py-1 rounded-full mb-6">
            
            <Sparkles className="w-3.5 h-3.5" />
            New: Board insights and templates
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
            className="text-5xl md:text-6xl font-bold text-slate-900 tracking-tight leading-[1.05] mb-6">
            
            Manage your work with{' '}
            <span className="text-red-600">clarity and flow</span>.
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
            className="text-lg text-slate-600 max-w-2xl mx-auto mb-10 leading-relaxed">
            
            Trolle is the kanban built for modern teams. Plan sprints, track
            work, and ship faster — together.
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
            className="flex flex-col sm:flex-row items-center justify-center gap-3 mb-4">
            
            <Link
              to="/register"
              className="group inline-flex items-center gap-2 bg-red-600 hover:bg-red-700 text-white px-6 py-3 rounded-lg text-base font-semibold shadow-lg shadow-red-600/20 transition-all hover:shadow-xl hover:shadow-red-600/30 hover:-translate-y-0.5">
              
              Start for free
              <ArrowRight className="w-4 h-4 group-hover:translate-x-0.5 transition-transform" />
            </Link>
            <Link
              to="/login"
              className="inline-flex items-center gap-2 bg-white hover:bg-slate-50 text-slate-700 px-6 py-3 rounded-lg text-base font-semibold border border-slate-200 shadow-sm transition-colors">
              
              Sign in
            </Link>
          </motion.div>

          <p className="text-xs text-slate-400">
            No credit card required · Free for up to 10 boards
          </p>

          {/* Product Preview */}
          <motion.div
            initial={{
              opacity: 0,
              y: 30
            }}
            animate={{
              opacity: 1,
              y: 0
            }}
            transition={{
              duration: 0.7,
              delay: 0.4
            }}
            className="mt-16 max-w-5xl mx-auto">
            
            <div className="relative">
              <div className="absolute -inset-4 bg-gradient-to-r from-red-200/40 via-rose-200/40 to-orange-200/40 rounded-3xl blur-2xl" />
              <div className="relative bg-white rounded-2xl border border-slate-200 shadow-2xl overflow-hidden">
                {/* Fake window chrome */}
                <div className="flex items-center gap-1.5 px-4 py-3 border-b border-slate-200 bg-slate-50">
                  <div className="w-2.5 h-2.5 rounded-full bg-rose-400" />
                  <div className="w-2.5 h-2.5 rounded-full bg-amber-400" />
                  <div className="w-2.5 h-2.5 rounded-full bg-emerald-400" />
                  <div className="flex-1 flex justify-center">
                    <div className="text-xs text-slate-400 font-medium">
                      trolle.app/boards/engineering-sprint
                    </div>
                  </div>
                </div>
                {/* Fake board */}
                <div className="grid grid-cols-4 gap-3 p-6 bg-slate-50/50">
                  {[
                  {
                    title: 'To Do',
                    count: 4,
                    color: 'bg-slate-200'
                  },
                  {
                    title: 'In Progress',
                    count: 3,
                    color: 'bg-indigo-200'
                  },
                  {
                    title: 'In Review',
                    count: 2,
                    color: 'bg-amber-200'
                  },
                  {
                    title: 'Done',
                    count: 6,
                    color: 'bg-emerald-200'
                  }].
                  map((col, ci) =>
                  <div key={col.title} className="space-y-2 text-left">
                      <div className="flex items-center justify-between px-1 pb-1">
                        <span className="text-xs font-semibold text-slate-700">
                          {col.title}
                        </span>
                        <span
                        className={`text-[10px] font-medium px-1.5 py-0.5 rounded-full ${col.color} text-slate-700`}>
                        
                          {col.count}
                        </span>
                      </div>
                      {[1, 2, ci === 1 ? null : 3].filter(Boolean).map((i) =>
                    <div
                      key={i!}
                      className="bg-white rounded-lg border border-slate-200 p-2.5 shadow-sm">
                      
                          <div className="flex gap-1 mb-1.5">
                            <div
                          className={`h-1.5 w-8 rounded-full ${col.color}`} />
                        
                            <div className="h-1.5 w-6 rounded-full bg-rose-200" />
                          </div>
                          <div className="h-1.5 bg-slate-200 rounded-full w-full mb-1" />
                          <div className="h-1.5 bg-slate-200 rounded-full w-3/4 mb-2.5" />
                          <div className="flex items-center justify-between">
                            <div className="flex -space-x-1">
                              <div className="w-4 h-4 rounded-full bg-red-400 ring-1 ring-white" />
                              <div className="w-4 h-4 rounded-full bg-emerald-400 ring-1 ring-white" />
                            </div>
                            <div className="h-1.5 w-8 rounded-full bg-slate-100" />
                          </div>
                        </div>
                    )}
                    </div>
                  )}
                </div>
              </div>
            </div>
          </motion.div>
        </div>
      </section>

      {/* Logos / social proof */}
      <section className="border-y border-slate-100 py-10 bg-slate-50/50">
        <div className="max-w-5xl mx-auto px-6">
          <p className="text-center text-xs font-semibold uppercase tracking-wider text-slate-400 mb-6">
            Trusted by thousands of teams
          </p>
          <div className="flex flex-wrap items-center justify-center gap-x-12 gap-y-4 text-slate-400 font-bold text-lg tracking-tight">
            <span>Atlas</span>
            <span className="font-serif italic">Pixel.io</span>
            <span className="tracking-widest text-sm">NORTHWIND</span>
            <span>Vertex◇</span>
            <span className="font-mono">{'</devshop>'}</span>
            <span>Loom▲</span>
          </div>
        </div>
      </section>

      {/* Features */}
      <section id="features" className="py-24">
        <div className="max-w-6xl mx-auto px-6">
          <div className="text-center max-w-2xl mx-auto mb-16">
            <p className="text-sm font-semibold text-red-600 uppercase tracking-wider mb-3">
              Features
            </p>
            <h2 className="text-4xl font-bold text-slate-900 tracking-tight mb-4">
              Everything your team needs
            </h2>
            <p className="text-lg text-slate-600">
              From quick personal tasks to multi-team sprints, Trolle scales
              with how you work.
            </p>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6 text-left">
            {[
            {
              icon: Zap,
              title: 'Real-time Updates',
              desc: 'See changes instantly across all devices without refreshing.',
              color: 'bg-red-50 text-red-600'
            },
            {
              icon: Users,
              title: 'Built for collaboration',
              desc: 'Comments, mentions, and watchers keep everyone in the loop without the noise.',
              color: 'bg-rose-50 text-rose-600'
            },
            {
              icon: BarChart3,
              title: 'Insights that matter',
              desc: 'Velocity, burndown, and throughput charts to keep your sprints on track.',
              color: 'bg-emerald-50 text-emerald-600'
            },
            {
              icon: Calendar,
              title: 'Calendar view',
              desc: 'See your due dates laid out across the month. Reschedule with a drag.',
              color: 'bg-sky-50 text-sky-600'
            },
            {
              icon: Sparkles,
              title: 'Templates for everything',
              desc: 'Engineering, marketing, hiring — start from a template and customize.',
              color: 'bg-violet-50 text-violet-600'
            },
            {
              icon: Check,
              title: 'Integrations you love',
              desc: 'Connect Google, GitHub, Slack, Figma and more. Bring your tools together.',
              color: 'bg-rose-50 text-rose-600'
            },
            {
              icon: Shield,
              title: 'Enterprise Security',
              desc: 'Bank-grade encryption and advanced permission controls.',
              color: 'bg-red-50 text-red-600'
            }].
            map((f, i) => {
              const Icon = f.icon;
              return (
                <motion.div
                  key={f.title}
                  initial={{
                    opacity: 0,
                    y: 20
                  }}
                  whileInView={{
                    opacity: 1,
                    y: 0
                  }}
                  viewport={{
                    once: true
                  }}
                  transition={{
                    delay: i * 0.05
                  }}
                  className="bg-white border border-slate-200 rounded-2xl p-6 hover:shadow-lg hover:-translate-y-1 transition-all">
                  
                  <div
                    className={`w-10 h-10 rounded-lg ${f.color} flex items-center justify-center mb-4`}>
                    
                    <Icon className="w-5 h-5" />
                  </div>
                  <h3 className="text-lg font-bold text-slate-900 mb-2">
                    {f.title}
                  </h3>
                  <p className="text-sm text-slate-600 leading-relaxed">
                    {f.desc}
                  </p>
                </motion.div>);

            })}
          </div>
        </div>
      </section>

      {/* How it works */}
      <section id="workflow" className="py-24 bg-slate-50 text-left">
        <div className="max-w-5xl mx-auto px-6">
          <div className="text-center max-w-2xl mx-auto mb-16">
            <p className="text-sm font-semibold text-red-600 uppercase tracking-wider mb-3">
              How it works
            </p>
            <h2 className="text-4xl font-bold text-slate-900 tracking-tight mb-4">
              Up and running in three steps
            </h2>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-3 gap-8">
            {[
            {
              n: '01',
              title: 'Create your board',
              desc: 'Pick a template or start blank. Add columns that match your workflow.'
            },
            {
              n: '02',
              title: 'Invite your team',
              desc: 'Bring everyone in with a link. Assign roles and start collaborating.'
            },
            {
              n: '03',
              title: 'Track your progress',
              desc: 'Watch tasks move from To Do to Done. Use insights to keep momentum.'
            }].
            map((s) =>
            <div key={s.n} className="relative">
                <div className="text-6xl font-bold text-slate-200 mb-3 tracking-tight">
                  {s.n}
                </div>
                <h3 className="text-xl font-bold text-slate-900 mb-2">
                  {s.title}
                </h3>
                <p className="text-slate-600 leading-relaxed">{s.desc}</p>
              </div>
            )}
          </div>
        </div>
      </section>

      {/* Testimonial */}
      <section className="py-24">
        <div className="max-w-3xl mx-auto px-6 text-center">
          <div className="text-3xl md:text-4xl font-medium text-slate-800 leading-snug tracking-tight mb-8">
            <span className="text-red-600 font-serif text-5xl leading-none align-top">
              "
            </span>
            Trolle replaced three tools for us. The boards are fast, insights
            are exactly what we needed, and our team actually enjoys using it.
            <span className="text-red-600 font-serif text-5xl leading-none align-bottom">
              "
            </span>
          </div>
          <div className="flex items-center justify-center gap-3">
            <img
              src="https://i.pravatar.cc/150?u=testimonial"
              alt=""
              className="w-12 h-12 rounded-full" />
            
            <div className="text-left">
              <div className="font-semibold text-slate-900">Maya Patel</div>
              <div className="text-sm text-slate-500">
                Head of Engineering, Pixel.io
              </div>
            </div>
          </div>
        </div>
      </section>

      {/* Final CTA */}
      <section
        id="pricing"
        className="py-24 bg-slate-900 relative overflow-hidden text-center">
        
        <div
          className="absolute inset-0 opacity-30"
          style={{
            backgroundImage:
            'radial-gradient(circle at 20% 20%, rgba(220,38,38,0.3), transparent 50%), radial-gradient(circle at 80% 80%, rgba(244,63,94,0.2), transparent 50%)'
          }} />
        
        <div className="max-w-3xl mx-auto px-6 relative">
          <h2 className="text-4xl md:text-5xl font-bold text-white tracking-tight mb-4">
            Ready to flow?
          </h2>
          <p className="text-lg text-slate-300 mb-8">
            Join thousands of teams who plan, track, and ship with Trolle. Free
            forever for small teams.
          </p>
          <div className="flex flex-col sm:flex-row items-center justify-center gap-3">
            <Link
              to="/register"
              className="group inline-flex items-center gap-2 bg-red-600 hover:bg-red-700 text-white px-6 py-3 rounded-lg text-base font-semibold shadow-lg transition-all hover:-translate-y-0.5">
              
              Get started for free
              <ArrowRight className="w-4 h-4 group-hover:translate-x-0.5 transition-transform" />
            </Link>
            <Link
              to="/login"
              className="inline-flex items-center gap-2 text-slate-300 hover:text-white px-4 py-3 rounded-lg text-base font-semibold transition-colors">
              
              Sign in to your account
              <ChevronRight className="w-4 h-4" />
            </Link>
          </div>
        </div>
      </section>

      {/* Footer */}
      <footer className="py-12 border-t border-slate-200">
        <div className="max-w-6xl mx-auto px-6 flex flex-col md:flex-row items-center justify-between gap-4">
          <div className="flex items-center gap-2">
            <TrolleLogo className="w-6 h-6" />
            <span className="font-bold text-slate-900">Trolle</span>
            <span className="text-sm text-slate-400 ml-2">© 2026</span>
          </div>
          <div className="flex items-center gap-6 text-sm text-slate-500">
            <a href="#" className="hover:text-slate-900 transition-colors">
              Privacy
            </a>
            <a href="#" className="hover:text-slate-900 transition-colors">
              Terms
            </a>
            <a href="#" className="hover:text-slate-900 transition-colors">
              Contact
            </a>
          </div>
        </div>
      </footer>
    </div>
  );
}
