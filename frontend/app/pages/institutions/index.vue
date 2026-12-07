<script setup lang="ts">
// a lista de instituições é a página inicial
await navigateTo({ path: '/', query: useRoute().query }, { redirectCode: 301 })
</script>

<template lang="pug">
div
</template>
