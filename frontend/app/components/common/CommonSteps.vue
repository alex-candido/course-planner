<!-- Indicador de etapas: ① Curso – ② O que já cursei – ③ Plano. -->
<script setup lang="ts">
defineProps<{ current: number }>()
const steps = ['Curso', 'O que já cursei', 'Plano']
</script>

<template lang="pug">
ol.integra-common-steps
  li.steps-item(v-for="(step, i) in steps" :key="step" :class="{ 'is-current': current === i + 1, 'is-done': current > i + 1 }")
    span.steps-number {{ i + 1 }}
    span {{ step }}
</template>

<style>
.integra-common-steps {
  @apply flex flex-wrap items-center gap-2 text-sm text-muted;
  .steps-item { @apply flex items-center gap-2; }
  .steps-item + .steps-item::before { content: ""; @apply h-px w-6 bg-line; }
  .steps-number { @apply flex size-6 items-center justify-center rounded-full border border-line bg-white text-xs font-semibold; }
  .steps-item.is-current { @apply font-semibold text-ink; }
  .steps-item.is-current .steps-number { @apply border-brand bg-brand text-white; }
  .steps-item.is-done .steps-number { @apply border-brand text-brand; }
}
</style>
