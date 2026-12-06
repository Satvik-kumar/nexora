import Link from 'next/link';
import {
  ArrowRight,
  Briefcase,
  Building2,
  CheckCircle2,
  Compass,
  GraduationCap,
  MapPin,
  MessageSquare,
  ShieldCheck,
  Sparkles,
  Users,
} from 'lucide-react';
import { NexoraLogo } from '@/components/NexoraLogo';

export default function LandingPage() {
  return (
    <div className="min-h-screen bg-nexora-bg text-slate-900">
      {/* Top Nav */}
      <header className="sticky top-0 z-40 border-b border-slate-200/80 bg-white/90 backdrop-blur">
        <div className="mx-auto flex max-w-7xl items-center justify-between px-4 py-3.5 sm:px-6 lg:px-8">
          <Link href="/">
            <NexoraLogo />
          </Link>
          <nav className="hidden items-center gap-7 text-sm font-medium text-slate-600 md:flex">
            <a href="#lobbies" className="hover:text-nexora-indigo">TriAxis Lobbies</a>
            <a href="#how-it-works" className="hover:text-nexora-indigo">How it Works</a>
            <a href="#features" className="hover:text-nexora-indigo">Features</a>
            <a href="#trust" className="hover:text-nexora-indigo">Trust & Safety</a>
          </nav>
          <div className="flex items-center gap-3">
            <Link
              href="/auth/login"
              className="rounded-lg px-4 py-2 text-sm font-semibold text-slate-700 hover:bg-slate-100"
            >
              Sign In
            </Link>
            <Link
              href="/auth/register"
              className="inline-flex items-center gap-1.5 rounded-lg bg-nexora-indigo px-4 py-2 text-sm font-semibold text-white shadow-sm hover:bg-indigo-900"
            >
              Get Started <ArrowRight className="h-4 w-4" />
            </Link>
          </div>
        </div>
      </header>

      {/* Hero */}
      <section className="relative overflow-hidden bg-gradient-to-b from-indigo-50/70 via-white to-nexora-bg py-16 sm:py-24">
        <div className="mx-auto grid max-w-7xl items-center gap-12 px-4 sm:px-6 lg:grid-cols-2 lg:px-8">
          <div>
            <div className="inline-flex items-center gap-2 rounded-full border border-indigo-200 bg-indigo-50 px-3.5 py-1 text-xs font-semibold text-nexora-indigo">
              <ShieldCheck className="h-4 w-4 text-nexora-teal" />
              Verified Members Only · TriAxis Community Network
            </div>
            <h1 className="mt-6 text-4xl font-extrabold tracking-tight text-nexora-indigo sm:text-5xl lg:text-6xl">
              Your next circle. Your next opportunity.
            </h1>
            <p className="mt-5 text-lg leading-relaxed text-slate-600">
              One trusted community to learn, connect, grow and discover opportunities. From your campus to your career and your neighbourhood.
            </p>
            <div className="mt-8 flex flex-wrap items-center gap-4">
              <Link
                href="/auth/register"
                className="inline-flex items-center gap-2 rounded-xl bg-nexora-indigo px-6 py-3.5 text-base font-semibold text-white shadow-md hover:bg-indigo-900"
              >
                Get Started <ArrowRight className="h-4 w-4" />
              </Link>
              <Link
                href="/app/explore"
                className="inline-flex items-center gap-2 rounded-xl border border-slate-300 bg-white px-6 py-3.5 text-base font-semibold text-slate-700 hover:bg-slate-50"
              >
                Explore Nexora
              </Link>
            </div>
          </div>

          {/* TriAxis Hero Visual */}
          <div className="relative rounded-2xl border border-slate-200 bg-white p-6 shadow-xl">
            <div className="grid grid-cols-2 gap-4">
              <div className="rounded-xl border border-indigo-100 bg-indigo-50/60 p-4">
                <GraduationCap className="h-6 w-6 text-nexora-indigo" />
                <h3 className="mt-2 font-bold text-nexora-indigo">Campus</h3>
                <p className="mt-1 text-xs text-slate-600">Doubts, hackathons, projects & alumni</p>
              </div>
              <div className="rounded-xl border border-violet-100 bg-violet-50/60 p-4">
                <Briefcase className="h-6 w-6 text-nexora-violet" />
                <h3 className="mt-2 font-bold text-nexora-violet">Company & Career</h3>
                <p className="mt-1 text-xs text-slate-600">Referrals, mock interviews & guidance</p>
              </div>
              <div className="rounded-xl border border-teal-100 bg-teal-50/60 p-4">
                <MapPin className="h-6 w-6 text-nexora-teal" />
                <h3 className="mt-2 font-bold text-nexora-teal">Locality Corridor</h3>
                <p className="mt-1 text-xs text-slate-600">No-broker flatmates, commute & meetups</p>
              </div>
              <div className="rounded-xl border border-sky-100 bg-sky-50/60 p-4">
                <Sparkles className="h-6 w-6 text-sky-600" />
                <h3 className="mt-2 font-bold text-sky-900">Interest & Goals</h3>
                <p className="mt-1 text-xs text-slate-600">Java, Spring Boot, DSA, GATE & more</p>
              </div>
            </div>
            <div className="mt-4 flex items-center justify-between rounded-xl bg-slate-900 px-4 py-3 text-xs text-slate-200">
              <span>Connected in one trusted profile</span>
              <span className="rounded-full bg-teal-500/20 px-2.5 py-0.5 font-semibold text-teal-300">
                Learning → Earning
              </span>
            </div>
          </div>
        </div>
      </section>

      {/* Problem */}
      <section className="border-y border-slate-200 bg-white py-16">
        <div className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8">
          <div className="max-w-2xl">
            <h2 className="text-3xl font-bold text-nexora-indigo">Why disconnected communities fail</h2>
            <p className="mt-3 text-slate-600">
              Students and young professionals juggle noisy chat groups, unverified job boards, and scattered local listings.
            </p>
          </div>
          <div className="mt-8 grid gap-4 sm:grid-cols-2 lg:grid-cols-5">
            {[
              'Noisy, unmoderated chat groups',
              'Fake opportunities & spam',
              'Zero identity trust',
              'Disconnected career networks',
              'Unverified brokered local listings',
            ].map((item) => (
              <div key={item} className="rounded-xl border border-rose-100 bg-rose-50/40 p-4 text-sm font-medium text-slate-800">
                {item}
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* Solution: 4 Lobby Types */}
      <section id="lobbies" className="py-16">
        <div className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8">
          <h2 className="text-3xl font-bold text-nexora-indigo">TriAxis Lobbies + Interest Communities</h2>
          <p className="mt-2 text-slate-600">Join multiple verified lobbies simultaneously—all in one place.</p>
          <div className="mt-10 grid gap-6 md:grid-cols-2 lg:grid-cols-4">
            {[
              { icon: GraduationCap, title: 'Campus / Institution', desc: 'College communities, student discussions, doubts, internships, and alumni networking.' },
              { icon: Building2, title: 'Company / Career', desc: 'Employee communities, referrals, mock interviews, and workplace guidance.' },
              { icon: MapPin, title: 'Locality / Corridor', desc: 'No-broker flatmates, commute carpools, study spaces, and local events.' },
              { icon: Compass, title: 'Interest / Goal', desc: 'Java, Spring Boot, DSA, GATE, CAT, UPSC, and Women in Tech.' },
            ].map((card) => (
              <div key={card.title} className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm transition hover:shadow-md">
                <card.icon className="h-8 w-8 text-nexora-violet" />
                <h3 className="mt-4 text-lg font-bold text-nexora-indigo">{card.title}</h3>
                <p className="mt-2 text-sm leading-relaxed text-slate-600">{card.desc}</p>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* How It Works */}
      <section id="how-it-works" className="border-y border-slate-200 bg-white py-16">
        <div className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8">
          <h2 className="text-3xl font-bold text-nexora-indigo">How Nexora Works</h2>
          <div className="mt-10 grid gap-6 sm:grid-cols-2 lg:grid-cols-3">
            {[
              '1. Create your account',
              '2. Verify your identity',
              '3. Discover relevant lobbies',
              '4. Connect with peers & mentors',
              '5. Find opportunities & referrals',
              '6. Grow contextual reputation',
            ].map((step) => (
              <div key={step} className="flex items-center gap-3 rounded-xl border border-slate-200 bg-slate-50 p-5 font-semibold text-slate-800">
                <CheckCircle2 className="h-5 w-5 shrink-0 text-nexora-teal" />
                <span>{step}</span>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* Features */}
      <section id="features" className="py-16">
        <div className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8">
          <h2 className="text-3xl font-bold text-nexora-indigo">Built for real outcomes</h2>
          <div className="mt-8 grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
            {[
              'Verified communities',
              'Doubt solving & accepted answers',
              'Structured referrals',
              'Events & mock interviews',
              'No-broker locality connections',
              'Career opportunities',
              'Contextual reputation',
              'Privacy & safety controls',
            ].map((feat) => (
              <div key={feat} className="flex items-center gap-2.5 rounded-xl border border-slate-200 bg-white p-4 text-sm font-semibold text-slate-800">
                <MessageSquare className="h-4 w-4 text-nexora-violet" />
                {feat}
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* Trust & Safety */}
      <section id="trust" className="bg-nexora-indigo py-16 text-white">
        <div className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8">
          <div className="flex flex-col justify-between gap-8 lg:flex-row lg:items-center">
            <div className="max-w-2xl">
              <h2 className="text-3xl font-bold">Trust, Privacy & Anti-Spam by Design</h2>
              <p className="mt-3 text-indigo-200">
                Verification documents are never public. Phone numbers and exact live locations are hidden by default.
                No-broker rules and role-based moderation keep every lobby high-signal.
              </p>
            </div>
            <div className="flex gap-4">
              <Link
                href="/auth/register"
                className="rounded-xl bg-nexora-teal px-6 py-3.5 font-semibold text-white hover:bg-teal-600"
              >
                Join Nexora
              </Link>
              <Link
                href="/auth/login"
                className="rounded-xl border border-indigo-400 px-6 py-3.5 font-semibold text-white hover:bg-indigo-900"
              >
                Sign In
              </Link>
            </div>
          </div>
        </div>
      </section>

      {/* Footer */}
      <footer className="border-t border-slate-200 bg-white py-10 text-sm text-slate-600">
        <div className="mx-auto flex max-w-7xl flex-col justify-between gap-6 px-4 sm:flex-row sm:items-center sm:px-6 lg:px-8">
          <NexoraLogo />
          <div className="flex flex-wrap gap-6">
            <Link href="/legal/guidelines" className="hover:text-nexora-indigo">Community Guidelines</Link>
            <Link href="/legal/privacy" className="hover:text-nexora-indigo">Privacy Policy</Link>
            <Link href="/legal/terms" className="hover:text-nexora-indigo">Terms of Service</Link>
          </div>
          <p className="text-xs text-slate-400">© {new Date().getFullYear()} Nexora. All rights reserved.</p>
        </div>
      </footer>
    </div>
  );
}
