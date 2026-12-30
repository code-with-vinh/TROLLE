import React, { useEffect, useMemo, useState } from 'react';
import { Link, useNavigate } from '@/lib/navigation';
import {
  User,
  Shield,
  ShieldCheck,
  Bell,
  Mail,
  Smartphone,
  Monitor,
  LogOut,
  ChevronRight,
  LayoutTemplate } from
'lucide-react';
import { changeEmail, changePassword, getCurrentUser, updateUserProfile, uploadAvatar } from '@/lib/api/users';
import { getSessions, logout, revokeSession } from '@/lib/api/auth';
import { getTwoFactorStatus } from '@/lib/api/twoFactor';
import { getNotificationPreferences, updateNotificationPreferences } from '@/lib/api/notifications';
import type { SessionResponse, UpdateUserProfilePayload, UserResponse } from '@/lib/api/types';

type ProfileFormState = UpdateUserProfilePayload;

type NotifChannel = 'inAppEnabled' | 'emailEnabled' | 'pushEnabled';
type NotifPref = Record<NotifChannel, boolean>;

const NOTIF_ROWS = [
{ label: 'You are assigned to a task', type: 'TASK_ASSIGNED' },
{ label: 'You are mentioned in a comment', type: 'USER_MENTIONED' },
{ label: 'A task you watch is moved', type: 'TASK_MOVED' },
{ label: 'A task is created in your board', type: 'TASK_CREATED' }];

const EMPTY_PREF: NotifPref = { inAppEnabled: false, emailEnabled: false, pushEnabled: false };

const emptyProfileForm: ProfileFormState = {
  displayName: '',
  fullName: '',
  bio: '',
  jobTitle: '',
  phoneNumber: '',
  timezone: '',
  locale: '',
};

function getDisplayName(user: UserResponse | null) {
  return user?.profile?.displayName || user?.email?.split('@')[0] || 'User';
}

function toProfileForm(user: UserResponse | null): ProfileFormState {
  if (!user) return emptyProfileForm;

  return {
    displayName: getDisplayName(user),
    fullName: user.profile?.fullName ?? '',
    bio: user.profile?.bio ?? '',
    jobTitle: user.profile?.jobTitle ?? '',
    phoneNumber: user.profile?.phoneNumber ?? '',
    timezone: user.profile?.timezone ?? Intl.DateTimeFormat().resolvedOptions().timeZone,
    locale: user.profile?.locale ?? navigator.language,
  };
}

