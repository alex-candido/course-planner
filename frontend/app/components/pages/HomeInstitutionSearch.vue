<!-- Busca de instituições (sigla, nome ou cidade) com os filtros de categoria e estado. -->
<script setup lang="ts">
import { Search } from '@lucide/vue'

defineProps<{ states: string[] }>()
const q = defineModel<string>('q', { required: true })
const category = defineModel<string>('category', { required: true })
const uf = defineModel<string>('uf', { required: true })

const categories = [
  { value: '', label: 'Todas' }, { value: 'federal', label: 'Federais' }, { value: 'state', label: 'Estaduais' },
  { value: 'municipal', label: 'Municipais' }, { value: 'private', label: 'Particulares' },
]
</script>

<template lang="pug">
form.integra-home-institution-search(role="search" @submit.prevent)
  .institution-search-field
    Search.institution-search-icon
    input.institution-search-input(v-model="q" type="search" placeholder="Sigla, nome ou cidade (ex.: UFC, Fortaleza)" aria-label="Buscar instituição" autocomplete="off")
  .institution-search-filters
    fieldset.institution-search-categories
      legend.sr-only Categoria administrativa
      label.chip(v-for="option in categories" :key="option.value")
        input.sr-only(v-model="category" type="radio" name="category" :value="option.value")
        span {{ option.label }}
    label.institution-search-uf
      span.sr-only Estado
      select(v-model="uf")
        option(value="") Todos os estados
        option(v-for="state in states" :key="state" :value="state") {{ state }}
</template>

<style>
.integra-home-institution-search {
  @apply space-y-4;
  .institution-search-field { @apply relative flex gap-2; }
  .institution-search-icon { @apply pointer-events-none absolute top-1/2 left-3.5 size-5 -translate-y-1/2 text-muted; }
  .institution-search-input { @apply field h-12 w-full pr-4 pl-11 text-base placeholder:text-muted/70; }
  .institution-search-filters { @apply flex flex-wrap items-center justify-between gap-3; }
  .institution-search-categories { @apply flex flex-wrap gap-2; }
  .institution-search-uf select { @apply field h-9; }
}
</style>
