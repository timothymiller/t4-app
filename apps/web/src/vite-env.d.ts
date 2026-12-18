/// <reference types="vite/client" />
/// <reference types="../file-routes.d.ts" />

interface ImportMetaEnv {
  readonly PUBLIC_API_URL?: string
  readonly PUBLIC_SUPABASE_URL?: string
  readonly PUBLIC_SUPABASE_ANON_KEY?: string
  readonly PUBLIC_METADATA_NAME?: string
  readonly PUBLIC_METADATA_DESCRIPTION?: string
}
