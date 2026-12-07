import { fileURLToPath } from 'node:url'
import tailwindcss from '@tailwindcss/vite'
import type { Plugin } from 'vite'

// URL interna da API (serviço "api" do docker-compose). O navegador fala só com o Nuxt, que repassa
// /api/** para o backend: front e API no mesmo domínio, sem CORS.
const apiUrl = process.env.INTEGRA_API_URL ?? 'http://api:8080'

// O Tailwind 4 compila cada <style> de componente isolado: este plugin injeta o @reference do main.css
// em todo <style> que usa @apply, então o componente escreve só o CSS (tokens e primitivas valem nele).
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
  // components/ tem só ui (shadcn), site, common e pages: o nome do componente é o nome do arquivo
  components: [{ path: '~/components', pathPrefix: false }],
  imports: { dirs: ['composables/api'] },
  vite: { plugins: [tailwindReference, tailwindcss()] },
  shadcn: { prefix: '', componentDir: './app/components/ui' },
  routeRules: {
    '/api/**': { proxy: `${apiUrl}/api/**` },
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
