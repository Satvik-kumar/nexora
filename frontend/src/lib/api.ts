const API_BASE = process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080/api/v1';

export function getToken(): string | null {
  if (typeof window === 'undefined') return null;
  return localStorage.getItem('nexora_token');
}

export function getCurrentUserId(): string | null {
  if (typeof window === 'undefined') return null;
  const storedUser = localStorage.getItem('nexora_user');
  if (!storedUser) return null;

  try {
    const user: unknown = JSON.parse(storedUser);
    if (typeof user === 'object' && user !== null && 'id' in user && typeof user.id === 'string') {
      return user.id;
    }
  } catch {
    return null;
  }
  return null;
}

export function setSession(token: string, user: Record<string, unknown>) {
  localStorage.setItem('nexora_token', token);
  localStorage.setItem('nexora_user', JSON.stringify(user));
}

export function clearSession() {
  localStorage.removeItem('nexora_token');
  localStorage.removeItem('nexora_user');
}

export async function apiFetch<T>(path: string, options: RequestInit = {}): Promise<T> {
  const token = getToken();
  const headers: Record<string, string> = {
    'Content-Type': 'application/json',
    ...(options.headers as Record<string, string>),
  };
  if (token) {
    headers['Authorization'] = `Bearer ${token}`;
  }

  const res = await fetch(`${API_BASE}${path}`, {
    ...options,
    headers,
  });

  const json = await res.json().catch(() => ({ success: false, message: 'Invalid response' }));
  if (!res.ok || json.success === false) {
    throw new Error(json.message || `Request failed (${res.status})`);
  }
  return json.data as T;
}
