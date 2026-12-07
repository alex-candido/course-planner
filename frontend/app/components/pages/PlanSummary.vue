<!-- Resumo: quanto falta, a barra do total, a formatura prevista e o aviso quando o plano não fecha. -->
<script setup lang="ts">
import type { PlanView } from '~/types/api'

const props = defineProps<{ plan: PlanView }>()
const total = computed(() => props.plan.progress.total)
const counted = computed(() => Math.min(total.value.doneHours, total.value.requiredHours))
const pct = computed(() => percent(total.value.doneHours, total.value.requiredHours))
const first = computed(() => props.plan.terms[0]?.label)
const warning = computed(() => {
  const { unplanned, missingElectiveHours, terms } = props.plan
  if (unplanned.length) return `O plano não fecha: ${unplanned.map(c => c.name).join(', ')} não pôde entrar (falta pré-requisito ou não coube).`
  if (missingElectiveHours > 0) return `Faltaram ${hours(missingElectiveHours)} de optativas que não couberam no plano.`
  if (terms.length >= 20) return 'O plano passou de 20 semestres; aumente a carga por semestre.'
  return null
})
</script>

<template lang="pug">
section.integra-plan-summary
  div
    p.summary-remaining Faltam {{ hours(total.requiredHours - counted) }}
    .summary-track
      .summary-fill(:style="{ width: `${pct}%` }")
    p.summary-total {{ hours(counted) }} de {{ hours(total.requiredHours) }} ({{ pct }}%)
  .summary-graduation
    template(v-if="plan.graduation")
      p.summary-graduation-title Formatura prevista: {{ plan.graduation }} ({{ count(plan.terms.length, 'semestre', 'semestres') }})
      p.summary-graduation-date Contando a partir de {{ first }}, o próximo semestre.
    p.summary-graduation-title(v-else) Você já cumpriu tudo
  p.summary-warning(v-if="warning") {{ warning }}
</template>

<style>
.integra-plan-summary {
  @apply card grid gap-5 sm:grid-cols-[1fr_auto] sm:items-center;
  .summary-remaining { @apply font-display text-3xl font-bold text-brand; }
  .summary-track { @apply mt-3 h-2.5 overflow-hidden rounded-full bg-brand-soft; }
  .summary-fill { @apply h-full rounded-full bg-success transition-all; }
  .summary-total { @apply mt-1.5 text-sm text-muted; }
  .summary-graduation { @apply rounded-lg bg-canvas px-4 py-3 sm:text-right; }
  .summary-graduation-title { @apply font-semibold; }
  .summary-graduation-date { @apply text-sm text-muted; }
  .summary-warning { @apply rounded-lg bg-accent-soft px-4 py-3 text-sm sm:col-span-2; }
}
</style>
