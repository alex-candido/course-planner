# Estágio 1: instala as dependências e gera o build do Nuxt (SSR) com o bun
FROM oven/bun:1.4.5 AS build
WORKDIR /app
COPY package.json bun.lock ./
RUN bun install --frozen-lockfile
COPY . .
RUN bun run build

# Estágio 2: roda só o servidor gerado (.output)
FROM oven/bun:1.4.5
WORKDIR /app
COPY --from=build /app/.output ./.output
USER bun
EXPOSE 3000
ENV HOST=0.0.0.0 PORT=3000
CMD ["bun", ".output/server/index.mjs"]
