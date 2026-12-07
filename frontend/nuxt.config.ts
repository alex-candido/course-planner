import tailwindcss from '@tailwindcss/vite'
import { fileURLToPath } from 'node:url'
import type { Plugin } from 'vite'

const apiUrl = process.env.INTEGRA_API_URL ?? 'http://api:8080'

const mainCss = fileURLToPath(new URL('./app/assets/css/main.css', import.meta.url))
const tailwindReference: Plugin = {
  name: 'integra:tailwind-reference',
  enforce: 'pre',
  transform(code, id) {
    if (!/\.vue\?.*type=style/.test(id) || !code.includes('@apply') || code.includes('@reference')) return
    return { code: `@reference "${mainCss}";\n${code}`, map: null }
  },
}

export default defineNuxtConfig({
  compatibilityDate: '2026-11-01',
  devtools: { enabled: false },
  modules: ['shadcn-nuxt'],
  css: ['~/assets/css/main.css'],
  imports: { dirs: ['composables/api'] },
  typescript: { tsConfig: { vueCompilerOptions: { plugins: ['@vue/language-plugin-pug'] } } },
  vite: { plugins: [tailwindReference, tailwindcss()] },
  shadcn: { prefix: '', componentDir: './app/components/ui' },
  routeRules: {
    '/api/**': { proxy: `${apiUrl}/api/**` },
    '/institutions': { redirect: { to: '/', statusCode: 301 } },
  },
  app: {
    head: {
      htmlAttrs: { lang: 'pt-BR' },
      title: 'Integra · Planejador de Curso',
      meta: [
        { name: 'viewport', content: 'width=device-width, initial-scale=1' },
        { name: 'description', content: 'Quanto falta, o que dá para cursar agora e um plano até a formatura.' },
        { name: 'theme-color', content: '#0f4c5c' },
      ],
      link: [
        { rel: 'icon', type: 'image/svg+xml', href: '/favicon.svg' },
        { rel: 'preconnect', href: 'https://fonts.googleapis.com' },
        { rel: 'preconnect', href: 'https://fonts.gstatic.com', crossorigin: '' },
        {
          rel: 'stylesheet',
          href: 'https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&family=Space+Grotesk:wght@500;700&display=swap',
        },
      ],
    },
  },
})
