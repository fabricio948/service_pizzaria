# Ambiente — Padrões de Java

> Spec **reutilizável**. Objetivo: aprender Java 25 com código simples e bem estruturado.

## Conceitos permitidos (usar exclusivamente estes no código de negócio)

| Conceito | Uso esperado |
|---|---|
| `interface` | contrato de cada service e repository |
| `record` | DTOs de entrada e saída (imutáveis) |
| Mapper | classe que converte entidade <-> DTO, escrita à mão |
| Injeção de dependência | pelo **construtor**, nunca campo com `@Autowired` |
| `BigDecimal` | todo valor em dinheiro |
| Encapsulamento / `private` | campos privados, acesso controlado |
| `default` | métodos `default` em interfaces quando fizer sentido |
| Switch expressions | `switch` com `->` retornando valor |
| `enum` com método | ex.: `Role` com `canManageCatalog()` |

Permitido como infraestrutura (não é o foco do estudo): anotações do Spring, exceções, `List`, `Optional` e `stream` simples quando deixar o código mais claro.

## Proibido

Lombok, JPA/Hibernate, MapStruct, herança profunda, classes abstratas desnecessárias, reflexão, generics complexos, código "esperto" difícil de ler.

## Arquitetura em camadas

```
controller  -> recebe HTTP, valida entrada, chama o service
service     -> regras de negócio (interface + implementação)
repository  -> SQL (interface + implementação)
mapper      -> entidade <-> DTO
dto         -> records de entrada e saída
model       -> entidades e enums
config      -> beans e configurações
exception   -> erros de domínio e handler global
```

Regras de dependência: `controller -> service -> repository`. Controller nunca fala com repository. Service nunca conhece HTTP.

## Clean code

- **Uma responsabilidade por arquivo** e por método.
- Métodos curtos, nomes que dizem o que fazem (`findByEmail`, não `get`).
- Sem número ou texto mágico: constantes ou enums.
- Sem código morto nem comentário que repete o código.
- Erros viram exceções de domínio, nunca `null` silencioso.

## Nomes e comentários

- Arquivos, pastas, classes, métodos, variáveis: **inglês**.
- Comentários: **português**, curtos, explicando o que acontece e por quê.
- SQL sempre com um comentário curto acima explicando a consulta.

## Estilo

- Classes `PascalCase`, métodos e variáveis `camelCase`, constantes `UPPER_SNAKE`.
- Pacotes em minúsculas: `com.pizzaria.<camada>`.
- Um `record` ou classe pública por arquivo.
