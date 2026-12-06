'use client';

import React from 'react';
import Link from 'next/link';
import { usePathname, useRouter } from 'next/navigation';
import {
  Bell,
  Briefcase,
  Calendar,
  Compass,
  Home,
  LogOut,
  Shield,
  User,
  UserPlus,
  Users,
} from 'lucide-react';
import { NexoraLogo } from '@/components/NexoraLogo';
import { clearSession } from '@/lib/api';

const navItems = [
  { href: '/app', label: 'Home', icon: Home },
  { href: '/app/explore', label: 'Explore', icon: Compass },
  { href: '/app/lobbies', label: 'My Lobbies', icon: Users },
  { href: '/app/opportunities', label: 'Opportunities', icon: Briefcase },
  { href: '/app/referrals', label: 'Referrals', icon: UserPlus },
  { href: '/app/events', label: 'Events', icon: Calendar },
  { href: '/app/profile', label: 'Profile', icon: User },
  { href: '/admin', label: 'Admin', icon: Shield },
];

export default function AppLayout({ children }: { children: React.ReactNode }) {
  const pathname = usePathname();
  const router = useRouter();

  function handleLogout() {
    clearSession();
    router.push('/auth/login');
  }

  return (
    <div className="min-h-screen bg-nexora-bg">
      {/* Top Bar */}
      <header className="sticky top-0 z-30 border-b border-slate-200 bg-white px-4 py-3 sm:px-6">
        <div className="mx-auto flex max-w-7xl items-center justify-between">
          <Link href="/app">
            <NexoraLogo />
          </Link>
          <div className="flex items-center gap-3">
            <Link
              href="/app/explore"
              className="hidden rounded-lg border border-slate-200 bg-slate-50 px-3 py-1.5 text-sm text-slate-500 sm:block"
            >
              Search lobbies, doubts, jobs...
            </Link>
            <Link href="/app/profile" className="rounded-lg p-2 text-slate-600 hover:bg-slate-100">
              <Bell className="h-5 w-5" />
            </Link>
            <button
              onClick={handleLogout}
              className="inline-flex items-center gap-1.5 rounded-lg border border-slate-200 px-3 py-1.5 text-xs font-semibold text-slate-700 hover:bg-slate-100"
            >
              <LogOut className="h-4 w-4" /> Sign out
            </button>
          </div>
        </div>
      </header>

      <div className="mx-auto flex max-w-7xl gap-6 px-4 py-6 sm:px-6">
        {/* Desktop Sidebar */}
        <aside className="hidden w-60 shrink-0 lg:block">
          <nav className="sticky top-20 space-y-1">
            {navItems.map((item) => {
              const active = pathname === item.href;
              return (
                <Link
                  key={item.href}
                  href={item.href}
                  className={`flex items-center gap-3 rounded-xl px-3.5 py-2.5 text-sm font-medium transition ${
                    active
                      ? 'bg-nexora-indigo text-white shadow-sm'
                      : 'text-slate-700 hover:bg-white hover:text-nexora-indigo'
                  }`}
                >
                  <item.icon className="h-4 w-4" />
                  {item.label}
                </Link>
              );
            })}
          </nav>
        </aside>

        {/* Main Content */}
        <main className="min-w-0 flex-1 pb-20 lg:pb-8">{children}</main>
      </div>

      {/* Mobile Bottom Nav */}
      <nav className="fixed bottom-0 left-0 right-0 z-30 flex justify-around border-t border-slate-200 bg-white py-2 lg:hidden">
        {navItems.slice(0, 5).map((item) => {
          const active = pathname === item.href;
          return (
            <Link
              key={item.href}
              href={item.href}
              className={`flex flex-col items-center gap-0.5 text-[11px] font-medium ${
                active ? 'text-nexora-indigo' : 'text-slate-500'
              }`}
            >
              <item.icon className="h-5 w-5" />
              {item.label}
            </Link>
          );
        })}
      </nav>
    </div>
  );
}
