<!-- Barra de progresso: rótulo, "x de y h" e a barra. -->
<script setup lang="ts">
const props = defineProps<{ label: string, done: number, required: number }>()
const width = computed(() => `${percent(props.done, props.required)}%`)
</script>

<template lang="pug">
.integra-common-progress-line
  .progress-line-head
    span.progress-line-label {{ label }}
    span.progress-line-hours {{ hours(Math.min(done, required)) }} de {{ hours(required) }}
  .progress-line-track
    .progress-line-fill(:style="{ width }")
</template>

<style>
.integra-common-progress-line {
  .progress-line-head { @apply mb-1 flex justify-between text-xs; }
  .progress-line-label { @apply font-medium; }
  .progress-line-hours { @apply text-muted; }
  .progress-line-track { @apply h-2 overflow-hidden rounded-full bg-brand-soft; }
  .progress-line-fill { @apply h-full rounded-full bg-success transition-all; }
}
</style>
