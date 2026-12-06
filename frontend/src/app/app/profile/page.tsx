'use client';

import React, { useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { Award, ShieldCheck } from 'lucide-react';
import { apiFetch } from '@/lib/api';

interface MeResponse {
  id: string;
  fullName: string;
  email: string;
  role: string;
  verificationStatus: string;
  profile: {
    headline?: string;
    institutionOrCompany?: string;
    city?: string;
    locality?: string;
    skills?: string;
    interests?: string;
    reputationScore: number;
    showInstitution: boolean;
    showLocality: boolean;
    showMobile: boolean;
  };
}

interface ProfileForm {
  headline: string;
  institutionOrCompany: string;
  city: string;
  locality: string;
  skills: string;
  interests: string;
  showInstitution: boolean;
  showLocality: boolean;
  showMobile: boolean;
}

function ProfileEditor({ me }: { me: MeResponse }) {
  const queryClient = useQueryClient();
  const [form, setForm] = useState<ProfileForm>({
    headline: me.profile.headline ?? '',
    institutionOrCompany: me.profile.institutionOrCompany ?? '',
    city: me.profile.city ?? '',
    locality: me.profile.locality ?? '',
    skills: me.profile.skills ?? '',
    interests: me.profile.interests ?? '',
    showInstitution: me.profile.showInstitution,
    showLocality: me.profile.showLocality,
    showMobile: me.profile.showMobile,
  });

  const updateMutation = useMutation({
    mutationFn: () =>
      apiFetch('/profiles/me', {
        method: 'PUT',
        body: JSON.stringify(form),
      }),
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: ['me'] });
    },
  });

  function updateField<K extends keyof ProfileForm>(field: K, value: ProfileForm[K]) {
    setForm((current) => ({ ...current, [field]: value }));
    updateMutation.reset();
  }

  function handleSubmit(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault();
    updateMutation.mutate();
  }

  const textFields: { key: keyof Pick<ProfileForm, 'headline' | 'institutionOrCompany' | 'city' | 'locality' | 'skills' | 'interests'>; label: string }[] = [
    { key: 'headline', label: 'Headline' },
    { key: 'institutionOrCompany', label: 'Institution or company' },
    { key: 'city', label: 'City' },
    { key: 'locality', label: 'Locality' },
    { key: 'skills', label: 'Skills (comma-separated)' },
    { key: 'interests', label: 'Interests (comma-separated)' },
  ];

  const privacyFields: { key: keyof Pick<ProfileForm, 'showInstitution' | 'showLocality' | 'showMobile'>; label: string; description: string }[] = [
    {
      key: 'showInstitution',
      label: 'Show my institution or company',
      description: 'Let other members see where you study or work.',
    },
    {
      key: 'showLocality',
      label: 'Show my locality',
      description: 'Share your locality with other members.',
    },
    {
      key: 'showMobile',
      label: 'Show my mobile number',
      description: 'Allow other members to see your mobile number.',
    },
  ];

  return (
    <div className="space-y-6">
      <section className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm">
        <div className="flex flex-wrap items-start justify-between gap-4">
          <div>
            <h1 className="text-2xl font-bold text-nexora-indigo">{me.fullName}</h1>
            <p className="text-sm text-slate-600">{me.email}</p>
            <div className="mt-3 flex flex-wrap gap-2">
              <span className="inline-flex items-center gap-1 rounded-full bg-teal-50 px-3 py-1 text-xs font-semibold text-nexora-teal">
                <ShieldCheck className="h-3.5 w-3.5" /> {me.verificationStatus}
              </span>
              <span className="inline-flex items-center gap-1 rounded-full bg-amber-50 px-3 py-1 text-xs font-semibold text-amber-700">
                <Award className="h-3.5 w-3.5" /> Reputation: {me.profile.reputationScore}
              </span>
            </div>
          </div>
          <span className="rounded-lg bg-indigo-50 px-3 py-1 text-xs font-bold text-nexora-indigo">
            {me.role}
          </span>
        </div>
      </section>

      <form onSubmit={handleSubmit} className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm">
        <div>
          <h2 className="text-lg font-bold text-nexora-indigo">Your profile</h2>
          <p className="mt-1 text-sm text-slate-600">Help your community understand who you are and what you’re interested in.</p>
        </div>

        <div className="mt-5 grid gap-4 sm:grid-cols-2">
          {textFields.map(({ key, label }) => (
            <label key={key} className="block text-sm font-medium text-slate-700">
              {label}
              <input
                value={form[key]}
                onChange={(event) => updateField(key, event.target.value)}
                className="mt-1 w-full rounded-lg border border-slate-300 px-3 py-2 text-sm font-normal focus:border-nexora-indigo focus:outline-none focus:ring-2 focus:ring-indigo-100"
              />
            </label>
          ))}
        </div>

        <fieldset className="mt-6 border-t border-slate-100 pt-5">
          <legend className="text-sm font-bold text-slate-800">Privacy settings</legend>
          <p className="mt-1 text-xs text-slate-500">Choose which profile details are visible to other members.</p>
          <div className="mt-4 space-y-4">
            {privacyFields.map(({ key, label, description }) => (
              <label key={key} className="flex cursor-pointer items-start gap-3">
                <input
                  type="checkbox"
                  checked={form[key]}
                  onChange={(event) => updateField(key, event.target.checked)}
                  className="mt-0.5 h-4 w-4 rounded border-slate-300 accent-indigo-800"
                />
                <span>
                  <span className="block text-sm font-medium text-slate-700">{label}</span>
                  <span className="block text-xs text-slate-500">{description}</span>
                </span>
              </label>
            ))}
          </div>
        </fieldset>

        {updateMutation.isError && (
          <p role="alert" className="mt-4 rounded-lg border border-rose-200 bg-rose-50 px-3.5 py-2.5 text-sm text-rose-700">
            {updateMutation.error instanceof Error ? updateMutation.error.message : 'Could not save your profile.'}
          </p>
        )}
        {updateMutation.isSuccess && (
          <p role="status" className="mt-4 rounded-lg border border-teal-200 bg-teal-50 px-3.5 py-2.5 text-sm text-teal-800">
            Profile saved.
          </p>
        )}

        <button
          type="submit"
          disabled={updateMutation.isPending}
          className="mt-5 rounded-lg bg-nexora-indigo px-4 py-2 text-sm font-semibold text-white hover:bg-indigo-900 disabled:cursor-not-allowed disabled:opacity-50"
        >
          {updateMutation.isPending ? 'Saving...' : 'Save Profile'}
        </button>
      </form>
    </div>
  );
}

export default function ProfilePage() {
  const { data: me, isLoading, isError, error, refetch } = useQuery({
    queryKey: ['me'],
    queryFn: () => apiFetch<MeResponse>('/profiles/me'),
  });

  if (isLoading) {
    return <div className="p-8 text-center text-sm text-slate-500">Loading profile...</div>;
  }

  if (isError) {
    return (
      <div className="rounded-2xl border border-rose-200 bg-white p-8 text-center">
        <p role="alert" className="text-sm text-rose-700">
          {error instanceof Error ? error.message : 'Could not load your profile.'}
        </p>
        <button
          onClick={() => refetch()}
          className="mt-4 rounded-lg bg-nexora-indigo px-4 py-2 text-sm font-semibold text-white hover:bg-indigo-900"
        >
          Try again
        </button>
      </div>
    );
  }

  if (!me) {
    return <div className="p-8 text-center text-sm text-slate-500">Profile data is unavailable.</div>;
  }

  return <ProfileEditor key={me.id} me={me} />;
}
