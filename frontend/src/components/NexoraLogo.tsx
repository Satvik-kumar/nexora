import React from 'react';

export function NexoraLogo({ dark = false }: { dark?: boolean }) {
  return (
    <div className="flex items-center gap-2.5">
      <svg width="32" height="32" viewBox="0 0 32 32" fill="none" aria-hidden="true">
        <rect width="32" height="32" rx="8" fill="#1E1B4B" />
        <circle cx="10" cy="10" r="2.5" fill="#0D9488" />
        <circle cx="22" cy="10" r="2.5" fill="#6D28D9" />
        <circle cx="16" cy="22" r="2.5" fill="#38BDF8" />
        <path d="M12 11.2L15 20M20 11.2L17 20M12.5 10H19.5" stroke="#E2E8F0" strokeWidth="1.6" strokeLinecap="round" />
      </svg>
      <span className={`text-xl font-bold tracking-tight ${dark ? 'text-white' : 'text-nexora-indigo'}`}>
        NEXORA
      </span>
    </div>
  );
}
