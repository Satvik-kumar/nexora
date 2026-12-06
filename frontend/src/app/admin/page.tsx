'use client';

import React from 'react';
import Link from 'next/link';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { Shield } from 'lucide-react';
import { apiFetch } from '@/lib/api';

interface Analytics {
  totalUsers: number;
  totalLobbies: number;
  totalPosts: number;
  pendingVerifications: number;
  openReports: number;
}

interface Report {
  id: string;
  targetType: string;
  targetId: string;
  reason: string;
  details?: string;
  status: string;
  createdAt: string;
}

export default function AdminPage() {
  const queryClient = useQueryClient();
  const { data, error, isLoading } = useQuery({
    queryKey: ['admin-analytics'],
    queryFn: () => apiFetch<Analytics>('/admin/analytics'),
  });
  const reportsQuery = useQuery({
    queryKey: ['admin-reports'],
    queryFn: () => apiFetch<Report[]>('/admin/reports'),
  });
  const reviewMutation = useMutation({
    mutationFn: ({ id, status }: { id: string; status: string }) =>
      apiFetch(`/admin/reports/${id}`, {
        method: 'PATCH',
        body: JSON.stringify({ status }),
      }),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['admin-reports'] }),
  });

  return (
    <div className="min-h-screen bg-nexora-bg p-6">
      <div className="mx-auto max-w-5xl space-y-6">
        <div className="flex items-center justify-between">
          <div className="flex items-center gap-2.5">
            <Shield className="h-6 w-6 text-nexora-indigo" />
            <h1 className="text-2xl font-bold text-nexora-indigo">Admin & Moderation</h1>
          </div>
          <Link href="/app" className="text-sm font-semibold text-nexora-violet hover:underline">
            ← Back to App
          </Link>
        </div>

        {error ? (
          <div className="rounded-2xl border border-rose-200 bg-rose-50 p-6 text-sm text-rose-700">
            {error instanceof Error ? error.message : 'Could not load admin analytics.'}
          </div>
        ) : isLoading || !data ? (
          <div className="p-8 text-center text-sm text-slate-500">Loading analytics...</div>
        ) : (
          <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-5">
            {[
              { label: 'Total Users', value: data.totalUsers },
              { label: 'Lobbies', value: data.totalLobbies },
              { label: 'Posts', value: data.totalPosts },
              { label: 'Verifications', value: data.pendingVerifications },
              { label: 'Open Reports', value: data.openReports },
            ].map((stat) => (
              <div key={stat.label} className="rounded-2xl border border-slate-200 bg-white p-5 shadow-sm">
                <p className="text-xs font-semibold text-slate-500">{stat.label}</p>
                <p className="mt-2 text-3xl font-extrabold text-nexora-indigo">{stat.value}</p>
              </div>
            ))}
          </div>
        )}

        <section className="rounded-2xl border border-slate-200 bg-white p-5 shadow-sm">
          <div className="flex items-center justify-between gap-4">
            <div>
              <h2 className="text-lg font-bold text-nexora-indigo">Community reports</h2>
              <p className="mt-1 text-sm text-slate-600">Review member reports and record moderation outcomes.</p>
            </div>
            {reportsQuery.data && (
              <span className="rounded-full bg-amber-50 px-3 py-1 text-xs font-semibold text-amber-800">
                {reportsQuery.data.filter((report) => report.status === 'OPEN').length} open
              </span>
            )}
          </div>

          {reportsQuery.isLoading ? (
            <p className="mt-5 text-sm text-slate-500">Loading reports...</p>
          ) : reportsQuery.isError ? (
            <p role="alert" className="mt-5 text-sm text-rose-700">
              {reportsQuery.error instanceof Error ? reportsQuery.error.message : 'Could not load reports.'}
            </p>
          ) : reportsQuery.data?.length ? (
            <div className="mt-5 space-y-3">
              {reportsQuery.data.map((report) => (
                <article key={report.id} className="rounded-xl border border-slate-200 p-4">
                  <div className="flex flex-wrap items-start justify-between gap-3">
                    <div>
                      <p className="font-semibold text-slate-900">
                        {report.reason.replaceAll('_', ' ')} · {report.targetType.toLowerCase()}
                      </p>
                      <p className="mt-1 break-all text-xs text-slate-500">Target: {report.targetId}</p>
                      {report.details && <p className="mt-2 text-sm text-slate-600">{report.details}</p>}
                      <p className="mt-2 text-xs text-slate-400">
                        {new Date(report.createdAt).toLocaleString()}
                      </p>
                    </div>
                    <span className="rounded-full bg-indigo-50 px-3 py-1 text-xs font-semibold text-nexora-indigo">
                      {report.status}
                    </span>
                  </div>
                  {report.status !== 'RESOLVED' && report.status !== 'DISMISSED' && (
                    <div className="mt-4 flex flex-wrap gap-2">
                      {report.status === 'OPEN' && (
                        <button
                          onClick={() => reviewMutation.mutate({ id: report.id, status: 'REVIEWING' })}
                          disabled={reviewMutation.isPending}
                          className="rounded-lg border border-slate-300 px-3 py-1.5 text-xs font-semibold text-slate-700 hover:bg-slate-50 disabled:opacity-50"
                        >
                          Mark reviewing
                        </button>
                      )}
                      <button
                        onClick={() => reviewMutation.mutate({ id: report.id, status: 'RESOLVED' })}
                        disabled={reviewMutation.isPending}
                        className="rounded-lg bg-nexora-teal px-3 py-1.5 text-xs font-semibold text-white hover:bg-teal-700 disabled:opacity-50"
                      >
                        Resolve
                      </button>
                      <button
                        onClick={() => reviewMutation.mutate({ id: report.id, status: 'DISMISSED' })}
                        disabled={reviewMutation.isPending}
                        className="rounded-lg border border-slate-300 px-3 py-1.5 text-xs font-semibold text-slate-700 hover:bg-slate-50 disabled:opacity-50"
                      >
                        Dismiss
                      </button>
                    </div>
                  )}
                </article>
              ))}
            </div>
          ) : (
            <p className="mt-5 text-sm text-slate-500">There are no reports to review.</p>
          )}
          {reviewMutation.isError && (
            <p role="alert" className="mt-3 text-sm text-rose-700">
              {reviewMutation.error instanceof Error ? reviewMutation.error.message : 'Could not update report.'}
            </p>
          )}
        </section>
      </div>
    </div>
  );
}
