import type { ParentProps } from 'solid-js'
import { HydrationScript } from '@solidjs/web'

// Document shell (the index.html replacement). Ships no client JS.
export default function Document(props: ParentProps) {
  return (
    <html lang='en'>
      <head>
        <meta charset='utf-8' />
        <meta name='viewport' content='width=device-width, initial-scale=1' />
        <meta name='description' content='Type-safe, full-stack starter kit for native and web.' />
        <meta name='theme-color' content='#0f172a' />
        <link rel='icon' type='image/png' href='/t4-logo.png' />
        <link rel='apple-touch-icon' href='/t4-logo.png' />
        <title>T4 App</title>
        {/* Apply the saved theme before first paint to avoid a light flash. */}
        <script
          innerHTML={`try{var t=localStorage.getItem('theme');if(t==='dark'||(t!=='light'&&matchMedia('(prefers-color-scheme: dark)').matches))document.documentElement.classList.add('dark')}catch(e){}`}
        />
        <HydrationScript />
      </head>
      <body class='min-h-dvh bg-white font-sans text-slate-900 antialiased dark:bg-slate-950 dark:text-slate-100'>
        {props.children}
      </body>
    </html>
  )
}
