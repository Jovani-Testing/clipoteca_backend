 📌 Backend – Status do MVP (Clipoteca)

## ✅ O que já está implementado no backend (MVP)

### 🔐 Autenticação (JWT)
- **POST /auth/register**
- **POST /auth/login**

**Retorno:**
```json
{ "token": "..." }
Spring Security stateless com filtro JWT

CORS liberado para:

arduino
Copiar código
http://localhost:4200
🗂️ Categorias (com ownership)
GET /categories

POST /categories

PUT /categories/{id}

DELETE /categories/{id}

🎬 Vídeos (salvar, listar, apagar + filtros)
GET /videos?categoryId=...&q=...

POST /videos

Salva link do YouTube

Extrai videoId

Gera thumbnail

DELETE /videos/{id}

🔍 YouTube Search (API externa)
GET /youtube/search?q=java&order=relevance|views

⚠️ Observação
É obrigatório configurar a chave da API do YouTube:

vbnet
Copiar código
clipoteca.youtube.api-key
🚀 Próximo passo (para testar agora)
1️⃣ Configurar a chave do YouTube
Arquivo:

css
Copiar código
clipoteca-backend/src/main/resources/application.properties
Adicionar:

properties
Copiar código
clipoteca.youtube.api-key=SUA_CHAVE_AQUI
2️⃣ Subir a API
Na pasta clipoteca-backend, execute:

bash
Copiar código
mvn spring-boot:run
3️⃣ Testar o fluxo básico
🔹 Registrar usuário
arduino
Copiar código
POST /auth/register
🔹 Login
bash
Copiar código
POST /auth/login
Copiar o token retornado

🔹 Criar categoria
bash
Copiar código
POST /categories
Header obrigatório:

makefile
Copiar código
Authorization: Bearer TOKEN
🔹 Salvar vídeo
bash
Copiar código
POST /videos
🔹 Buscar vídeos no YouTube
sql
Copiar código
GET /youtube/search?q=...