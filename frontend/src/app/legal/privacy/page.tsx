import Link from 'next/link';
import { NexoraLogo } from '@/components/NexoraLogo';

export default function PrivacyPage() {
  return (
    <div className="mx-auto max-w-3xl px-4 py-12">
      <Link href="/"><NexoraLogo /></Link>
      <h1 className="mt-8 text-3xl font-bold text-nexora-indigo">Privacy Policy (Draft)</h1>
      <p className="mt-4 text-slate-600">
        Nexora never exposes phone numbers, exact live locations, or verification documents publicly.
        Users control field-level visibility in their profile settings.
      </p>
    </div>
  );
}
