# T4 web app (Solid 2 + Tailwind 4)

Single-page app built with [Solid 2](https://v2.solidjs.com), `@solidjs/router` 2 (file routes in
`src/routes`) and Tailwind CSS 4, served as static files from Cloudflare Pages. It calls
`packages/api` through a type-safe tRPC client (`AppRouter` types come straight from the API) and
signs in with Supabase.

| Path | What lives there |
| --- | --- |
| `src/routes` | One file per page (`params/[id].tsx` → `/params/:id`) |
| `src/lib` | `trpc` client, Supabase `auth`, `theme`, `toast`, virtual-list math |
| `src/components` | Shared UI: auth forms, virtual list, toaster, theme toggle |
| `src/App.tsx` | Root layout with `<Errored>` / `<Loading>` boundaries |
| `src/Document.tsx` | HTML shell (replaces `index.html`) |

## Run

```bash
bun api     # local API on :8787, from the repo root
bun web     # http://localhost:3000
```

Settings come from the repo-root `.env.local` (`PUBLIC_API_URL`, `PUBLIC_SUPABASE_URL`,
`PUBLIC_SUPABASE_ANON_KEY`); only `PUBLIC_*` variables reach the browser. Without Supabase keys
the app runs and the auth forms say Supabase is not configured.

Checks: `bun run check-types`, `bun run test`, `bun run build` (writes `dist/client`).

## Deploy

`bun run deploy` (or the `Web` GitHub workflow on `master`) uploads `dist/client` to Cloudflare
Pages. `public/_redirects` sends every path to the SPA. In Supabase, add your site URL and
`<site>/password-reset/update-password` to the allowed redirect URLs, and set the API's
`APP_URL` secret to the site's origin for CORS.

## Solid 2 notes

Solid 2 differs from 1.x and from React; see `node_modules/solid-js/CHEATSHEET.md`. Patterns used
here: async data is a `createMemo` returning a promise, read under `<Loading>`; errors go to
`<Errored fallback={(error, reset) => …}>` where `error` is an accessor; effects split into
compute and apply; `onSettled` replaces `onMount`.
