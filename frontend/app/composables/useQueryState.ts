// Um parâmetro da URL como ref: ler e escrever mantém a página compartilhável (sem recarregar).
export function useQueryState(name: string) {
  const route = useRoute()
  const router = useRouter()
  return computed<string>({
    get: () => String(route.query[name] ?? ''),
    set: (value) => {
      router.replace({ query: { ...route.query, [name]: value || undefined } })
    },
  })
}
