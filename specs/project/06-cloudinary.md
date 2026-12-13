# Projeto — Cloudinary (imagens de produto)

## Papel

Guardar a imagem do produto na nuvem. O banco guarda só a URL (`products.banner`).

## Variáveis no `.env`

```env
CLOUDINARY_CLOUD_NAME=
CLOUDINARY_API_KEY=
CLOUDINARY_API_SECRET=
```

Conferir a grafia: erro de digitação no nome da variável não quebra a subida, só faz o upload falhar. As chaves do projeto antigo **não** são reaproveitadas; o dono cria novas.

## Fluxo de upload

```
multipart/form-data -> controller (MultipartFile)
  -> valida tipo (jpeg, png, gif) e tamanho (máx. 5 MB)
  -> ProductService pede o upload ao ImageStorage
  -> Cloudinary devolve secure_url
  -> URL salva em products.banner
```

## Peças

| Peça | Função |
|---|---|
| `ImageStorage` (interface) | contrato: recebe bytes e nome, devolve URL |
| `CloudinaryImageStorage` (impl) | fala com o Cloudinary |
| `CloudinaryConfig` | cria o bean com as variáveis do `.env` |

A interface permite trocar o Cloudinary (ou usar um falso nos testes) sem mexer no service.

## Regras

- Os testes **não** chamam o Cloudinary de verdade: usam uma implementação falsa de `ImageStorage`.
- Arquivo inválido -> **400**. Falha no Cloudinary -> **502**.
- Imagem na pasta `products` do Cloudinary, nome `<timestamp>-<arquivo>`.
- Dependência do SDK Cloudinary só entra na Etapa 6.
