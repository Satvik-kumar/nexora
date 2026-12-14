'use client';

import React, { useState } from 'react';
import Link from 'next/link';
import { useRouter } from 'next/navigation';
import { NexoraLogo } from '@/components/NexoraLogo';
import { apiFetch, setSession } from '@/lib/api';

export default function RegisterPage() {
  const router = useRouter();
  const [step, setStep] = useState<'register' | 'otp'>('register');
  const [fullName, setFullName] = useState('');
  const [email, setEmail] = useState('');
  const [mobile, setMobile] = useState('');
  const [password, setPassword] = useState('');
  const [role, setRole] = useState('STUDENT');
  const [otp, setOtp] = useState('');
  const [otpDevMode, setOtpDevMode] = useState(false);
  const [error, setError] = useState('');
  const [notice, setNotice] = useState('');
  const [loading, setLoading] = useState(false);

  async function handleRegister(e: React.FormEvent) {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      const registration = await apiFetch<{
        otpRequired: boolean;
        otpDevMode?: boolean;
        accessToken?: string;
        user?: Record<string, unknown>;
      }>('/auth/register', {
        method: 'POST',
        body: JSON.stringify({ fullName, email, mobile, password, role }),
      });
      if (!registration.otpRequired) {
        if (!registration.accessToken || !registration.user) {
          throw new Error('Registration succeeded without a sign-in session');
        }
        setSession(registration.accessToken, registration.user);
        router.push('/app');
        return;
      }
      const developmentOtp = registration.otpDevMode === true;
      setOtpDevMode(developmentOtp);
      setOtp(developmentOtp ? '123456' : '');
      setNotice(developmentOtp
        ? 'Development mode is active. Use the test code shown below.'
        : `A verification code has been sent to ${email}.`);
      setStep('otp');
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Registration failed');
    } finally {
      setLoading(false);
    }
  }

  async function handleVerifyOtp(e: React.FormEvent) {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      const data = await apiFetch<{ accessToken: string; user: Record<string, unknown> }>('/auth/verify-otp', {
        method: 'POST',
        body: JSON.stringify({ email, code: otp }),
      });
      setSession(data.accessToken, data.user);
      router.push('/app');
    } catch (err) {
      setError(err instanceof Error ? err.message : 'OTP verification failed');
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="flex min-h-screen items-center justify-center bg-nexora-bg px-4 py-10">
      <div className="w-full max-w-md rounded-2xl border border-slate-200 bg-white p-8 shadow-sm">
        <Link href="/" className="inline-block">
          <NexoraLogo />
        </Link>
        <h1 className="mt-6 text-2xl font-bold text-nexora-indigo">
          {step === 'register' ? 'Join Nexora' : 'Verify OTP'}
        </h1>
        <p className="mt-1 text-sm text-slate-600">
          {step === 'register'
            ? 'Create your Nexora account and get started.'
            : otpDevMode
              ? 'Development mode is active. Use the clearly marked test code 123456; no email or SMS is sent.'
              : 'Enter the verification code sent to your registered contact.'}
        </p>

        {error && (
          <div className="mt-4 rounded-lg border border-rose-200 bg-rose-50 px-3.5 py-2.5 text-sm text-rose-700">
            {error}
          </div>
        )}
        {notice && (
          <div className="mt-4 rounded-lg border border-emerald-200 bg-emerald-50 px-3.5 py-2.5 text-sm text-emerald-800">
            {notice}
          </div>
        )}

        {step === 'register' ? (
          <form onSubmit={handleRegister} className="mt-6 space-y-4">
            <div>
              <label htmlFor="register-full-name" className="block text-sm font-medium text-slate-700">Full Name</label>
              <input
                id="register-full-name"
                required
                autoComplete="name"
                value={fullName}
                onChange={(e) => setFullName(e.target.value)}
                className="mt-1 w-full rounded-lg border border-slate-300 px-3.5 py-2 text-sm"
              />
            </div>
            <div>
              <label htmlFor="register-email" className="block text-sm font-medium text-slate-700">Email</label>
              <input
                id="register-email"
                type="email"
                required
                autoComplete="email"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                className="mt-1 w-full rounded-lg border border-slate-300 px-3.5 py-2 text-sm"
              />
            </div>
            <div>
              <label htmlFor="register-mobile" className="block text-sm font-medium text-slate-700">Mobile Number</label>
              <input
                id="register-mobile"
                type="tel"
                required
                autoComplete="tel"
                value={mobile}
                onChange={(e) => setMobile(e.target.value)}
                className="mt-1 w-full rounded-lg border border-slate-300 px-3.5 py-2 text-sm"
              />
            </div>
            <div>
              <label htmlFor="register-role" className="block text-sm font-medium text-slate-700">Role</label>
              <select
                id="register-role"
                value={role}
                onChange={(e) => setRole(e.target.value)}
                className="mt-1 w-full rounded-lg border border-slate-300 px-3.5 py-2 text-sm"
              >
                <option value="STUDENT">Student</option>
                <option value="PROFESSIONAL">Working Professional</option>
                <option value="MENTOR">Mentor</option>
                <option value="INSTITUTION">Institution</option>
                <option value="EMPLOYER">Employer</option>
                <option value="LOCAL_PARTNER">Local Partner</option>
              </select>
            </div>
            <div>
              <label htmlFor="register-password" className="block text-sm font-medium text-slate-700">Password</label>
              <input
                id="register-password"
                type="password"
                required
                autoComplete="new-password"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                className="mt-1 w-full rounded-lg border border-slate-300 px-3.5 py-2 text-sm"
              />
            </div>
            <button
              type="submit"
              disabled={loading}
              className="w-full rounded-lg bg-nexora-indigo py-2.5 text-sm font-semibold text-white hover:bg-indigo-900"
            >
              {loading ? 'Creating account...' : 'Continue'}
            </button>
          </form>
        ) : (
          <form onSubmit={handleVerifyOtp} className="mt-6 space-y-4">
            <div>
              <label htmlFor="register-otp" className="block text-sm font-medium text-slate-700">
                {otpDevMode ? 'Test OTP Code (development only)' : 'OTP Code'}
              </label>
              <input
                id="register-otp"
                required
                inputMode="numeric"
                autoComplete="one-time-code"
                value={otp}
                onChange={(e) => setOtp(e.target.value)}
                className="mt-1 w-full rounded-lg border border-slate-300 px-3.5 py-2 text-sm"
              />
            </div>
            <button
              type="submit"
              disabled={loading}
              className="w-full rounded-lg bg-nexora-teal py-2.5 text-sm font-semibold text-white hover:bg-teal-700"
            >
              {loading ? 'Verifying...' : 'Verify & Enter Nexora'}
            </button>
          </form>
        )}

        <p className="mt-6 text-center text-sm text-slate-600">
          Already have an account?{' '}
          <Link href="/auth/login" className="font-semibold text-nexora-violet hover:underline">
            Sign in
          </Link>
        </p>
      </div>
    </div>
  );
}
