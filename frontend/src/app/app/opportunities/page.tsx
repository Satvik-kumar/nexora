'use client';

import React, { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { Briefcase, CheckCircle2, MapPin } from 'lucide-react';
import { apiFetch } from '@/lib/api';

interface Opportunity {
  id: string;
  title: string;
  company: string;
  opportunityType: string;
  workMode: string;
  location: string;
  experienceRange?: string;
  skills?: string;
  description: string;
  verifiedPoster: boolean;
}

export default function OpportunitiesPage() {
  const [type, setType] = useState('ALL');
  const { data: opps = [], isLoading } = useQuery({
    queryKey: ['opportunities', type],
    queryFn: () => apiFetch<Opportunity[]>(`/opportunities?type=${type}`),
  });

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-nexora-indigo">Opportunities</h1>
        <p className="text-sm text-slate-600">Verified jobs, internships, projects, and referral openings.</p>
      </div>

      <div className="flex flex-wrap gap-2">
        {['ALL', 'INTERNSHIP', 'JOB', 'REFERRAL', 'PROJECT'].map((t) => (
          <button
            key={t}
            onClick={() => setType(t)}
            className={`rounded-full px-4 py-1.5 text-xs font-semibold ${
              type === t ? 'bg-nexora-indigo text-white' : 'border border-slate-200 bg-white text-slate-600'
            }`}
          >
            {t}
          </button>
        ))}
      </div>

      {isLoading ? (
        <div className="p-8 text-center text-sm text-slate-500">Loading opportunities...</div>
      ) : (
        <div className="space-y-4">
          {opps.map((o) => (
            <div key={o.id} className="rounded-2xl border border-slate-200 bg-white p-5 shadow-sm">
              <div className="flex flex-wrap items-center justify-between gap-2">
                <span className="rounded-full bg-teal-50 px-2.5 py-0.5 text-xs font-semibold text-nexora-teal">
                  {o.opportunityType} · {o.workMode}
                </span>
                {o.verifiedPoster && (
                  <span className="inline-flex items-center gap-1 text-xs font-semibold text-nexora-teal">
                    <CheckCircle2 className="h-3.5 w-3.5" /> Verified Poster
                  </span>
                )}
              </div>
              <h3 className="mt-3 text-lg font-bold text-slate-900">{o.title}</h3>
              <div className="mt-1 flex flex-wrap items-center gap-4 text-sm text-slate-600">
                <span className="inline-flex items-center gap-1"><Briefcase className="h-4 w-4" /> {o.company}</span>
                <span className="inline-flex items-center gap-1"><MapPin className="h-4 w-4" /> {o.location}</span>
              </div>
              <p className="mt-3 text-sm text-slate-600">{o.description}</p>
              {o.skills && <p className="mt-2 text-xs font-medium text-slate-500">Skills: {o.skills}</p>}
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
