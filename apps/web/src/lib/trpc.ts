import type { AppRouter } from '@t4/api/src/router'
import { createTRPCProxyClient, httpBatchLink } from '@trpc/client'
import superjson from 'superjson'
import { accessToken } from './auth'
import { env } from './env'

/** Type-safe client for packages/api; procedure inputs and outputs come from `AppRouter`. */
export const trpc = createTRPCProxyClient<AppRouter>({
  transformer: superjson,
  links: [
    httpBatchLink({
      url: `${env.apiUrl}/trpc`,
      async headers() {
        const token = await accessToken()
        return token ? { Authorization: `Bearer ${token}` } : {}
      },
    }),
  ],
})

export type Car = Awaited<ReturnType<typeof trpc.car.all.query>>[number]

export function errorMessage(error: unknown): string {
  if (error instanceof Error) return error.message
  return typeof error === 'string' ? error : 'Something went wrong'
}
