'use client';

import React from 'react';
import Link from 'next/link';
import { useQuery } from '@tanstack/react-query';
import { Users } from 'lucide-react';
import { apiFetch } from '@/lib/api';

interface Lobby {
  id: string;
  name: string;
  description: string;
  lobbyType: string;
  memberCount: number;
}

export default function MyLobbiesPage() {
  const { data: lobbies = [], isLoading } = useQuery({
    queryKey: ['my-lobbies'],
    queryFn: () => apiFetch<Lobby[]>('/lobbies/my'),
  });

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-nexora-indigo">My Lobbies</h1>
          <p className="text-sm text-slate-600">Communities you are currently a member of.</p>
        </div>
        <Link
          href="/app/explore"
          className="rounded-xl bg-nexora-indigo px-4 py-2 text-sm font-semibold text-white hover:bg-indigo-900"
        >
          Discover More
        </Link>
      </div>

      {isLoading ? (
        <div className="p-8 text-center text-sm text-slate-500">Loading your lobbies...</div>
      ) : lobbies.length === 0 ? (
        <div className="rounded-2xl border border-slate-200 bg-white p-8 text-center">
          <p className="text-sm text-slate-600">You haven&apos;t joined any lobbies yet.</p>
          <Link href="/app/explore" className="mt-3 inline-block text-sm font-semibold text-nexora-violet hover:underline">
            Explore Lobbies →
          </Link>
        </div>
      ) : (
        <div className="grid gap-4 md:grid-cols-2">
          {lobbies.map((l) => (
            <div key={l.id} className="rounded-2xl border border-slate-200 bg-white p-5 shadow-sm">
              <span className="rounded-full bg-indigo-50 px-2.5 py-0.5 text-xs font-semibold text-nexora-indigo">
                {l.lobbyType}
              </span>
              <h3 className="mt-3 text-lg font-bold text-slate-900">{l.name}</h3>
              <p className="mt-1 text-sm text-slate-600">{l.description}</p>
              <div className="mt-4 flex items-center gap-1.5 text-xs text-slate-500">
                <Users className="h-4 w-4" /> {l.memberCount} members
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
