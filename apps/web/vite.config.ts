import tailwindcss from '@tailwindcss/vite'
import { fileRoutes } from 'filesystem-routing/vite'
import { defineConfig } from 'vitest/config'
import solid from '@solidjs/vite-plugin'

export default defineConfig({
  // Read PUBLIC_* variables from the repo-root .env / .env.local shared with the API and Expo.
  envDir: '../..',
  envPrefix: 'PUBLIC_',
  // Client mode: the plugin generates the entry around src/App.tsx (wrapped in src/Document.tsx)
  // and `vite build` prerenders the shell into a static dist/client for Cloudflare Pages.
  plugins: [
    solid({ start: true, extensions: ['.jsx', '.tsx'], diagnostics: true }),
    fileRoutes({ types: true }),
    tailwindcss(),
  ],
  server: {
    // Must match APP_URL in packages/api/.dev.vars for CORS.
    port: 3000,
  },
  test: {
    environment: 'node',
    include: ['src/**/*.test.ts'],
  },
  build: {
    target: 'esnext',
    assetsInlineLimit: 0,
  },
})
