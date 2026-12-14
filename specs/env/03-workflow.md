# Ambiente — Fluxo de trabalho por etapas

> Spec **reutilizável**.

## Ciclo de cada etapa

```
1. Ler o spec da etapa e o README.md (o que já existe e o que será usado)
2. Dizer em 2-3 linhas o que será feito
3. Implementar SÓ o escopo da etapa
4. Rodar a verificação: container sobe + testes passam
5. Atualizar o README.md (status, comandos, endpoints, dependências) e o status em `specs/project/00-overview.md`
6. git commit (prefixo em inglês)
7. Explicar em português cada arquivo criado/alterado
8. PARAR e esperar o dono revisar e fazer o git push
9. Dono confirma ("push feito") -> próxima etapa
```

## Definição de pronto (todas obrigatórias)

- [ ] Container sobe sem erro
- [ ] Testes da etapa passam
- [ ] Nenhum segredo no git (`git status` e `git diff --cached` conferidos)
- [ ] README.md atualizado com o que mudou na etapa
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
