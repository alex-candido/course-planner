# Manual de instruções

**Integra Universidade · Planejador de Curso**: o aluno escolhe o curso, marca o que já cursou e vê quanto falta e um plano semestre a semestre até a formatura. Sem cadastro e sem login.

## 1. O que é preciso

- **Docker** com o **Compose** (Docker Desktop no Windows/macOS; `docker` + `docker compose` no Linux).
- Portas livres: **3000** (site), **8080** (API) e **5437** (banco, opcional).

Não é preciso instalar Java, Maven, Node nem PostgreSQL: tudo roda em containers.

## 2. Como executar

Na pasta do projeto (onde está o `docker-compose.yml`):

```bash
cp .env.example .env          # no Windows (PowerShell): copy .env.example .env
docker compose up --build
```

A primeira vez demora alguns minutos (baixa as imagens e compila). Está pronto quando aparecer no log `Started CoursePlannerApplication` e o site responder.

| O quê | Endereço |
|---|---|
| Site | http://localhost:3000 |
| API (JSON) | http://localhost:8080/api/institutions |
| Documentação da API (Swagger) | http://localhost:8080/swagger-ui.html |

Na primeira subida o banco é criado e carregado com dados reais da UFC (Campus do Pici: Engenharia de Computação, Engenharia Elétrica e Engenharia de Telecomunicações).

Para parar: `Ctrl+C` e depois `docker compose down` (os dados ficam guardados para a próxima vez).

## 3. Roteiro de uso

1. **Início**: busque "ufc" (ou "fortaleza") e clique no card da **UFC**.
2. **Instituição**: escolha **Engenharia de Computação** (há filtros por campus, turno e grau).
3. **Etapa 2: o que já cursei**:
   - marque as cadeiras que você já fez (há "marcar todas" em cada semestre);
   - informe as horas de atividades (complementares, extensão);
   - o painel à direita mostra o progresso e avisa incoerências: por exemplo, marque **Cálculo II** sem **Cálculo I** e veja o alerta de pré-requisito.
   - Clique em **Ver meu plano**.
4. **Etapa 3: o plano**:
   - veja quanto falta e a formatura prevista;
   - escolha uma **trilha** (as optativas dela vêm primeiro, marcadas com ★) e a **carga** por semestre;
   - em cada semestre: **adiar** tira a cadeira dali (o que depende dela desce junto) e **+ adicionar cadeira** põe uma cadeira ali (só aparece o que tem os pré-requisitos cumpridos antes);
   - "Seus ajustes" mostra o efeito de cada mudança e o ✕ desfaz;
   - abas **Pode cursar agora**, **Bloqueadas** (com o que falta) e **Cursadas**.
   - **Salvar plano** guarda no navegador.
5. **Meus planos** (no topo): abrir, duplicar, renomear ou apagar os planos salvos.

Tudo o que o aluno escolhe fica na URL: copiar o endereço compartilha o plano.

## 4. Testes automatizados

```bash
docker compose run --rm test
```

Roda os testes do backend (JUnit + Spring Boot) numa base de testes separada.

## 5. Problemas comuns

| Sintoma | Solução |
|---|---|
| `port is already allocated` | Outra aplicação usa a porta. Troque no `.env` (`INTEGRA_WEB_PORT`, `INTEGRA_API_PORT`, `INTEGRA_DB_PORT`) e suba de novo. |
| `required variable INTEGRA_... is missing` | Falta o `.env`: rode `cp .env.example .env`. |
| Site abre mas sem instituições | A API ainda está subindo; espere o `Started CoursePlannerApplication` e recarregue. |
| Quero começar do zero | `docker compose down -v` apaga o banco; na próxima subida ele é recarregado. |

## 6. Acessar o banco (opcional)

Com o projeto no ar, conecte um cliente PostgreSQL (DBeaver, extensão do VS Code) em `localhost:5437`, banco `courseplanner`, usuário e senha `courseplanner`.
