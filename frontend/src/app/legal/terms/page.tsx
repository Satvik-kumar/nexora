import Link from 'next/link';
import { NexoraLogo } from '@/components/NexoraLogo';

export default function TermsPage() {
  return (
    <div className="mx-auto max-w-3xl px-4 py-12">
      <Link href="/"><NexoraLogo /></Link>
      <h1 className="mt-8 text-3xl font-bold text-nexora-indigo">Terms of Service (Draft)</h1>
      <p className="mt-4 text-slate-600">
        Members must provide accurate identity information, respect no-broker locality rules, and refrain from spam or impersonation.
      </p>
    </div>
  );
}
