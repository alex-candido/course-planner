<!-- Contêiner centralizado na largura da página. -->
<template lang="pug">
div.integra-site-container
  slot
</template>

<style>
.integra-site-container { @apply mx-auto w-full max-w-5xl px-4 sm:px-6; }
</style>
