<script setup lang="ts">
// Início: banner, busca de instituições (com filtros na URL) e "Como funciona".
useSeoMeta({
  title: 'Integra Universidade · Planeje sua formatura',
  description: 'Encontre sua instituição, marque o que já cursou e receba um plano até a formatura.',
})
const { filters, filtered, states, found, update, clear } = useInstitutionSearch()
</script>

<template lang="pug">
.integra-page-home
  HomeHero
  #instituicoes
    SiteSection(title="Instituições" subtitle="Comece pela instituição onde você estuda.")
      HomeInstitutionSearch(:filters="filters" :states="states" @update="update")
      HomeInstitutionResults(:items="found" :q="filters.q" :category="filters.category" :filtered="filtered" @clear="clear" @show-category="update({ category: $event })")
  #como-funciona.integra-page-home-how
    SiteSection(title="Como funciona")
      HomeHowItWorks
</template>

<style>
.integra-page-home-how { @apply border-t border-line bg-white; }
</style>
