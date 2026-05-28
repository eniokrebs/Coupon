# Coupon API

API REST para cadastro, consulta e exclusao logica de cupons.

## Requisitos atendidos

- Java 21 e Spring Boot 4
- Regras de negocio encapsuladas no dominio `Coupon`
- Banco em memoria H2
- Testes de dominio e API com cobertura minima JaCoCo de 80%
- Swagger UI
- Docker e Docker Compose

## Como executar localmente

```bash
./gradlew bootRun
```

No Windows:

```powershell
.\gradlew.bat bootRun
```

## Como executar com Docker

```bash
docker compose up --build
```

## Documentacao

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`
- H2 Console: `http://localhost:8080/h2-console`

Credenciais H2:

- JDBC URL: `jdbc:h2:mem:coupon`
- User: `sa`
- Password: vazio

## Endpoints

### Criar cupom

```http
POST /coupon
Content-Type: application/json
```

```json
{
  "code": "ABC-123",
  "description": "Valid coupon",
  "discountValue": 0.8,
  "expirationDate": "2026-05-28T12:00:00Z",
  "published": false
}
```

Retorna `201 Created`.

### Buscar cupom

```http
GET /coupon/{id}
```

Retorna `200 OK`.

### Excluir cupom

```http
DELETE /coupon/{id}
```

Retorna `204 No Content` e marca o cupom como `DELETED` no banco.

## Testes

```bash
./gradlew test
```

Relatorio HTML de cobertura:

```text
build/reports/jacoco/test/html/index.html
```
