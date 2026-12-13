# Ambiente — Fluxo de trabalho por etapas

> Spec **reutilizável**.

## Ciclo de cada etapa

```
1. Ler o spec da etapa
2. Dizer em 2-3 linhas o que será feito
3. Implementar SÓ o escopo da etapa
4. Rodar a verificação: container sobe + testes passam
5. git commit (prefixo em inglês)
6. Explicar em português cada arquivo criado/alterado
7. PARAR e esperar o dono revisar e fazer o git push
8. Dono confirma ("push feito") -> próxima etapa
```

## Definição de pronto (todas obrigatórias)

- [ ] Container sobe sem erro
- [ ] Testes da etapa passam
- [ ] Nenhum segredo no git (`git status` e `git diff --cached` conferidos)
- [ ] Commit feito, working tree limpa
- [ ] Explicação dos arquivos entregue
- [ ] Status da etapa atualizado no `specs/project/00-overview.md`

## Proibido

- Adiantar código de etapas futuras.
- Criar vários arquivos "para ganhar tempo" sem explicar.
- Avançar sem a confirmação do push.
- Fazer `git push`.

## Formato da explicação ao final da etapa

| Arquivo | Para que serve | Por que existe agora |
|---|---|---|

Mais: dependências adicionadas (nome, função, motivo) e como testar à mão (comandos).
