# Projeto — Regras de negócio

Mesmas regras do projeto de referência, adaptadas ao Java.

## Usuários

1. E-mail único. Cadastro duplicado retorna erro de conflito.
2. Senha guardada só como hash BCrypt, nunca devolvida em nenhuma resposta.
3. Todo usuário novo nasce `STAFF`. Só `ADMIN` cria categoria e produto.
4. Token JWT expira em 2 horas.
5. Login com e-mail ou senha errados devolve a mesma mensagem (não revelar qual errou).

## Categorias e produtos

6. Só `ADMIN` cria categoria e produto.
7. A categoria precisa existir antes de criar o produto.
8. Todo produto tem imagem, enviada como arquivo e salva no Cloudinary (só a URL vai ao banco).
9. Preço é `BigDecimal` no código e **centavos inteiros** no banco (`price_cents`). Conversão feita no mapper.
10. Excluir produto é **soft delete**: `disabled = true`. Pedidos antigos continuam intactos.
11. Listagem de produtos filtra por `disabled` (padrão `false`).
12. Remover uma categoria remove seus produtos e os itens ligados a eles (cascata no banco).

## Pedidos

13. Pedido nasce rascunho (`draft = true`) e aberto (`status = false`).
14. Nome do cliente é opcional na criação (vazio se não informado).
15. Só se adiciona item se o pedido existe e o produto existe e está ativo.
16. `send`: tira do rascunho (`draft = false`) e atualiza o nome do cliente.
17. `finish`: fecha o pedido (`status = true`).
18. `delete`: remove o pedido e todos os seus itens.
19. `amount` de item e número da mesa são inteiros positivos.

## Enum com método

`Role` tem o método `canManageCatalog()`: `ADMIN` retorna `true`, `STAFF` retorna `false`. Usado na verificação de permissão, no lugar de comparar texto.

## RAG

20. A pergunta é respondida **só** com o que foi recuperado do banco. Sem dado relevante, a resposta diz que não encontrou.
21. Nunca enviar senhas, hashes ou e-mails ao LLM.
