import {
  createClient,
  type Provider,
  type Session,
  type SupabaseClient,
} from '@supabase/supabase-js'
import { createSignal } from 'solid-js'
import { env } from './env'

export class AuthNotConfiguredError extends Error {
  constructor() {
    super(
      'Supabase is not configured. Set PUBLIC_SUPABASE_URL and PUBLIC_SUPABASE_ANON_KEY in .env.local.'
    )
  }
}

/** `null` when the Supabase keys are not set: the app still runs, auth actions explain why they fail. */
export const supabase: SupabaseClient | null =
  env.supabaseUrl && env.supabaseAnonKey
    ? createClient(env.supabaseUrl, env.supabaseAnonKey, {
        auth: {
          flowType: 'pkce',
          detectSessionInUrl: true,
          persistSession: true,
          autoRefreshToken: true,
        },
      })
    : null

const [session, setSession] = createSignal<Session | null>(null)
/** Set when a password-recovery link opened the app. */
const [recovering, setRecovering] = createSignal(false)
export { recovering, session }

supabase?.auth.onAuthStateChange((event, next) => {
  setSession(next)
  if (event === 'PASSWORD_RECOVERY') setRecovering(true)
})

function client(): SupabaseClient {
  if (!supabase) throw new AuthNotConfiguredError()
  return supabase
}

/** Sent to the API as `Authorization: Bearer`; the worker verifies it as an HS256 JWT. */
export async function accessToken(): Promise<string | undefined> {
  const { data } = (await supabase?.auth.getSession()) ?? { data: { session: null } }
  return data.session?.access_token
}

export async function signIn(email: string, password: string) {
  const { error } = await client().auth.signInWithPassword({ email, password })
  if (error) throw error
}

/** Resolves `true` when the user must confirm their email before a session exists. */
export async function signUp(email: string, password: string): Promise<boolean> {
  const { data, error } = await client().auth.signUp({
    email,
    password,
    options: { emailRedirectTo: location.origin },
  })
  if (error) throw error
  return !data.session
}

/** Redirects to the provider; supabase-js finishes the PKCE exchange when the app reloads. */
export async function signInWithProvider(provider: Provider) {
  const { error } = await client().auth.signInWithOAuth({
    provider,
    options: { redirectTo: location.origin },
  })
  if (error) throw error
}

export async function sendPasswordReset(email: string) {
  const { error } = await client().auth.resetPasswordForEmail(email, {
    redirectTo: `${location.origin}/password-reset/update-password`,
  })
  if (error) throw error
}

export async function updatePassword(password: string) {
  const { error } = await client().auth.updateUser({ password })
  if (error) throw error
  setRecovering(false)
}

export async function signOut() {
  await supabase?.auth.signOut()
}
