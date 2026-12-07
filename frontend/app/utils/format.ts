export function hours(value?: number) {
  return `${(value ?? 0).toLocaleString('pt-BR')} h`
}

export function count(n: number | undefined, one: string, many: string) {
  return `${n ?? 0} ${n === 1 ? one : many}`
}

export function plain(text?: string) {
  return (text ?? '').normalize('NFD').replace(/\p{M}/gu, '').toLowerCase()
}

export function percent(done = 0, required = 0) {
  return required <= 0 ? 100 : Math.floor(Math.min(done, required) * 100 / required)
}

export function kindLabel(c: { kind?: string, nature?: string }) {
  return c.kind === 'Disciplina' ? c.nature : c.kind
}
