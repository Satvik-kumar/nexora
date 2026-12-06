'use client';

import React, { useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { apiFetch } from '@/lib/api';

interface Referral {
  id: string;
  company: string;
  roleTitle: string;
  relevanceNote: string;
  status: string;
  createdAt: string;
}

export default function ReferralsPage() {
  const qc = useQueryClient();
  const [company, setCompany] = useState('');
  const [roleTitle, setRoleTitle] = useState('');
  const [relevanceNote, setRelevanceNote] = useState('');

  const { data: referrals = [] } = useQuery({
    queryKey: ['referrals'],
    queryFn: () => apiFetch<Referral[]>('/referrals'),
  });

  const submitMutation = useMutation({
    mutationFn: () =>
      apiFetch('/referrals', {
        method: 'POST',
        body: JSON.stringify({ company, roleTitle, relevanceNote }),
      }),
    onSuccess: () => {
      setCompany('');
      setRoleTitle('');
      setRelevanceNote('');
      qc.invalidateQueries({ queryKey: ['referrals'] });
    },
  });

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-nexora-indigo">Referral Tracker</h1>
        <p className="text-sm text-slate-600">Request structured referrals from verified alumni and peers.</p>
      </div>

      <div className="rounded-2xl border border-slate-200 bg-white p-5 shadow-sm">
        <h2 className="font-bold text-nexora-indigo">New Referral Request</h2>
        <div className="mt-3 grid gap-3 sm:grid-cols-2">
          <input
            placeholder="Company"
            value={company}
            onChange={(e) => setCompany(e.target.value)}
            className="rounded-lg border border-slate-300 px-3 py-2 text-sm"
          />
          <input
            placeholder="Role Title"
            value={roleTitle}
            onChange={(e) => setRoleTitle(e.target.value)}
            className="rounded-lg border border-slate-300 px-3 py-2 text-sm"
          />
        </div>
        <textarea
          placeholder="Why are you a strong fit? (skills, projects, links)"
          rows={2}
          value={relevanceNote}
          onChange={(e) => setRelevanceNote(e.target.value)}
          className="mt-3 w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
        />
        <button
          onClick={() => submitMutation.mutate()}
          disabled={!company || !roleTitle || !relevanceNote || submitMutation.isPending}
          className="mt-3 rounded-lg bg-nexora-indigo px-4 py-2 text-sm font-semibold text-white hover:bg-indigo-900 disabled:opacity-50"
        >
          {submitMutation.isPending ? 'Submitting...' : 'Submit Request'}
        </button>
      </div>

      <div className="space-y-3">
        {referrals.map((r) => (
          <div key={r.id} className="flex items-center justify-between rounded-2xl border border-slate-200 bg-white p-4 shadow-sm">
            <div>
              <h3 className="font-bold text-slate-900">{r.roleTitle} · {r.company}</h3>
              <p className="mt-1 text-xs text-slate-600">{r.relevanceNote}</p>
            </div>
            <span className="rounded-full bg-indigo-50 px-3 py-1 text-xs font-semibold text-nexora-indigo">
              {r.status}
            </span>
          </div>
        ))}
      </div>
    </div>
  );
}
