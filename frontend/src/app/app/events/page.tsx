'use client';

import React from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { Calendar, Users } from 'lucide-react';
import { apiFetch } from '@/lib/api';

interface EventItem {
  id: string;
  title: string;
  description: string;
  eventType: string;
  isVirtual: boolean;
  locationOrLink: string;
  eventDate: string;
  attendeeCount: number;
  capacity: number;
}

export default function EventsPage() {
  const qc = useQueryClient();
  const { data: events = [], isLoading } = useQuery({
    queryKey: ['events'],
    queryFn: () => apiFetch<EventItem[]>('/events'),
  });

  const rsvpMutation = useMutation({
    mutationFn: (id: string) => apiFetch(`/events/${id}/rsvp`, { method: 'POST' }),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['events'] }),
  });

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-nexora-indigo">Events & Meetups</h1>
        <p className="text-sm text-slate-600">Mock interviews, hackathons, study marathons, and local meetups.</p>
      </div>

      {isLoading ? (
        <div className="p-8 text-center text-sm text-slate-500">Loading events...</div>
      ) : (
        <div className="grid gap-4 md:grid-cols-2">
          {events.map((e) => (
            <div key={e.id} className="flex flex-col justify-between rounded-2xl border border-slate-200 bg-white p-5 shadow-sm">
              <div>
                <span className="rounded-full bg-violet-50 px-2.5 py-0.5 text-xs font-semibold text-nexora-violet">
                  {e.eventType} · {e.isVirtual ? 'Virtual' : 'In-Person'}
                </span>
                <h3 className="mt-3 text-lg font-bold text-slate-900">{e.title}</h3>
                <p className="mt-1.5 text-sm text-slate-600">{e.description}</p>
                <div className="mt-3 flex items-center gap-2 text-xs text-slate-500">
                  <Calendar className="h-4 w-4" /> {new Date(e.eventDate).toLocaleString()}
                </div>
              </div>
              <div className="mt-4 flex items-center justify-between border-t border-slate-100 pt-3">
                <span className="inline-flex items-center gap-1.5 text-xs text-slate-500">
                  <Users className="h-4 w-4" /> {e.attendeeCount}/{e.capacity} attending
                </span>
                <button
                  onClick={() => rsvpMutation.mutate(e.id)}
                  className="rounded-lg bg-nexora-teal px-3.5 py-1.5 text-xs font-semibold text-white hover:bg-teal-700"
                >
                  RSVP
                </button>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
