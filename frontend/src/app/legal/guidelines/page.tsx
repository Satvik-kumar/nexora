import Link from 'next/link';
import { NexoraLogo } from '@/components/NexoraLogo';

export default function GuidelinesPage() {
  return (
    <div className="mx-auto max-w-3xl px-4 py-12">
      <Link href="/"><NexoraLogo /></Link>
      <h1 className="mt-8 text-3xl font-bold text-nexora-indigo">Community Guidelines</h1>
      <p className="mt-4 text-slate-600">
        Be respectful, share verified opportunities, keep doubts constructive, and report any suspicious or brokered listings.
      </p>
    </div>
  );
}
