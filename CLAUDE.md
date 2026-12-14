# CLAUDE.md — Orquestrador

API de pizzaria em **Java 25 + Spring Boot + SQLite**, tudo dentro de container Docker (DevContainer no VS Code).
Este arquivo só traz as regras principais e diz **qual spec ler em cada situação**. Detalhes ficam em `specs/`.

## Como trabalhar (regras inegociáveis)

1. **Uma etapa por vez.** Nunca criar várias etapas juntas. A etapa atual está em `specs/project/00-overview.md`.
2. **Etapa só termina** quando: container sobe, testes passam e o trabalho está commitado.
3. **Ao terminar a etapa:** commitar, explicar em português cada arquivo criado e **parar**. Só avançar depois que o Fabricio revisar e confirmar que fez o `git push`. Claude **nunca** faz push.
4. **Ambiente primeiro, código depois.** Antes de qualquer código: container, portas, Java 25, SQLite e conexão verificados (`specs/env/01-container.md`). A Etapa 1 tem duas partes: **1a** fora do container (cria os arquivos) e **1b** dentro dele (roda o checklist). Da Etapa 2 em diante, sempre dentro do container.
5. **Segredos só em `.env`** (ignorado no git). Manter `.env.example` sem valores reais.
6. **Dependências sob demanda:** adicionar só quando a etapa precisar e explicar em 1 linha o que é e por que entrou.
7. **Simples acima de tudo:** código fácil de entender, uma responsabilidade por arquivo, sem truques. Só criar arquivos previstos em `specs/project/08-structure.md`; se precisar de outro, avisar o Fabricio antes e atualizar esse arquivo.
8. **README sempre atualizado (prioridade):** antes de começar uma etapa, ler o `README.md` para saber o que já existe e o que será usado; ao terminar a etapa, atualizar o `README.md` (status, comandos, endpoints e dependências/tecnologias em uso) junto com o commit.

## Idioma

- Nomes de arquivos, pastas, classes e variáveis: **inglês**.
- Comentários no código: **português**, curtos, dizendo o que acontece.
- Commits: **inglês**, curtos, padrão `feat:`, `fix:`, `docs:`, `chore:`, `test:`, `refactor:`.
- Explicações para o Fabricio: português.

## Mapa dos specs (ler só o que a tarefa pede)

| Preciso de... | Ler |
|---|---|
| **Ambiente (reutilizável em outros projetos)** | |
| Container, DevContainer, portas, checklist | `specs/env/01-container.md` |
| Git, commits, .gitignore | `specs/env/02-git.md` |
| Fluxo de etapas e definição de pronto | `specs/env/03-workflow.md` |
| Regras de Java, camadas e clean code | `specs/env/04-java-standards.md` |
| **Projeto pizzaria** | |
| Visão geral, estrutura de pastas e etapas | `specs/project/00-overview.md` |
| Regras de negócio | `specs/project/01-business-rules.md` |
| Banco e tabelas (SQLite) | `specs/project/02-database.md` |
| Endpoints e códigos HTTP | `specs/project/03-endpoints.md` |
| Entrada/saída (DTOs) e erros | `specs/project/04-io-and-errors.md` |
| Login, JWT e permissões | `specs/project/05-auth.md` |
| Upload de imagem (Cloudinary) | `specs/project/06-cloudinary.md` |
| LLM e RAG | `specs/project/07-llm-rag.md` |
| Fluxo da requisição e responsabilidade de cada arquivo/pasta | `specs/project/08-structure.md` |

## Ao final do projeto

Gerar `Dicas.md` e `Contexto.md` do novo projeto, no mesmo formato dos arquivos de referência do projeto antigo (TypeScript).
