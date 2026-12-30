"use client";

import React, { useEffect, useState } from 'react';
import { Link, useNavigate } from '@/lib/navigation';
import {
  ArrowLeft,
  ShieldCheck,
  ShieldOff,
  Smartphone,
  Copy,
  CheckCircle2,
  Loader2 } from
'lucide-react';
import {
  disableTwoFactor,
  enableTwoFactor,
  getTwoFactorStatus,
  regenerateRecoveryCodes,
  setupTwoFactor } from
'@/lib/api/twoFactor';
import type { TwoFactorSetupResponse } from '@/lib/api/types';

type View = 'loading' | 'setup' | 'enabled';

export function TwoFactorSetup() {
  const navigate = useNavigate();
  const [view, setView] = useState<View>('loading');
  const [step, setStep] = useState(1);
  const [setupData, setSetupData] = useState<TwoFactorSetupResponse | null>(null);
  const [code, setCode] = useState('');
  const [recoveryCodes, setRecoveryCodes] = useState<string[]>([]);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [copied, setCopied] = useState(false);

  // Disable form (shown when 2FA is already enabled)
  const [disableCode, setDisableCode] = useState('');

  useEffect(() => {
    let cancelled = false;
    getTwoFactorStatus()
      .then((status) => {
        if (!cancelled) setView(status.enabled ? 'enabled' : 'setup');
      })
      .catch(() => {
        if (!cancelled) setView('setup');
      });
    return () => {
      cancelled = true;
    };
  }, []);

  const startSetup = async () => {
    setBusy(true);
    setError(null);
    try {
      const data = await setupTwoFactor();
      setSetupData(data);
      setStep(2);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to start setup.');
    } finally {
      setBusy(false);
    }
  };

  const confirmEnable = async () => {
    setBusy(true);
    setError(null);
    try {
      const result = await enableTwoFactor(code.trim());
      setRecoveryCodes(result.recoveryCodes);
      setStep(3);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Invalid code. Try again.');
    } finally {
      setBusy(false);
    }
  };

  const handleDisable = async () => {
    setBusy(true);
    setError(null);
    try {
      await disableTwoFactor(disableCode.trim());
      navigate('/settings');
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Invalid code. Try again.');
    } finally {
      setBusy(false);
    }
  };

  const handleRegenerate = async () => {
    setBusy(true);
    setError(null);
    try {
      const result = await regenerateRecoveryCodes(disableCode.trim());
      setRecoveryCodes(result.recoveryCodes);
      setDisableCode('');
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Invalid code. Try again.');
    } finally {
      setBusy(false);
    }
  };

  const handleCopy = () => {
    navigator.clipboard?.writeText(recoveryCodes.join('\n')).catch(() => undefined);
    setCopied(true);
    setTimeout(() => setCopied(false), 2000);
  };

  return (
    <div className="max-w-3xl mx-auto p-8">
      <div className="mb-8">
        <Link
          to="/settings"
          className="inline-flex items-center gap-2 text-sm font-medium text-slate-500 hover:text-slate-900 transition-colors mb-4">

          <ArrowLeft className="w-4 h-4" /> Back to Settings
        </Link>
        <h1 className="text-2xl font-bold text-slate-900 flex items-center gap-2">
          <ShieldCheck className="w-6 h-6 text-red-600" />
          Two-Factor Authentication
        </h1>
        <p className="text-slate-500 mt-1">
          Add an extra layer of security to your account.
        </p>
      </div>

      {view === 'loading' &&
      <div className="bg-white border border-slate-200 rounded-xl shadow-sm p-12 flex justify-center text-slate-400">
        <Loader2 className="w-6 h-6 animate-spin" />
      </div>
      }

      {view === 'enabled' &&
      <div className="bg-white border border-slate-200 rounded-xl shadow-sm overflow-hidden">
        <div className="p-8 max-w-md mx-auto">
          <div className="w-16 h-16 bg-emerald-100 text-emerald-600 rounded-full flex items-center justify-center mx-auto mb-6">
            <ShieldCheck className="w-8 h-8" />
          </div>
          <h2 className="text-lg font-semibold text-slate-900 mb-2 text-center">
            Two-factor authentication is on
          </h2>
          <p className="text-slate-600 mb-6 text-center text-sm">
            Enter a code from your authenticator app (or a recovery code) to
            turn off 2FA or generate new recovery codes.
          </p>

          <input
            type="text"
            placeholder="000000"
            value={disableCode}
            onChange={(e) => setDisableCode(e.target.value)}
            className="w-full px-3 py-2 border border-slate-300 rounded-md shadow-sm focus:ring-red-500 focus:border-red-500 text-center text-2xl tracking-[0.3em] font-mono mb-4" />

          {error &&
          <p className="rounded-md bg-rose-50 px-3 py-2 text-sm font-medium text-rose-700 mb-4">
            {error}
          </p>
          }

          {recoveryCodes.length > 0 &&
          <RecoveryCodes codes={recoveryCodes} copied={copied} onCopy={handleCopy} />
          }

          <div className="flex flex-col gap-3">
            <button
              onClick={handleDisable}
              disabled={busy || disableCode.trim().length === 0}
              className="w-full inline-flex items-center justify-center gap-2 bg-red-600 hover:bg-red-700 disabled:bg-red-300 text-white px-4 py-2.5 rounded-md text-sm font-medium shadow-sm transition-colors">
              <ShieldOff className="w-4 h-4" /> Disable 2FA
            </button>
            <button
              onClick={handleRegenerate}
              disabled={busy || disableCode.trim().length === 0}
              className="w-full bg-white border border-slate-300 text-slate-700 hover:bg-slate-50 disabled:opacity-50 px-4 py-2.5 rounded-md text-sm font-medium shadow-sm transition-colors">
              Regenerate recovery codes
            </button>
          </div>
        </div>
      </div>
      }

      {view === 'setup' &&
      <div className="bg-white border border-slate-200 rounded-xl shadow-sm overflow-hidden">
        {/* Progress Bar */}
        <div className="flex border-b border-slate-200 bg-slate-50">
          {[1, 2, 3].map((s) =>
          <div
            key={s}
            className={`flex-1 py-3 px-4 text-sm font-medium text-center border-r border-slate-200 last:border-0 ${step >= s ? 'text-red-600 bg-red-50/50' : 'text-slate-400'}`}>

              Step {s}
            </div>
          )}
        </div>

        <div className="p-8">
          {step === 1 &&
          <div className="max-w-md mx-auto text-center">
              <div className="w-16 h-16 bg-red-100 text-red-600 rounded-full flex items-center justify-center mx-auto mb-6">
                <Smartphone className="w-8 h-8" />
              </div>
              <h2 className="text-lg font-semibold text-slate-900 mb-2">
                Get an Authenticator App
              </h2>
              <p className="text-slate-600 mb-8">
                Download and install an authenticator app like Google
                Authenticator, Authy, or 1Password on your mobile device.
              </p>
              {error &&
            <p className="rounded-md bg-rose-50 px-3 py-2 text-sm font-medium text-rose-700 mb-4">
              {error}
            </p>
            }
              <button
              onClick={startSetup}
              disabled={busy}
              className="w-full inline-flex items-center justify-center gap-2 bg-red-600 hover:bg-red-700 disabled:bg-red-300 text-white px-4 py-2.5 rounded-md text-sm font-medium shadow-sm transition-colors">

                {busy && <Loader2 className="w-4 h-4 animate-spin" />}
                I have an app ready
              </button>
            </div>
          }

          {step === 2 && setupData &&
          <div className="max-w-md mx-auto">
              <h2 className="text-lg font-semibold text-slate-900 mb-2 text-center">
                Scan the QR Code
              </h2>
              <p className="text-slate-600 mb-6 text-center text-sm">
                Open your authenticator app and scan this QR code.
              </p>

              <div className="bg-slate-100 p-4 rounded-xl flex justify-center mb-4">
                <img
                src={setupData.qrCodeDataUri}
                alt="2FA QR code"
                className="w-48 h-48 bg-white border border-slate-200 rounded-lg" />
              </div>

              <p className="text-xs text-slate-500 text-center mb-6">
                Can&apos;t scan? Enter this key manually:
                <br />
                <span className="font-mono text-slate-700 break-all">{setupData.secret}</span>
              </p>

              <div className="mb-4">
                <label className="block text-sm font-medium text-slate-700 mb-1">
                  Enter the 6-digit code from your app
                </label>
                <input
                type="text"
                placeholder="000000"
                value={code}
                onChange={(e) => setCode(e.target.value)}
                className="w-full px-3 py-2 border border-slate-300 rounded-md shadow-sm focus:ring-red-500 focus:border-red-500 text-center text-2xl tracking-[0.5em] font-mono"
                maxLength={6} />

              </div>

              {error &&
            <p className="rounded-md bg-rose-50 px-3 py-2 text-sm font-medium text-rose-700 mb-4">
              {error}
            </p>
            }

              <div className="flex gap-3">
                <button
                onClick={() => { setStep(1); setError(null); }}
                className="flex-1 bg-white border border-slate-300 text-slate-700 hover:bg-slate-50 px-4 py-2.5 rounded-md text-sm font-medium shadow-sm transition-colors">

                  Back
                </button>
                <button
                onClick={confirmEnable}
                disabled={busy || code.trim().length !== 6}
                className="flex-1 inline-flex items-center justify-center gap-2 bg-red-600 hover:bg-red-700 disabled:bg-red-300 text-white px-4 py-2.5 rounded-md text-sm font-medium shadow-sm transition-colors">

                  {busy && <Loader2 className="w-4 h-4 animate-spin" />}
                  Verify
                </button>
              </div>
            </div>
          }

          {step === 3 &&
          <div className="max-w-lg mx-auto">
              <div className="text-center mb-8">
                <div className="w-16 h-16 bg-emerald-100 text-emerald-600 rounded-full flex items-center justify-center mx-auto mb-4">
                  <CheckCircle2 className="w-8 h-8" />
                </div>
                <h2 className="text-xl font-bold text-slate-900 mb-2">
                  2FA is now enabled!
                </h2>
                <p className="text-slate-600">
                  Save these recovery codes in a secure place. You&apos;ll need them
                  if you lose access to your device.
                </p>
              </div>

              <RecoveryCodes codes={recoveryCodes} copied={copied} onCopy={handleCopy} />

              <Link
              to="/settings"
              className="block w-full text-center bg-red-600 hover:bg-red-700 text-white px-4 py-2.5 rounded-md text-sm font-medium shadow-sm transition-colors">

                Done
              </Link>
            </div>
          }
        </div>
      </div>
      }
    </div>);

}

function RecoveryCodes({ codes, copied, onCopy }: { codes: string[]; copied: boolean; onCopy: () => void }) {
  return (
    <div className="bg-slate-50 border border-slate-200 rounded-lg p-6 mb-8 relative">
      <button
        onClick={onCopy}
        className="absolute top-4 right-4 p-2 text-slate-500 hover:text-slate-700 hover:bg-slate-200 rounded-md transition-colors"
        title="Copy codes">

        {copied ?
        <CheckCircle2 className="w-4 h-4 text-emerald-600" /> :
        <Copy className="w-4 h-4" />
        }
      </button>
      <div className="grid grid-cols-2 gap-4 font-mono text-sm text-slate-700">
        {codes.map((c, i) =>
        <div key={i} className="flex items-center gap-2">
            <span className="text-slate-400 select-none">{i + 1}.</span>
            {c}
          </div>
        )}
      </div>
    </div>);

}
