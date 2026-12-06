'use client';

import React, { useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { CheckCircle2, Search, Users } from 'lucide-react';
import { apiFetch } from '@/lib/api';

interface Lobby {
  id: string;
  name: string;
  description: string;
  lobbyType: string;
  city?: string;
  verified: boolean;
  memberCount: number;
}

export default function ExplorePage() {
  const qc = useQueryClient();
  const [q, setQ] = useState('');
  const [type, setType] = useState('');

  const { data: lobbies = [], isLoading } = useQuery({
    queryKey: ['explore-lobbies', q, type],
    queryFn: () => {
      const params = new URLSearchParams();
      if (q) params.set('q', q);
      if (type) params.set('type', type);
      return apiFetch<Lobby[]>(`/lobbies?${params.toString()}`);
    },
  });

  const joinMutation = useMutation({
    mutationFn: (id: string) => apiFetch(`/lobbies/${id}/join`, { method: 'POST' }),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['explore-lobbies'] }),
  });

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-nexora-indigo">Explore Lobbies</h1>
        <p className="text-sm text-slate-600">Discover verified campus, career, locality, and interest communities.</p>
      </div>

      <div className="flex flex-col gap-3 sm:flex-row">
        <div className="relative flex-1">
          <Search className="absolute left-3 top-2.5 h-4 w-4 text-slate-400" />
          <input
            placeholder="Search lobbies by name or topic..."
            value={q}
            onChange={(e) => setQ(e.target.value)}
            className="w-full rounded-xl border border-slate-300 bg-white py-2 pl-9 pr-4 text-sm"
          />
        </div>
        <select
          value={type}
          onChange={(e) => setType(e.target.value)}
          className="rounded-xl border border-slate-300 bg-white px-4 py-2 text-sm"
        >
          <option value="">All Types</option>
          <option value="CAMPUS">Campus</option>
          <option value="COMPANY">Company / Career</option>
          <option value="LOCALITY">Locality</option>
          <option value="INTEREST">Interest / Goal</option>
        </select>
      </div>

      {isLoading ? (
        <div className="p-8 text-center text-sm text-slate-500">Searching lobbies...</div>
      ) : (
        <div className="grid gap-4 md:grid-cols-2">
          {lobbies.map((l) => (
            <div key={l.id} className="flex flex-col justify-between rounded-2xl border border-slate-200 bg-white p-5 shadow-sm">
              <div>
                <div className="flex items-center justify-between">
                  <span className="rounded-full bg-violet-50 px-2.5 py-0.5 text-xs font-semibold text-nexora-violet">
                    {l.lobbyType}
                  </span>
                  {l.verified && (
                    <span className="inline-flex items-center gap-1 text-xs font-semibold text-nexora-teal">
                      <CheckCircle2 className="h-3.5 w-3.5" /> Verified
                    </span>
                  )}
                </div>
                <h3 className="mt-3 text-lg font-bold text-slate-900">{l.name}</h3>
                <p className="mt-1.5 text-sm text-slate-600">{l.description}</p>
              </div>
              <div className="mt-4 flex items-center justify-between border-t border-slate-100 pt-3">
                <span className="inline-flex items-center gap-1.5 text-xs text-slate-500">
                  <Users className="h-4 w-4" /> {l.memberCount} members
                </span>
                <button
                  onClick={() => joinMutation.mutate(l.id)}
                  className="rounded-lg bg-nexora-indigo px-3.5 py-1.5 text-xs font-semibold text-white hover:bg-indigo-900"
                >
                  Join Lobby
                </button>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
