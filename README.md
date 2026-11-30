# Planejador de Curso

**Quanto falta para você se formar?** Escolha o seu curso de graduação, marque o que já cursou e descubra:

- quanto falta em componentes obrigatórios, optativos e atividades;
- o que você já pode cursar agora (pré-requisitos cumpridos), com filtro por trilha;
- um plano semestre a semestre até a formatura.

Funciona como uma calculadora: sem cadastro e sem login. Trabalho final de Programação Orientada a Objetos (SMD0017, UFC).

> Estado atual e próximos passos: [docs/next-steps.md](docs/next-steps.md).

## Como rodar

### Com Docker (recomendado)

Só é preciso ter o **Docker** (com o Compose).

```bash
cp .env.example .env
docker compose up --build
```

Abra http://localhost:8080.

### Sem Docker

É preciso ter o **Java 21** e um **PostgreSQL** rodando. Crie o banco, ajuste as variáveis do `.env.example`
(no `DB_URL`, troque `db` por `localhost`) e rode:

```bash
set -a; . ./.env; set +a
./mvnw spring-boot:run
```

### Desenvolvimento (editar e ver na hora)

```bash
docker compose --profile dev up db dev assets
```

Os templates Pug (`src/main/resources/templates/`) e o CSS do Tailwind (`src/main/resources/assets/app.tailwind.css`)
são recarregados sem rebuild. O CSS compilado (`static/css/app.css`) é gerado e não vai para o git.

### Testes

```bash
docker compose run --rm test
```

### Schema nos models (annotate)

No topo de cada entidade há um comentário com o schema real da tabela (colunas, índices, chaves e
checks), como a gem `annotate` do Rails. Ele é gerado a partir do banco, depois das migrations; não edite à mão.
Depois de criar uma migration, regrave com:

```bash
docker compose run --rm test mvn -B test -Dtest=SchemaAnnotationTest -Dannotate=write
```

Se algum model ficar desatualizado, a suíte de testes falha e mostra esse comando.

## Como usar

<!-- A preencher quando as telas estiverem prontas. -->

## Arquitetura

Spring Boot 4 (Java 21), PostgreSQL com migrations Flyway, páginas em Pug (spring-pug4j) e CSS com Tailwind v4.

<!-- A preencher: camadas (model, repository, service, controller) e diagrama de classes em docs/class-diagram.md. -->

## Orientação a objetos

<!-- A preencher: onde cada critério do trabalho está no código. -->