export function Settings() {
  const navigate = useNavigate();
  const [activeTab, setActiveTab] = useState('Profile');
  const [currentUser, setCurrentUser] = useState<UserResponse | null>(null);
  const [profileForm, setProfileForm] = useState<ProfileFormState>(emptyProfileForm);
  const [passwordForm, setPasswordForm] = useState({ oldPassword: '', newPassword: '' });
  const [newEmail, setNewEmail] = useState('');
  const [loading, setLoading] = useState(true);
  const [savingProfile, setSavingProfile] = useState(false);
  const [savingPassword, setSavingPassword] = useState(false);
  const [savingEmail, setSavingEmail] = useState(false);
  const [uploadingAvatar, setUploadingAvatar] = useState(false);
  const [message, setMessage] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [sessions, setSessions] = useState<SessionResponse[]>([]);
  const [revokingSession, setRevokingSession] = useState<string | null>(null);
  const [twoFactorEnabled, setTwoFactorEnabled] = useState(false);
  const [notifPrefs, setNotifPrefs] = useState<Record<string, NotifPref>>({});
  const [notifLoading, setNotifLoading] = useState(true);
  const [notifSaving, setNotifSaving] = useState(false);
  const [notifSaved, setNotifSaved] = useState(false);
  const [notifError, setNotifError] = useState<string | null>(null);

  useEffect(() => {
    let cancelled = false;
    getNotificationPreferences().
      then((rows) => {
        if (cancelled) return;
        const next: Record<string, NotifPref> = {};
        for (const row of rows) {
          next[row.notifType] = {
            inAppEnabled: row.inAppEnabled,
            emailEnabled: row.emailEnabled,
            pushEnabled: row.pushEnabled
          };
        }
        setNotifPrefs(next);
      }).
      catch((err: Error) => {
        if (!cancelled) setNotifError(err.message);
      }).
      finally(() => {
        if (!cancelled) setNotifLoading(false);
      });
    return () => {
      cancelled = true;
    };
  }, []);

  const toggleNotif = (type: string, channel: NotifChannel) => {
    setNotifPrefs((prev) => {
      const current = prev[type] ?? EMPTY_PREF;
      return { ...prev, [type]: { ...current, [channel]: !current[channel] } };
    });
  };

  const handleSaveNotifs = async () => {
    if (notifSaving) return;
    setNotifSaving(true);
    setNotifError(null);
    try {
      await updateNotificationPreferences({
        preferences: NOTIF_ROWS.map((row) => ({
          notifType: row.type,
          ...(notifPrefs[row.type] ?? EMPTY_PREF)
        }))
      });
      setNotifSaved(true);
      setTimeout(() => setNotifSaved(false), 2000);
    } catch (err) {
      setNotifError(err instanceof Error ? err.message : 'Unable to save notification preferences.');
    } finally {
      setNotifSaving(false);
    }
  };

  const tabs = [
  {
    name: 'Profile',
    icon: User
  },
  {
    name: 'Security',
    icon: Shield
  },
  {
    name: 'Notifications',
    icon: Bell
  },
  {
    name: 'Email',
    icon: Mail
  },
  {
    name: 'Digest',
    icon: LayoutTemplate
  }];

  const avatarUrl = useMemo(() => {
    const name = encodeURIComponent(getDisplayName(currentUser));
    return currentUser?.profile?.avatarUrl || `https://ui-avatars.com/api/?name=${name}&background=fee2e2&color=b91c1c`;
  }, [currentUser]);

  useEffect(() => {
    let cancelled = false;

    getCurrentUser()
      .then((user) => {
        if (!cancelled) {
          setCurrentUser(user);
          setProfileForm(toProfileForm(user));
          setNewEmail(user.email);
          setError(null);
        }
      })
      .catch((err: Error) => {
        if (!cancelled) setError(err.message);
      })
      .finally(() => {
        if (!cancelled) setLoading(false);
      });

    return () => {
      cancelled = true;
    };
  }, []);

  useEffect(() => {
    let cancelled = false;
    getSessions()
      .then((data) => {
        if (!cancelled) setSessions(data);
      })
      .catch(() => {
        if (!cancelled) setSessions([]);
      });
    return () => {
      cancelled = true;
    };
  }, []);

  useEffect(() => {
    let cancelled = false;
    getTwoFactorStatus()
      .then((status) => {
        if (!cancelled) setTwoFactorEnabled(status.enabled);
      })
      .catch(() => {
        if (!cancelled) setTwoFactorEnabled(false);
      });
    return () => {
      cancelled = true;
    };
  }, []);

  const handleRevokeSession = async (sessionId: string) => {
    setRevokingSession(sessionId);
    const snapshot = sessions;
    setSessions((prev) => prev.filter((s) => s.id !== sessionId));
    try {
      await revokeSession(sessionId);
    } catch {
      setSessions(snapshot);
    } finally {
      setRevokingSession(null);
    }
  };

  const updateProfileField = (field: keyof ProfileFormState, value: string) => {
    setProfileForm((current) => ({ ...current, [field]: value }));
  };

  const handleSaveProfile = async () => {
    setSavingProfile(true);
    setMessage(null);
    setError(null);

    try {
      const user = await updateUserProfile(profileForm);
      setCurrentUser(user);
      setProfileForm(toProfileForm(user));
      setMessage('Profile updated successfully.');
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to update profile.');
    } finally {
      setSavingProfile(false);
    }
  };

  const handleAvatarChange = async (event: React.ChangeEvent<HTMLInputElement>) => {
    const file = event.target.files?.[0];
    if (!file) return;

    setUploadingAvatar(true);
    setMessage(null);
    setError(null);

    try {
      const user = await uploadAvatar(file);
      setCurrentUser(user);
      setProfileForm(toProfileForm(user));
      setMessage('Avatar updated successfully.');
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to upload avatar.');
    } finally {
      setUploadingAvatar(false);
      event.target.value = '';
    }
  };

  const handleChangePassword = async (e: React.FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    setSavingPassword(true);
    setMessage(null);
    setError(null);

    try {
      await changePassword(passwordForm);
      setPasswordForm({ oldPassword: '', newPassword: '' });
      setMessage('Password updated successfully.');
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to update password.');
    } finally {
      setSavingPassword(false);
    }
  };

  const handleChangeEmail = async (e: React.FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    setSavingEmail(true);
    setMessage(null);
    setError(null);

    try {
      const response = await changeEmail(newEmail);
      setMessage(response?.message ?? 'Confirmation email sent.');
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to update email.');
    } finally {
      setSavingEmail(false);
    }
  };

  const handleLogout = async () => {
    await logout();
    navigate('/login');
  };

  return (
    <div className="max-w-5xl mx-auto p-8">
      <h1 className="text-2xl font-bold text-slate-900 mb-8">
        Account Settings
      </h1>

      <div className="flex flex-col md:flex-row gap-8">
        <div className="w-full md:w-64 flex-shrink-0 space-y-1">
          {tabs.map((tab) => {
            const Icon = tab.icon;
            return (
              <button
                key={tab.name}
                onClick={() => setActiveTab(tab.name)}
                className={`w-full flex items-center gap-3 px-4 py-2.5 text-sm font-medium rounded-lg transition-colors ${activeTab === tab.name ? 'bg-red-50 text-red-700' : 'text-slate-600 hover:bg-slate-100 hover:text-slate-900'}`}>
                <Icon className="w-4 h-4" />
                {tab.name}
              </button>);
          })}
        </div>

        <div className="flex-1 bg-white border border-slate-200 rounded-xl shadow-sm overflow-hidden">
          {(message || error) &&
          <div className={`mx-6 mt-6 rounded-md px-3 py-2 text-sm font-medium ${error ? 'bg-rose-50 text-rose-700' : 'bg-emerald-50 text-emerald-700'}`}>
            {error ?? message}
          </div>
          }

          {loading &&
          <div className="p-6 text-sm text-slate-500">Loading account...</div>
          }

          {!loading && activeTab === 'Profile' &&
          <div className="p-6">
            <h2 className="text-lg font-semibold text-slate-900 mb-6">
              Public Profile
            </h2>

            <div className="flex items-center gap-6 mb-8">
              <img
                src={avatarUrl}
                alt={getDisplayName(currentUser)}
                className="w-20 h-20 rounded-full border-4 border-slate-50 object-cover" />

              <div>
                <label className="inline-flex cursor-pointer bg-white border border-slate-300 text-slate-700 hover:bg-slate-50 px-4 py-2 rounded-md text-sm font-medium shadow-sm transition-colors mb-2">
                  {uploadingAvatar ? 'Uploading...' : 'Change avatar'}
                  <input
                    type="file"
                    accept="image/*"
                    disabled={uploadingAvatar}
                    onChange={handleAvatarChange}
                    className="sr-only" />
                </label>
                <p className="text-xs text-slate-500">
                  JPG, GIF or PNG. 1MB max.
                </p>
              </div>
            </div>

            <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
              <div>
                <label className="block text-sm font-medium text-slate-700 mb-1">
                  Display Name
                </label>
                <input
                  type="text"
                  value={profileForm.displayName}
                  onChange={(e) => updateProfileField('displayName', e.target.value)}
                  className="w-full px-3 py-2 border border-slate-300 rounded-md shadow-sm focus:ring-red-500 focus:border-red-500 sm:text-sm" />
              </div>
              <div>
                <label className="block text-sm font-medium text-slate-700 mb-1">
                  Full Name
                </label>
                <input
                  type="text"
                  value={profileForm.fullName}
                  onChange={(e) => updateProfileField('fullName', e.target.value)}
                  className="w-full px-3 py-2 border border-slate-300 rounded-md shadow-sm focus:ring-red-500 focus:border-red-500 sm:text-sm" />
              </div>
              <div className="md:col-span-2">
                <label className="block text-sm font-medium text-slate-700 mb-1">
                  Bio
                </label>
                <textarea
                  rows={3}
                  value={profileForm.bio}
                  onChange={(e) => updateProfileField('bio', e.target.value)}
                  className="w-full px-3 py-2 border border-slate-300 rounded-md shadow-sm focus:ring-red-500 focus:border-red-500 sm:text-sm" />
              </div>
              <div>
                <label className="block text-sm font-medium text-slate-700 mb-1">
                  Job Title
                </label>
                <input
                  type="text"
                  value={profileForm.jobTitle}
                  onChange={(e) => updateProfileField('jobTitle', e.target.value)}
                  className="w-full px-3 py-2 border border-slate-300 rounded-md shadow-sm focus:ring-red-500 focus:border-red-500 sm:text-sm" />
              </div>
              <div>
                <label className="block text-sm font-medium text-slate-700 mb-1">
                  Phone Number
                </label>
                <input
                  type="tel"
                  value={profileForm.phoneNumber}
                  onChange={(e) => updateProfileField('phoneNumber', e.target.value)}
                  className="w-full px-3 py-2 border border-slate-300 rounded-md shadow-sm focus:ring-red-500 focus:border-red-500 sm:text-sm" />
              </div>
              <div>
                <label className="block text-sm font-medium text-slate-700 mb-1">
                  Timezone
                </label>
                <input
                  type="text"
                  value={profileForm.timezone}
                  onChange={(e) => updateProfileField('timezone', e.target.value)}
                  className="w-full px-3 py-2 border border-slate-300 rounded-md shadow-sm focus:ring-red-500 focus:border-red-500 sm:text-sm" />
              </div>
              <div>
                <label className="block text-sm font-medium text-slate-700 mb-1">
                  Locale
                </label>
                <input
                  type="text"
                  value={profileForm.locale}
                  onChange={(e) => updateProfileField('locale', e.target.value)}
                  className="w-full px-3 py-2 border border-slate-300 rounded-md shadow-sm focus:ring-red-500 focus:border-red-500 sm:text-sm" />
              </div>
            </div>

            <div className="mt-8 pt-6 border-t border-slate-200 flex justify-end">
              <button
                onClick={handleSaveProfile}
                disabled={savingProfile || !profileForm.displayName.trim()}
                className="bg-red-600 hover:bg-red-700 disabled:bg-red-300 disabled:cursor-not-allowed text-white px-4 py-2 rounded-md text-sm font-medium shadow-sm transition-colors">
                {savingProfile ? 'Saving...' : 'Save Changes'}
              </button>
            </div>
          </div>
          }

          {!loading && activeTab === 'Security' &&
          <div className="p-6">
            <h2 className="text-lg font-semibold text-slate-900 mb-6">
              Change Password
            </h2>
            <form onSubmit={handleChangePassword} className="space-y-4 max-w-md mb-10">
              <div>
                <label className="block text-sm font-medium text-slate-700 mb-1">
                  Current password
                </label>
                <input
                  type="password"
                  value={passwordForm.oldPassword}
                  onChange={(e) => setPasswordForm((current) => ({ ...current, oldPassword: e.target.value }))}
                  className="w-full px-3 py-2 border border-slate-300 rounded-md shadow-sm focus:ring-red-500 focus:border-red-500 sm:text-sm" />
              </div>
              <div>
                <label className="block text-sm font-medium text-slate-700 mb-1">
                  New password
                </label>
                <input
                  type="password"
                  value={passwordForm.newPassword}
                  onChange={(e) => setPasswordForm((current) => ({ ...current, newPassword: e.target.value }))}
                  className="w-full px-3 py-2 border border-slate-300 rounded-md shadow-sm focus:ring-red-500 focus:border-red-500 sm:text-sm" />
              </div>
              <button
                disabled={savingPassword}
                className="bg-red-600 hover:bg-red-700 disabled:bg-red-300 disabled:cursor-not-allowed text-white px-4 py-2 rounded-md text-sm font-medium shadow-sm transition-colors">
                {savingPassword ? 'Updating...' : 'Update Password'}
              </button>
            </form>

            <h2 className="text-lg font-semibold text-slate-900 mb-4 pt-6 border-t border-slate-200">
              Two-Factor Authentication
            </h2>
            <Link
              to="/settings/2fa"
              className="flex items-center justify-between p-4 border border-slate-200 rounded-lg hover:border-red-300 hover:bg-red-50/30 transition-colors group mb-10">
              <div className="flex items-center gap-4">
                <div className="p-2 bg-slate-100 rounded-full text-slate-500 group-hover:bg-red-100 group-hover:text-red-600 transition-colors">
                  <ShieldCheck className="w-5 h-5" />
                </div>
                <div>
                  <p className="text-sm font-medium text-slate-900">
                    Authenticator app
                  </p>
                  {twoFactorEnabled ?
                  <p className="text-xs text-emerald-600 font-medium mt-0.5">
                    Enabled - manage or disable
                  </p> :
                  <p className="text-xs text-rose-600 font-medium mt-0.5">
                    Not enabled - add an extra layer of security
                  </p>
                  }
                </div>
              </div>
              <ChevronRight className="w-5 h-5 text-slate-400 group-hover:text-red-600 transition-colors" />
            </Link>

            <h2 className="text-lg font-semibold text-slate-900 mb-4 pt-6 border-t border-slate-200">
              Active Sessions
            </h2>
            <div className="space-y-3">
              {sessions.length === 0 ?
              <p className="text-sm text-slate-500">No active sessions.</p> :
              sessions.map((session) => {
                const device = session.deviceInfo || 'Unknown device';
                const isMobile = /iphone|android|mobile/i.test(device);
                return (
                <div
                  key={session.id}
                  className="flex items-center justify-between p-4 border border-slate-200 rounded-lg">
                  <div className="flex items-center gap-4">
                    <div className="p-2 bg-slate-100 rounded-full text-slate-500">
                      {isMobile ?
                      <Smartphone className="w-5 h-5" /> :
                      <Monitor className="w-5 h-5" />
                      }
                    </div>
                    <div>
                      <p className="text-sm font-medium text-slate-900 truncate max-w-md">
                        {device}
                      </p>
                      <p className="text-xs text-slate-500">
                        {session.ipAddress || 'Unknown IP'}
                        {session.createdAt ? ` · Signed in ${new Date(session.createdAt).toLocaleDateString()}` : ''}
                      </p>
                    </div>
                  </div>
                  <button
                    onClick={() => handleRevokeSession(session.id)}
                    disabled={revokingSession === session.id}
                    className="text-sm text-rose-600 hover:text-rose-700 font-medium flex items-center gap-1 disabled:opacity-50">
                    <LogOut className="w-4 h-4" /> Revoke
                  </button>
                </div>
                );
              })}
            </div>

            <div className="mt-8 pt-6 border-t border-slate-200">
              <button
                onClick={handleLogout}
                className="inline-flex items-center gap-2 border border-slate-300 text-slate-700 hover:bg-slate-50 px-4 py-2 rounded-md text-sm font-medium shadow-sm transition-colors">
                <LogOut className="w-4 h-4" />
                Log out
              </button>
            </div>
          </div>
          }

          {!loading && activeTab === 'Notifications' &&
          <div className="p-6">
            <h2 className="text-lg font-semibold text-slate-900 mb-2">
              Notification Preferences
            </h2>
            <p className="text-sm text-slate-500 mb-6">
              Choose how you want to be notified about activity in your
              boards.
            </p>

            <div className="border border-slate-200 rounded-lg overflow-hidden">
              <table className="w-full text-sm text-left">
                <thead className="bg-slate-50 border-b border-slate-200 text-slate-500 font-medium">
                  <tr>
                    <th className="px-4 py-3">Activity</th>
                    <th className="px-4 py-3 text-center">In-app</th>
                    <th className="px-4 py-3 text-center">Email</th>
                    <th className="px-4 py-3 text-center">Push</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-200">
                  {NOTIF_ROWS.map((row) => {
                    const pref = notifPrefs[row.type] ?? EMPTY_PREF;
                    return (
                      <tr key={row.type}>
                        <td className="px-4 py-3 font-medium text-slate-900">
                          {row.label}
                        </td>
                        {(['inAppEnabled', 'emailEnabled', 'pushEnabled'] as NotifChannel[]).map((channel) =>
                        <td key={channel} className="px-4 py-3 text-center">
                          <input
                            type="checkbox"
                            checked={pref[channel]}
                            disabled={notifLoading}
                            onChange={() => toggleNotif(row.type, channel)}
                            className="rounded border-slate-300 text-red-600 focus:ring-red-500 disabled:opacity-50" />
                        </td>
                        )}
                      </tr>);

                  })}
                </tbody>
              </table>
            </div>

            {notifError &&
            <p className="mt-3 rounded-md bg-rose-50 px-3 py-2 text-sm font-medium text-rose-700">
              {notifError}
            </p>
            }

            <div className="flex items-center justify-end gap-3 mt-4">
              {notifSaved &&
              <span className="text-sm font-medium text-emerald-600">Saved</span>
              }
              <button
                onClick={handleSaveNotifs}
                disabled={notifLoading || notifSaving}
                className="px-4 py-2 text-sm font-semibold text-white bg-red-600 hover:bg-red-700 disabled:bg-red-300 disabled:cursor-not-allowed rounded-lg shadow-sm transition-colors">
                {notifSaving ? 'Saving…' : 'Save preferences'}
              </button>
            </div>
          </div>
          }

          {!loading && activeTab === 'Email' &&
          <div className="p-6">
            <h2 className="text-lg font-semibold text-slate-900 mb-6">
              Email Addresses
            </h2>
            <div className="flex items-center justify-between p-4 border border-slate-200 rounded-lg mb-6">
              <div>
                <p className="text-sm font-medium text-slate-900">
                  {currentUser?.email}
                </p>
                <p className="text-xs text-emerald-600 font-medium mt-0.5 flex items-center gap-1">
                  <Shield className="w-3 h-3" /> Primary {currentUser?.emailVerified ? '- Verified' : '- Unverified'}
                </p>
              </div>
            </div>

            <h3 className="text-sm font-medium text-slate-900 mb-3">
              Change email
            </h3>
            <form onSubmit={handleChangeEmail} className="flex gap-3 max-w-md">
              <input
                type="email"
                value={newEmail}
                onChange={(e) => setNewEmail(e.target.value)}
                placeholder="new@example.com"
                className="flex-1 px-3 py-2 border border-slate-300 rounded-md shadow-sm focus:ring-red-500 focus:border-red-500 sm:text-sm" />
              <button
                disabled={savingEmail}
                className="bg-white border border-slate-300 text-slate-700 hover:bg-slate-50 disabled:opacity-60 px-4 py-2 rounded-md text-sm font-medium shadow-sm transition-colors">
                {savingEmail ? 'Sending...' : 'Update'}
              </button>
            </form>
          </div>
          }

          {!loading && activeTab === 'Digest' &&
          <div className="p-6">
            <h2 className="text-lg font-semibold text-slate-900 mb-2">
              Email Digest
            </h2>
            <p className="text-sm text-slate-500 mb-6">
              Get a summary of what happened across your boards.
            </p>

            <div className="rounded-lg border border-slate-200 bg-slate-50 px-4 py-3 text-sm text-slate-600">
              Email digests are not available yet. Per-activity email
              notifications can be configured in the Notifications tab.
            </div>
          </div>
          }
        </div>
      </div>
    </div>);
}
