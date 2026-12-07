<!-- Um semestre do plano: cadeiras (★ da trilha) e "adiar" (tira deste semestre e refaz o plano). -->
<script setup lang="ts">
import type { RouteLocationRaw } from 'vue-router'
import type { PlanTerm } from '~/types/integra'

defineProps<{ term: PlanTerm, deferTo: (code: string) => RouteLocationRaw }>()
</script>

<template lang="pug">
article.integra-plan-term-card
  header.term-card-head
    h3.term-card-title {{ term.label }}{{ term.number === 1 ? ' · próximo semestre' : '' }}
    span.term-card-load {{ hours(term.hours) }} · {{ count(term.components.length, 'cadeira', 'cadeiras') }}
  ul.term-card-list
    li.term-card-item(v-for="c in term.components" :key="c.code")
      span.term-card-name
        span.plan-star(v-if="c.inTrack" title="Da sua trilha") ★
        | {{ c.name }}
      span.term-card-meta {{ c.code }} · {{ kindLabel(c) }} · {{ hours(c.workloadHours) }}
      NuxtLink.term-card-defer(:to="deferTo(c.code)" replace title="Tirar deste semestre e refazer o plano") adiar
</template>

<style>
.integra-plan-term-card {
  @apply card p-0;
  .term-card-head { @apply flex items-baseline justify-between gap-3 border-b border-line px-5 py-3; }
  .term-card-title { @apply font-semibold; }
  .term-card-load { @apply text-xs text-muted; }
  .term-card-list { @apply divide-y divide-line/70 px-5; }
  .term-card-item { @apply grid grid-cols-[1fr_auto] items-center gap-x-3 py-2.5 text-sm; }
  .term-card-meta { @apply col-start-1 text-xs text-muted; }
  .term-card-defer { @apply col-start-2 row-span-2 row-start-1 text-xs font-medium text-muted hover:text-brand hover:underline; }
  .plan-star { @apply mr-1 text-accent; }
}
</style>
