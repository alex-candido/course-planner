<!-- Os "adiar" em vigor: um chip por cadeira adiada, com ✕ para desfazer, e "desfazer todas". -->
<script setup lang="ts">
import type { RouteLocationRaw } from 'vue-router'
import type { PlanView } from '~/types/integra'

const props = defineProps<{ plan: PlanView, undoTo: (skip: string) => RouteLocationRaw, undoAllTo: RouteLocationRaw }>()

// skip = CODIGO-N: a cadeira fora do semestre N do plano
const items = computed(() => {
  const names = new Map([...(props.plan.terms ?? []).flatMap(t => t.components ?? []),
    ...(props.plan.available ?? []), ...(props.plan.blocked ?? []), ...(props.plan.unplanned ?? [])]
    .map(c => [c.code, c.name]))
  return (props.plan.deferred ?? []).map((skip) => {
    const at = skip.lastIndexOf('-')
    const code = skip.slice(0, at)
    const term = Number(skip.slice(at + 1))
    const label = props.plan.terms?.find(t => t.number === term)?.label ?? `${term}º semestre do plano`
    return { skip, name: names.get(code) ?? code, label }
  })
})
</script>

<template lang="pug">
.integra-plan-deferred
  span.deferred-title Adiadas
  span.deferred-chip(v-for="item in items" :key="item.skip")
    | {{ item.name }} · fora de {{ item.label }}
    NuxtLink.deferred-undo(:to="undoTo(item.skip)" replace :aria-label="`Desfazer: ${item.name}`" title="Desfazer") ✕
  NuxtLink.deferred-undo-all(v-if="items.length > 1" :to="undoAllTo" replace) desfazer todas
</template>

<style>
.integra-plan-deferred {
  @apply -mt-2 flex flex-wrap items-center gap-2 text-sm;
  .deferred-title { @apply text-xs font-medium text-muted; }
  .deferred-chip { @apply chip gap-1.5; }
  .deferred-undo { @apply text-muted hover:text-ink; }
  .deferred-undo-all { @apply text-xs font-medium text-muted hover:text-brand hover:underline; }
}
</style>
