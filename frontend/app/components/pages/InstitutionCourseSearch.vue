<!-- Filtros dos cursos: busca por nome, turno, grau e campus (em botões). -->
<script setup lang="ts">
import { Search } from '@lucide/vue'

type Option = { value: string, label: string }
defineProps<{ campuses: Option[], shifts: Option[], degrees: Option[] }>()
const q = defineModel<string>('q', { required: true })
const campus = defineModel<string>('campus', { required: true })
const shift = defineModel<string>('shift', { required: true })
const degree = defineModel<string>('degree', { required: true })
</script>

<template lang="pug">
form.integra-institution-course-search(role="search" @submit.prevent)
  .course-search-row
    .course-search-field
      Search.course-search-icon.size-4
      input.course-search-input(v-model="q" type="search" placeholder="Buscar curso (ex.: engenharia)" aria-label="Buscar curso" autocomplete="off")
    label
      span.sr-only Turno
      select.course-search-select(v-model="shift")
        option(value="") Todos os turnos
        option(v-for="o in shifts" :key="o.value" :value="o.value") {{ o.label }}
    label
      span.sr-only Grau
      select.course-search-select(v-model="degree")
        option(value="") Todos os graus
        option(v-for="o in degrees" :key="o.value" :value="o.value") {{ o.label }}
  fieldset.course-search-campuses(v-if="campuses.length > 1")
    legend.sr-only Campus
    label.chip
      input.sr-only(v-model="campus" type="radio" name="campus" value="")
      span Todos os campi
    label.chip(v-for="o in campuses" :key="o.value")
      input.sr-only(v-model="campus" type="radio" name="campus" :value="o.value")
      span {{ o.label }}
</template>

<style>
.integra-institution-course-search {
  @apply space-y-3;
  .course-search-row { @apply flex flex-wrap gap-2; }
  .course-search-field { @apply relative min-w-60 flex-1; }
  .course-search-icon { @apply pointer-events-none absolute top-1/2 left-3 -translate-y-1/2 text-muted; }
  .course-search-input { @apply field h-10 w-full pl-9; }
  .course-search-select { @apply field h-10; }
  .course-search-campuses { @apply flex flex-wrap gap-2; }
}
</style>
