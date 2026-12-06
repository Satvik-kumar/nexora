'use client';

import React, { useState } from 'react';
import Link from 'next/link';
import { useRouter } from 'next/navigation';
import { NexoraLogo } from '@/components/NexoraLogo';
import { apiFetch, setSession } from '@/lib/api';

const demoEmail = process.env.NEXT_PUBLIC_DEMO_EMAIL || 'student@nexora.dev';
const demoPassword = process.env.NEXT_PUBLIC_DEMO_PASSWORD || 'Nexora@123';
const showDemoCredentials =
  process.env.NEXT_PUBLIC_DEMO_LOGIN_ENABLED === 'true' || process.env.NODE_ENV !== 'production';

export default function LoginPage() {
  const router = useRouter();
  const [email, setEmail] = useState(showDemoCredentials ? demoEmail : '');
  const [password, setPassword] = useState(showDemoCredentials ? demoPassword : '');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  async function handleSubmit(e: React.FormEvent) {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      const data = await apiFetch<{ accessToken: string; user: Record<string, unknown> }>('/auth/login', {
        method: 'POST',
        body: JSON.stringify({ email, password }),
      });
      setSession(data.accessToken, data.user);
      router.push('/app');
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Login failed');
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="flex min-h-screen items-center justify-center bg-nexora-bg px-4">
      <div className="w-full max-w-md rounded-2xl border border-slate-200 bg-white p-8 shadow-sm">
        <Link href="/" className="inline-block">
          <NexoraLogo />
        </Link>
        <h1 className="mt-6 text-2xl font-bold text-nexora-indigo">Welcome back</h1>
        <p className="mt-1 text-sm text-slate-600">Sign in to your verified Nexora account.</p>

        {error && (
          <div className="mt-4 rounded-lg border border-rose-200 bg-rose-50 px-3.5 py-2.5 text-sm text-rose-700">
            {error}
          </div>
        )}

        <form onSubmit={handleSubmit} className="mt-6 space-y-4">
          <div>
            <label htmlFor="login-email" className="block text-sm font-medium text-slate-700">Email</label>
            <input
              id="login-email"
              type="email"
              required
              autoComplete="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              className="mt-1 w-full rounded-lg border border-slate-300 px-3.5 py-2.5 text-sm focus:border-nexora-indigo focus:outline-none"
            />
          </div>
          <div>
            <label htmlFor="login-password" className="block text-sm font-medium text-slate-700">Password</label>
            <input
              id="login-password"
              type="password"
              required
              autoComplete="current-password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              className="mt-1 w-full rounded-lg border border-slate-300 px-3.5 py-2.5 text-sm focus:border-nexora-indigo focus:outline-none"
            />
          </div>
          <button
            type="submit"
            disabled={loading}
            className="w-full rounded-lg bg-nexora-indigo py-2.5 text-sm font-semibold text-white hover:bg-indigo-900 disabled:opacity-50"
          >
            {loading ? 'Signing in...' : 'Sign In'}
          </button>
        </form>

        {showDemoCredentials && (
          <div className="mt-6 rounded-lg bg-slate-50 p-3 text-xs text-slate-600">
            <p className="font-semibold text-slate-700">Shared public demo account</p>
            <p>Email: {demoEmail}</p>
            <p>Password: {demoPassword}</p>
            <p className="mt-2">Please do not enter personal information. Demo activity is visible to other visitors.</p>
          </div>
        )}

        <p className="mt-6 text-center text-sm text-slate-600">
          New to Nexora?{' '}
          <Link href="/auth/register" className="font-semibold text-nexora-violet hover:underline">
            Create an account
          </Link>
        </p>
      </div>
    </div>
  );
}
