# Clipoteca Backend (Spring Boot)

API do MVP do **Clipoteca**: uma biblioteca pessoal para organizar **links de vídeos do YouTube** por **categorias**, com **autenticação JWT** e **busca na YouTube Data API v3**.

## Stack

- Java 17
- Spring Boot 3
- Spring Web
- Spring Data JPA
- Spring Security (JWT)
- H2 (dev) / PostgreSQL (runtime)

## Requisitos

- JDK 17 (recomendado) ou 21+
- Maven 3.9+

## Como rodar (H2 - padrão)

Na pasta `clipoteca-backend`:

```bash
mvn spring-boot:run
```

A API sobe por padrão em:

- `http://localhost:8080`

Console do H2 (dev):

- `http://localhost:8080/h2`

JDBC URL (H2):

- `jdbc:h2:mem:clipoteca`

## Configurações (application.properties)

Arquivo:

- `src/main/resources/application.properties`

### JWT

- `clipoteca.security.jwt.secret`
  - **Importante:** deve ser uma string longa o suficiente para HMAC (ex.: 32+ caracteres)
- `clipoteca.security.jwt.expiration-seconds`

### CORS

- `clipoteca.cors.allowed-origins`
  - padrão: `http://localhost:4200`

### YouTube Data API v3

Para habilitar o endpoint `/youtube/search`, configure:

- `clipoteca.youtube.api-key= SUA_CHAVE_AQUI`

Você cria a chave no Google Cloud Console habilitando a **YouTube Data API v3**.

## Autenticação (JWT)

A API usa JWT no header:

- `Authorization: Bearer TOKEN`

Endpoints públicos:

- `POST /auth/register`
- `POST /auth/login`

Todos os demais endpoints exigem JWT.

## Endpoints do MVP

### Auth

- `POST /auth/register`
- `POST /auth/login`

### Categorias

- `GET /categories`
- `POST /categories`
- `PUT /categories/{id}`
- `DELETE /categories/{id}`

### Vídeos

- `GET /videos?categoryId=...&q=...`
- `POST /videos`
- `DELETE /videos/{id}`

### YouTube

- `GET /youtube/search?q=java&order=relevance|views`
  - `order` opcional
  - valores aceitos (normalizados):
    - `relevance`
    - `views` (mapeia para `viewCount` no YouTube)

## Exemplos de uso (cURL)

### 1) Registrar

```bash
curl -X POST http://localhost:8080/auth/register \
  -H "Content-Type: application/json" \
  -d '{"name":"Jovan","email":"jovan@email.com","password":"123456"}'
```

### 2) Login (pegar token)

```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"jovan@email.com","password":"123456"}'
```

Resposta:

```json
{ "token": "..." }
```

### 3) Criar categoria

```bash
curl -X POST http://localhost:8080/categories \
  -H "Authorization: Bearer TOKEN_AQUI" \
  -H "Content-Type: application/json" \
  -d '{"name":"Programação"}'
```

### 4) Salvar vídeo (link do YouTube)

```bash
curl -X POST http://localhost:8080/videos \
  -H "Authorization: Bearer TOKEN_AQUI" \
  -H "Content-Type: application/json" \
  -d '{
    "title":"Aula Java",
    "url":"https://www.youtube.com/watch?v=dQw4w9WgXcQ",
    "categoryId":"UUID_DA_CATEGORIA",
    "note":"ver depois"
  }'
```

### 5) Listar vídeos (filtro por categoria e texto)

```bash
curl "http://localhost:8080/videos?q=java" \
  -H "Authorization: Bearer TOKEN_AQUI"
```

### 6) Buscar no YouTube

```bash
curl "http://localhost:8080/youtube/search?q=java&order=views" \
  -H "Authorization: Bearer TOKEN_AQUI"
```

## Observações de implementação

- Cada usuário acessa apenas seus próprios dados (**ownership** por `user_id`).
- Ao salvar um link, a API:
  - extrai `videoId` do link
  - gera `thumbnailUrl` automaticamente (`https://i.ytimg.com/vi/<id>/hqdefault.jpg`)

## Próximos passos

- Criar o frontend Angular (`clipoteca-frontend`) com Angular Material, tabs mobile-first e integração com a API.
