<script setup lang="ts">
import type { InstitutionSummary } from '~/types/api'

useHead({ title: 'Integra · Planeje sua formatura' })

// o catálogo é pequeno: vem inteiro uma vez e a busca e os filtros rodam aqui, ao digitar
const { data } = await useFetch<InstitutionSummary[]>('/api/institutions', { default: () => [] })
const q = useQueryState('q')
const category = useQueryState('category')
const uf = useQueryState('uf')

const states = computed(() => [...new Set(data.value.map(i => i.state))].sort())
const found = computed(() => data.value.filter(i =>
  (!q.value || plain(`${i.acronym} ${i.name} ${i.city}`).includes(plain(q.value.trim())))
  && (!category.value || i.category === category.value)
  && (!uf.value || i.state === uf.value)))

function clear() {
  navigateTo({ query: {} }, { replace: true })
}
</script>

<template lang="pug">
.integra-page-home
  HomeHero
  #instituicoes
    SiteSection(title="Instituições" subtitle="Comece pela instituição onde você estuda.")
      HomeInstitutionSearch(v-model:q="q" v-model:category="category" v-model:uf="uf" :states="states")
      HomeInstitutionResults(:items="found" :q="q" :category="category" :filtered="!!(q || category || uf)" @clear="clear" @show-category="category = $event")
  #como-funciona.integra-page-home-how
    SiteSection(title="Como funciona")
      HomeHowItWorks
</template>

<style>
.integra-page-home-how { @apply border-t border-line bg-white; }
</style>
