Este repositório contém uma arquitetura simples de um serviço para armazenar numeros 
de cartões de crédito de maneira segura, criei um pequeno serviço para autenticar o 
usuario e outro para efetuar as consultas, as chaves estão explicitas no application.yaml 
mas em ambiente produtivo estariam armazenadas em vaults e referenciadas por variaveis de
ambiente nos pods ou containeres.

## Módulos
- **auth-service** — Serviço responsável por gerenciamento de usuários.
- **card-service** — Serviço responsavel por gerenciar os cartões.
---
##  Tecnologias Utilizadas
- Java 17
- Spring Boot 3.2
- Gradle 8.x
- H2 Database
- Docker & Docker Compose  
---
## Como Buildar o Projeto

### Build completo todos os submódulos
```bash
./gradlew clean build
```
---
## Executando com Docker Compose

```bash
docker compose build --no-cache
```

Depois execute:

```bash
docker compose up
```
Os serviços subirão nas portas configuradas em cada módulo.

---
## Executando os testes

### Criar Usuário
```bash
curl --request POST \
  --url http://localhost:8081/auth/register \
  --header 'Content-Type: application/json' \

  --data '{
  "username": "username",
  "password": "123456"
}'
```
### Logar com o usuário
```bash
curl --request POST \
  --url http://localhost:8081/auth/login \
  --header 'Content-Type: application/json' \
  --data '{
  "username": "username",
  "password": "123456"
}'
```

### Salvar um cartão
```bash
curl --request POST \
  --url http://localhost:8082/cards \
  --header 'Authorization: Bearer <token>' \
  --header 'Content-Type: application/json' \
  --data '{
  "cardNumber": "123456789012345"
}'
```

### Verificar se o cartão já existe na base
```bash
curl --request GET \
  --url http://localhost:8082/cards/{numero_cartão} \
  --header 'Authorization: Bearer <token>' \
  --header 'Content-Type: application/json' 
```

### Armazenar cartões em pacotes
```bash
curl --request POST \
  --url http://localhost:8082/cards/upload \
  --header 'Authorization: Bearer <token>' \
  --header 'Content-Type: multipart/form-data' \
  --header 'User-Agent: insomnia/12.3.1' \
  --header 'enctype: multipart/form-data' \
  --form file=@<path para o arquivo>
```