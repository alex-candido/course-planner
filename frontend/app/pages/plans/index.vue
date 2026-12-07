<script setup lang="ts">
import { Bookmark } from '@lucide/vue'

// Meus planos: os planos salvos neste navegador (localStorage).
useSeoMeta({ title: 'Meus planos · Integra Universidade' })
const { plans } = useSavedPlans()
</script>

<template lang="pug">
.integra-page-plans
  .plans-top
    SiteContainer
      .plans-top-inner
        SiteBreadcrumb(:items="[{ label: 'Início', to: '/' }, { label: 'Meus planos' }]")
        h1.plans-title Meus planos
        p.plans-note Ficam salvos só neste navegador. Para abrir em outro lugar, use o link do plano: ele guarda tudo.
  SiteContainer
    .plans-body
      ClientOnly
        ul.plans-list(v-if="plans.length")
          PlansSavedPlan(v-for="plan in plans" :key="plan.id" :plan="plan")
        .plans-empty(v-else)
          Bookmark.plans-empty-icon
          p.plans-empty-title Você ainda não salvou nenhum plano
          p.plans-empty-text Monte o seu plano e use "Salvar plano" para ele aparecer aqui.
          NuxtLink.btn-primary(to="/") Encontrar meu curso
</template>

<style>
.integra-page-plans {
  .plans-top { @apply border-b border-line bg-white; }
  .plans-top-inner { @apply space-y-2 py-6; }
  .plans-title { @apply mt-4 font-display text-3xl font-bold tracking-tight; }
  .plans-note { @apply text-sm text-muted; }
  .plans-body { @apply py-8; }
  .plans-list { @apply max-w-3xl space-y-4; }
  .plans-empty { @apply card flex max-w-3xl flex-col items-center gap-2 py-14 text-center; }
  .plans-empty-icon { @apply mb-2 size-10 text-blocked; }
  .plans-empty-title { @apply font-display text-lg font-bold; }
  .plans-empty-text { @apply mb-4 text-sm text-muted; }
}
</style>
