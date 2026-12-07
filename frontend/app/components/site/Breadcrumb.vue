<!-- Trilha (Início › UFC › ...): todo item é link, menos o último, que é a página atual. -->
<script setup lang="ts">
import type { RouteLocationRaw } from 'vue-router'

defineProps<{ items: { label: string, to?: RouteLocationRaw }[] }>()
</script>

<template lang="pug">
nav.integra-site-breadcrumb(aria-label="Trilha")
  ol.breadcrumb-list
    li.breadcrumb-item(v-for="item in items" :key="item.label")
      NuxtLink.breadcrumb-link(v-if="item.to" :to="item.to") {{ item.label }}
      span.breadcrumb-current(v-else aria-current="page") {{ item.label }}
</template>

<style>
.integra-site-breadcrumb {
  @apply text-sm;
  .breadcrumb-list { @apply flex flex-wrap items-center gap-1.5 text-muted; }
  .breadcrumb-item + .breadcrumb-item::before { content: "›"; @apply mr-1.5 text-line; }
  .breadcrumb-link { @apply hover:text-brand hover:underline; }
  .breadcrumb-current { @apply font-medium text-ink; }
}
</style>
