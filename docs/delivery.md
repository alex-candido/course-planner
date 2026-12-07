# Entrega no SOLAR

Uma pessoa da equipe envia. Checklist do que o enunciado pede:

- [ ] **Equipe** (`TEAM.txt`): nome, matrícula, papel e quem implementou o quê. Preenchido pela equipe; não invente dados.
- [ ] **Diagrama de classes**: [class-diagram.md](class-diagram.md) exportado em PNG ou PDF (cole cada bloco em https://mermaid.live → *Export*).
- [ ] **Código-fonte**: o repositório inteiro, sem `node_modules/`, `.nuxt/`, `.output/`, `backend/target/`, `backend/.m2/` e sem o `.env`. Pelo git: `git archive -o integra.zip HEAD`.
- [ ] **Manual**: [manual.md](manual.md) (pode ir em PDF junto).

Para o professor achar cada critério: [oop-criteria.md](oop-criteria.md).

## Antes de enviar

- [ ] `docker compose run --rm test` passando.
- [ ] Subir do zero seguindo o manual (`cp .env.example .env` e `docker compose up --build`) e fazer o roteiro de uso.
- [ ] Trocar os nomes provisórios de [team-plan.md](team-plan.md) pelos reais.
- [ ] Registrar com transparência, no texto da equipe, como o código foi produzido (o enunciado proíbe ChatGPT e congêneres; confirmem o combinado com o professor).
