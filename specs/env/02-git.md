# Ambiente — Git

> Spec **reutilizável**.

## Regras

- `git init` na criação do projeto, branch `main`.
- Commits pequenos, em **inglês**, uma linha curta, padrão Conventional Commits.
- O **push é sempre do dono do projeto**, depois da revisão. Claude nunca faz push nem configura remoto sem ser pedido.
- O repositório remoto é criado pelo dono e o endereço fica registrado no `CLAUDE.md` ou no README quando ele informar.
- Nunca commitar `.env`, banco (`*.db`), chaves ou pasta `target/`.

## Prefixos

| Prefixo | Quando |
|---|---|
| `feat:` | funcionalidade nova |
| `fix:` | correção de bug |
| `docs:` | só documentação |
| `chore:` | configuração, build, docker |
| `test:` | testes |
| `refactor:` | reorganizar sem mudar comportamento |

Exemplos: `feat: add user registration`, `fix: return 404 for missing order`, `chore: add devcontainer`.

## Antes de cada commit

1. `git status` — conferir que não há `.env` nem banco na lista.
2. Testes passando.
3. Mensagem curta e no prefixo certo.

## Fim de etapa

Working tree limpa (`git status` sem pendências) e commits da etapa listados com `git log --oneline`.
