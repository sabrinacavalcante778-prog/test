# TechFlow — Gestor de Tarefas

![CI - Build e Testes Java](https://github.com/sabrinacavalcante778-prog/test/actions/workflows/ci.yml/badge.svg)

Sistema web básico de gerenciamento de tarefas desenvolvido em **Java 25** com **Spring Boot 4.2.1** para o desafio da **TechFlow Solutions** (empresa fictícia), contratada por uma startup de logística.

> Projeto acadêmico da disciplina de Engenharia de Software — UniFECAF.

---

## 🎯 Objetivo

Permitir que gestores e equipes de logística **acompanhem o fluxo de trabalho**, **priorizem demandas críticas** e **monitorem o andamento das atividades** por meio de um sistema web com CRUD completo de tarefas.

## 📦 Escopo Inicial

- **Criar** tarefas com título (obrigatório), descrição, prioridade (`BAIXA`, `MEDIA`, `ALTA`) e status (`A_FAZER`, `EM_PROGRESSO`, `CONCLUIDO`).
- **Listar** tarefas pela interface web, com filtro por prioridade.
- **Atualizar** status e dados da tarefa diretamente na tabela.
- **Excluir** tarefas concluídas ou canceladas.
- Armazenamento das tarefas **em memória**.

**Fora do escopo:** autenticação de usuários, banco de dados relacional e relatórios.

---

## 🔄 Metodologia Ágil

O projeto utiliza **Kanban** na aba **Projects** do GitHub, complementado por práticas do Scrum (backlog priorizado e entregas incrementais). O quadro possui três colunas:

| Coluna | Significado |
|---|---|
| **A Fazer** (`To Do`) | Tarefas planejadas, ainda não iniciadas |
| **Em Progresso** (`In Progress`) | Tarefas em desenvolvimento |
| **Concluído** (`Done`) | Tarefas finalizadas, testadas e enviadas ao repositório |

Cada funcionalidade foi registrada como um card e movida entre as colunas conforme o andamento, com as entregas registradas em commits semânticos.

---

## 🛠️ Tecnologias

| Camada | Tecnologia |
|---|---|
| Linguagem | Java 25 |
| Framework | Spring Boot 4.2.1 (Spring Web MVC) |
| Build | Maven (Maven Wrapper) |
| Interface | HTML, CSS e JavaScript |
| Persistência | Memória + arquivo JSON (Jackson) |
| Testes | JUnit 5 |
| Integração Contínua | GitHub Actions |
| Gestão | GitHub Projects (Kanban) |

---

## 📁 Estrutura de Diretórios

- `src/main/java/br/com/techflow/tarefas/model` — entidade `Tarefa` e enums `Prioridade` e `StatusTarefa`.
- `src/main/java/br/com/techflow/tarefas/repository` — `TarefaRepository` (armazenamento em memória com `ConcurrentHashMap` e persistência em `tarefas.json`).
- `src/main/java/br/com/techflow/tarefas/service` — `TarefaService` (validações e regras de negócio).
- `src/main/java/br/com/techflow/tarefas/controller` — `TarefaController` (API REST em `/api/tarefas`).
- `src/main/resources/static/index.html` — interface web integrada à API via `fetch()`.
- `src/test/java/br/com/techflow/tarefas` — testes automatizados com **JUnit 5**.
- `docs/` — diagramas UML (Casos de Uso e Classes) e documentação do projeto.
- `.github/workflows/ci.yml` — pipeline de integração contínua no **GitHub Actions**.

### Arquitetura em camadas

```
Navegador (index.html)
        │  HTTP / JSON
        ▼
TarefaController  →  recebe requisições e devolve respostas HTTP
        ▼
TarefaService     →  regras de negócio e validações
        ▼
TarefaRepository  →  memória + arquivo tarefas.json
```

---

## 🚀 Como Executar o Projeto

É necessário ter apenas o **JDK 25** instalado ([download Temurin](https://adoptium.net/temurin/releases/?version=25)). O projeto já inclui o Maven Wrapper, então não é preciso instalar o Maven.

**1. Clone o repositório**
```bash
git clone https://github.com/sabrinacavalcante778-prog/test.git
cd test
```

**2. Inicie a aplicação**

- **Windows:**
  ```cmd
  mvnw.cmd spring-boot:run
  ```
- **Linux / macOS:**
  ```bash
  ./mvnw spring-boot:run
  ```

**3. Acesse no navegador:** http://localhost:8080

Para encerrar, pressione `Ctrl + C` no terminal.

---

## 🔌 API REST

| Método | Endpoint | Descrição |
|---|---|---|
| `GET` | `/api/tarefas` | Lista todas as tarefas |
| `GET` | `/api/tarefas?prioridade=ALTA` | Lista tarefas filtradas por prioridade |
| `GET` | `/api/tarefas/{id}` | Busca uma tarefa pelo ID |
| `POST` | `/api/tarefas` | Cria uma nova tarefa |
| `PUT` | `/api/tarefas/{id}` | Atualiza uma tarefa |
| `DELETE` | `/api/tarefas/{id}` | Exclui uma tarefa |

---

## 🧪 Testes Automatizados

Os testes utilizam **JUnit 5** e cobrem as quatro operações do CRUD, as regras de negócio e a persistência. Cada teste usa um **arquivo JSON temporário e isolado**, sem alterar os dados reais.

| # | Teste | O que valida |
|---|---|---|
| 1 | Criar tarefa válida | Tarefa salva com ID gerado |
| 2 | Remover espaços do título | Título salvo sem espaços extras |
| 3 | Título em branco | Rejeita o cadastro |
| 4 | Título nulo | Rejeita o cadastro e não salva nada |
| 5 | Prioridade padrão | Assume **MEDIA** quando não informada |
| 6 | Status padrão | Assume **A_FAZER** quando não informado |
| 7 | Filtro por prioridade | Retorna somente tarefas da prioridade escolhida |
| 8 | Atualizar tarefa | Altera status e prioridade corretamente |
| 9 | Excluir tarefa | Remove a tarefa existente |
| 10 | Excluir inexistente | Lança erro ao excluir tarefa que não existe |
| 11 | Persistência | Tarefas continuam salvas após reiniciar *(mudança de escopo)* |

Além deles, o teste `contextLoads` verifica se a aplicação Spring Boot inicia corretamente.

**Executar localmente:**
```bash
mvnw.cmd test      # Windows
./mvnw test        # Linux / macOS
```

---

## ⚙️ Integração Contínua (GitHub Actions)

O workflow **CI - Build e Testes Java** (`.github/workflows/ci.yml`) é executado automaticamente a cada `push` ou `pull request` na branch `main`:

1. Baixa o código do repositório;
2. Configura o JDK 25 (Temurin) com cache do Maven;
3. Compila o projeto e executa todos os testes (`./mvnw test`).

Se o código não compilar ou algum teste falhar, o workflow é marcado com ❌, impedindo que defeitos passem despercebidos.

---

## 🔀 Gestão de Mudanças

### Mudança de escopo: persistência automática em arquivo JSON

**Situação inicial:** no escopo original, as tarefas eram armazenadas **apenas em memória**. Durante os testes, identificou-se que **todas as tarefas eram perdidas a cada reinicialização** da aplicação.

**Mudança realizada:** inclusão da persistência automática no arquivo `tarefas.json`. Sempre que uma tarefa é criada, alterada ou excluída, os dados são gravados no arquivo e recarregados quando o sistema é iniciado.

**Justificativa:** o cliente precisa **acompanhar o fluxo de trabalho e monitorar o desempenho da equipe ao longo do tempo**, o que é inviável se os dados forem perdidos. A persistência em arquivo atende a essa necessidade **sem exigir a instalação de um banco de dados**, mantendo o sistema simples de executar.

**Como a mudança foi gerenciada:**
- 📌 **Kanban:** criado o card *"Persistir tarefas em arquivo JSON"*, movido de A Fazer → Em Progresso → Concluído;
- 💻 **Código:** alteração implementada em commit específico;
- 🧱 **Impacto:** graças à arquitetura em camadas, a mudança ficou **restrita ao `TarefaRepository`**. Controller, Service e interface não precisaram ser alterados;
- ✅ **Qualidade:** criado um teste automatizado específico (teste 11), e o pipeline de CI confirmou que as funcionalidades existentes continuaram funcionando.

---

## 📝 Padrão de Commits

O projeto segue o padrão de **commits semânticos**:

| Prefixo | Uso |
|---|---|
| `feat:` | Nova funcionalidade |
| `fix:` | Correção de erro |
| `test:` | Testes automatizados |
| `docs:` | Documentação |
| `ci:` | Integração contínua |

---
