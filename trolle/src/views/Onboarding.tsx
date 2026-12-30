import React, { useState } from 'react';
import { useNavigate } from '@/lib/navigation';
import { motion, AnimatePresence } from 'framer-motion';
import { TrolleLogo } from '../components/ui/TrolleLogo';
import { completeOnboarding, updateUserProfile } from '@/lib/api/users';
import {
  User,
  Briefcase,
  Code,
  Megaphone,
  Check,
  ArrowRight,
  ArrowLeft } from
'lucide-react';
export function Onboarding() {
  const navigate = useNavigate();
  const [step, setStep] = useState(1);
  // Step 1 state
  const [name, setName] = useState('');
  const [role, setRole] = useState('');
  // Step 2 state
  const [useCases, setUseCases] = useState<string[]>([]);
  const finish = async () => {
    // Step 1 is mandatory, so persist what it collected rather than dropping it.
    try {
      await updateUserProfile({ displayName: name.trim(), jobTitle: role });
    } catch {
      // ignore — the profile is editable later and shouldn't block onboarding
    }
    try {
      await completeOnboarding();
    } catch {
      // ignore — still proceed so the user isn't blocked
    }
    navigate('/boards/templates');
  };
  const handleNext = () => {
    if (step < 3) setStep(step + 1);else
    finish();
  };
  const handleBack = () => {
    if (step > 1) setStep(step - 1);
  };
  const toggleUseCase = (id: string) => {
    setUseCases((prev) =>
    prev.includes(id) ? prev.filter((u) => u !== id) : [...prev, id]
    );
  };
  const canProceed =
    step === 1 ? Boolean(name.trim() && role) : step === 2 ? useCases.length > 0 : true;
  const useCaseOptions = [
  {
    id: 'personal',
    icon: User,
    title: 'Personal projects',
    desc: 'Organize my own work'
  },
  {
    id: 'team',
    icon: Briefcase,
    title: 'Team collaboration',
    desc: 'Work with others'
  },
  {
    id: 'eng',
    icon: Code,
    title: 'Engineering sprints',
    desc: 'Agile & software dev'
  },
  {
    id: 'marketing',
    icon: Megaphone,
    title: 'Marketing campaigns',
    desc: 'Content & planning'
  }];

  return (
    <div className="min-h-screen bg-slate-50 flex flex-col items-center justify-center p-6">
      <div className="w-full max-w-xl">
        {/* Header */}
        <div className="flex items-center justify-center gap-2 mb-12">
          <TrolleLogo className="w-8 h-8" />
          <span className="text-xl font-bold text-slate-900 tracking-tight">
            Trolle
          </span>
        </div>

        {/* Progress Dots */}
        <div className="flex justify-center gap-2 mb-8">
          {Array.from({
            length: 3
          }).map((_, i) =>
          <div
            key={i}
            className={`h-2 rounded-full transition-all duration-300 ${i === step ? 'w-8 bg-red-600' : i < step ? 'w-2 bg-red-200' : 'w-2 bg-slate-200'}`} />

          )}
        </div>

        {/* Form Card */}
        <div className="bg-white border border-slate-200 rounded-2xl shadow-xl overflow-hidden relative min-h-[400px]">
          <AnimatePresence mode="wait">
            {step === 1 &&
            <motion.div
              key="step1"
              initial={{
                opacity: 0,
                x: 20
              }}
              animate={{
                opacity: 1,
                x: 0
              }}
              exit={{
                opacity: 0,
                x: -20
              }}
              className="p-8 md:p-10">
              
                <h2 className="text-2xl font-bold text-slate-900 mb-2">
                  Welcome to Trolle
                </h2>
                <p className="text-slate-500 mb-8">
                  Let's get your account set up so you can start organizing.
                </p>

                <div className="space-y-6">
                  <div>
                    <label className="block text-sm font-medium text-slate-700 mb-1">
                      What should we call you?
                    </label>
                    <input
                    type="text"
                    value={name}
                    onChange={(e) => setName(e.target.value)}
                    required
                    placeholder="e.g. Acme Corp, Design Team"
                    className="w-full px-4 py-2.5 border border-slate-300 rounded-lg shadow-sm focus:ring-2 focus:ring-red-500 focus:border-red-500 sm:text-sm" />
                  
                  </div>
                  <div>
                    <label className="block text-sm font-medium text-slate-700 mb-1">
                      What's your role?
                    </label>
                    <select
                    value={role}
                    onChange={(e) => setRole(e.target.value)}
                    className="w-full px-4 py-2.5 border border-slate-300 rounded-lg shadow-sm focus:ring-2 focus:ring-red-500 focus:border-red-500 sm:text-sm bg-white">
                    
                      <option value="">Select an option</option>
                      <option value="software">Software Development</option>
                      <option value="design">Design</option>
                      <option value="marketing">Marketing</option>
                      <option value="other">Other</option>
                    </select>
                  </div>
                </div>
              </motion.div>
            }

            {step === 2 &&
            <motion.div
              key="step2"
              initial={{
                opacity: 0,
                x: 20
              }}
              animate={{
                opacity: 1,
                x: 0
              }}
              exit={{
                opacity: 0,
                x: -20
              }}
              className="p-8 md:p-10">
              
                <h2 className="text-2xl font-bold text-slate-900 mb-2">
                  How will you use Trolle?
                </h2>
                <p className="text-slate-500 mb-8">
                  Choose all that apply. We'll recommend templates based on your
                  choices.
                </p>

                <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                  {useCaseOptions.map((option) => {
                  const Icon = option.icon;
                  const isSelected = useCases.includes(option.id);
                  return (
                    <button
                      key={option.id}
                      onClick={() => toggleUseCase(option.id)}
                      className={`flex flex-col items-start p-4 rounded-xl border-2 text-left transition-all ${isSelected ? 'border-red-600 bg-red-50' : 'border-slate-200 hover:border-red-300 hover:bg-slate-50'}`}>
                      
                        <div className="flex items-center justify-between w-full mb-3">
                          <div
                          className={`p-2 rounded-lg ${isSelected ? 'bg-red-600 text-white' : 'bg-slate-100 text-slate-600'}`}>
                          
                            <Icon className="w-5 h-5" />
                          </div>
                          {isSelected &&
                        <div className="w-5 h-5 bg-red-600 rounded-full flex items-center justify-center">
                              <Check className="w-3 h-3 text-white" />
                            </div>
                        }
                        </div>
                        <h3 className="font-semibold text-slate-900 text-sm">
                          {option.title}
                        </h3>
                        <p className="text-xs text-slate-500 mt-1">
                          {option.desc}
                        </p>
                      </button>);

                })}
                </div>
              </motion.div>
            }

            {step === 3 &&
            <motion.div
              key="step3"
              initial={{
                opacity: 0,
                x: 20
              }}
              animate={{
                opacity: 1,
                x: 0
              }}
              exit={{
                opacity: 0,
                x: -20
              }}
              className="p-8 md:p-10">
              
                <h2 className="text-2xl font-bold text-slate-900 mb-2">
                  Invite your team
                </h2>
                <p className="text-slate-500 mb-8">
                  Trolle is better together. Invitations are sent per board, so
                  create your first board next — then use Share &rarr; Invite to
                  bring your teammates in.
                </p>

                <div className="rounded-lg border border-slate-200 bg-slate-50 px-4 py-3 text-sm text-slate-600">
                  You&apos;ll be able to invite by email or share a join link from
                  any board you own.
                </div>
              </motion.div>
            }
          </AnimatePresence>

          {/* Footer Actions */}
          <div className="absolute bottom-0 left-0 right-0 p-6 bg-slate-50 border-t border-slate-200 flex items-center justify-between">
            {step > 1 ?
            <button
              onClick={handleBack}
              className="flex items-center gap-2 px-4 py-2 text-sm font-medium text-slate-600 hover:text-slate-900 transition-colors">
              
                <ArrowLeft className="w-4 h-4" /> Back
              </button> :

            <div />
            }

            <div className="flex items-center gap-3">
              {step === 3 &&
              <button
                onClick={finish}
                className="px-4 py-2 text-sm font-medium text-slate-500 hover:text-slate-700 transition-colors">

                  Skip for now
                </button>
              }
              <button
                onClick={handleNext}
                disabled={!canProceed}
                className="flex items-center gap-2 px-6 py-2.5 bg-red-600 hover:bg-red-700 disabled:opacity-50 disabled:cursor-not-allowed text-white text-sm font-medium rounded-lg shadow-sm transition-colors">
                
                {step === 3 ? 'Go to my boards' : 'Continue'}
                {step < 3 && <ArrowRight className="w-4 h-4" />}
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>);

}
