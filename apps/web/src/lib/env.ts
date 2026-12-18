/** Public build-time settings from the repo-root .env / .env.local (PUBLIC_* only). */
export const env = {
  apiUrl: (import.meta.env.PUBLIC_API_URL || 'http://localhost:8787').replace(/\/$/, ''),
  supabaseUrl: import.meta.env.PUBLIC_SUPABASE_URL || '',
  supabaseAnonKey: import.meta.env.PUBLIC_SUPABASE_ANON_KEY || '',
}
