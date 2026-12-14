# Ambiente — Container e DevContainer

> Spec **reutilizável**: não cita nada específico do projeto pizzaria. Pode ser copiada para outro projeto Java.

## Princípio

Nada é instalado no computador, só Docker e VS Code. Java, Maven, SQLite e Claude Code vivem dentro do container.

## Etapa de ambiente em duas partes

| Parte | Onde roda o Claude Code | Faz |
|---|---|---|
| **1a** | no computador (fora do container) | cria `.devcontainer/`, `docker-compose.yml`, `.env.example`, valida o Docker e commita |
| **Dono** | VS Code | abre a pasta com **Reopen in Container** (o primeiro build demora) |
| **1b** | dentro do container | roda o checklist abaixo, corrige falhas e commita |

A pasta de login do Claude Code (`~/.claude`) é montada no container para não precisar logar a cada rebuild. Da etapa 2 em diante, todo o trabalho é dentro do container.

## Peças

| Arquivo | Função |
|---|---|
| `.devcontainer/Dockerfile` | Imagem com Java 25, Maven, sqlite3, git, curl e Node (para o Claude Code) |
| `.devcontainer/devcontainer.json` | Diz ao VS Code para abrir o projeto dentro do container, extensões Java e Claude Code no terminal |
| `docker-compose.yml` | Sobe o serviço da aplicação, portas, volume do banco e `.env` |
| `.env` / `.env.example` | Variáveis reais (ignorado no git) / modelo sem segredos (versionado) |

## Variáveis do `.env`

- `.env` guarda os valores reais e fica fora do git; `.env.example` (versionado) lista só os nomes, sem valores.
- O `docker-compose.yml` repassa o `.env` ao container (`env_file`), então as variáveis ficam disponíveis para a aplicação e para o terminal (inclusive o Claude Code).
- **O `env_file` só é lido na criação do container.** Sempre que criar ou alterar uma variável no `.env` (inclusive preencher uma que estava vazia), é obrigatório **recriar o container** para a mudança valer: no VS Code, **Dev Containers: Rebuild Container** (ou, no host, `docker compose up -d --force-recreate`). Depois, confirmar dentro do container com `printenv <NOME_DA_VARIAVEL>` (ou `echo ${#VAR}` para segredo). Sem recriar, a aplicação continua vendo o valor antigo/vazio.
- Claude Code com provedor alternativo (ex.: DeepSeek, API compatível com a Anthropic) é configurado pelas variáveis no `.env`: `ANTHROPIC_BASE_URL`, `ANTHROPIC_AUTH_TOKEN`, `ANTHROPIC_MODEL`, `ANTHROPIC_SMALL_FAST_MODEL`, `DISABLE_AUTOUPDATER=1`. Assim o Claude Code já usa esse provedor dentro do container, sem configuração manual.

## Regras

- O banco SQLite fica em volume/pasta `data/` (ignorada no git), para não perder dados ao recriar o container.
- A porta da aplicação vem do `.env` (`APP_PORT`).
- O Claude Code precisa funcionar no terminal **dentro** do DevContainer, e a pasta de login dele deve persistir entre rebuilds.
- Versões (Java, Spring Boot, imagem base) são confirmadas na hora de criar, nunca assumidas de memória.
- O Spring Boot não é instalado antes: o projeto nasce com o mínimo e o Claude Code adiciona dependências quando precisar, explicando cada uma.

## Checklist de ambiente (regra 1 — rodar antes de qualquer código)

| # | Verificação | Comando de exemplo | Esperado |
|---|---|---|---|
| 1 | Docker disponível | `docker --version`, `docker compose version` | versões exibidas |
| 2 | Container sobe | `docker compose up -d` e `docker ps` | status `Up` |
| 3 | Dentro do container | `java -version` | Java 25 |
| 4 | Maven | `mvn -v` | usa Java 25 |
| 5 | SQLite | `sqlite3 --version` | versão exibida |
| 6 | Conexão com o banco | abrir `data/app.db` e rodar `SELECT 1;` | retorna `1` |
| 7 | Porta livre e mapeada | `docker port <container>` | porta do `.env` mapeada |
| 8 | Variáveis carregadas | `printenv` das chaves do `.env.example` | todas definidas |
| 9 | Claude Code | `claude --version` no terminal do container | versão exibida |

Se qualquer item falhar: parar, corrigir e repetir o checklist inteiro. Só então seguir.
