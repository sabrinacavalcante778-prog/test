# TechFlow — Gestor de Tarefas

Sistema web básico de gerenciamento de tarefas desenvolvido em **Java (JDK 27)** com **Spring Boot 4.2.1** para o desafio da **TechFlow Solutions** (startup de logística).

## Objetivo e Escopo Inicial
Permitir acompanhar o fluxo de trabalho em tempo real e priorizar demandas críticas da operação logística por meio de um CRUD completo:
- **Criar** tarefas com título (obrigatório), descrição, prioridade (`BAIXA`, `MEDIA`, `ALTA`) e status (`A_FAZER`, `EM_PROGRESSO`, `CONCLUIDO`).
- **Listar** tarefas em tempo real pela interface web.
- **Atualizar** status e dados da tarefa diretamente na tabela.
- **Excluir** tarefas concluídas ou canceladas.
- fix: alinha versao do java no pom.xml com JDK 25 do CI

## Metodologia Ágil
O projeto utiliza **Kanban** na aba **Projects** do GitHub, dividido em três colunas:
- **A Fazer** (`To Do`)
- **Em Progresso** (`In Progress`)
- **Concluído** (`Done`)

## Estrutura de Diretórios
- `src/main/java/br/com/techflow/tarefas/model` — entidade `Tarefa` e enums `Prioridade` e `StatusTarefa`.
- `src/main/java/br/com/techflow/tarefas/repository` — `TarefaRepository` (armazenamento em memória com `ConcurrentHashMap`).
- `src/main/java/br/com/techflow/tarefas/service` — `TarefaService` (validações e regras de negócio).
- `src/main/java/br/com/techflow/tarefas/controller` — `TarefaController` (API REST em `/api/tarefas`).
- `src/main/resources/static/index.html` — interface web integrada à API via `fetch()`.
- `src/test/java/br/com/techflow/tarefas/service` — testes unitários com **JUnit 5**.
- `.github/workflows/ci.yml` — pipeline de integração contínua no **GitHub Actions**.

## Como Executar o Projeto
É necessário ter apenas o **JDK** instalado (o projeto já inclui o Maven Wrapper):

- **Windows:**
  ```cmd
  mvnw.cmd spring-boot:run
