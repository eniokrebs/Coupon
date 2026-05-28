# Coupon API

API REST para cadastro, consulta e exclusao logica de cupons.

## Requisitos atendidos

- Java 21 e Spring Boot 4
- Regras de negocio encapsuladas no dominio `Coupon`
- Banco em memoria H2
- Testes de dominio e API com cobertura minima JaCoCo de 80%
- Swagger UI
- Docker e Docker Compose

## Decisoes tecnicas

O projeto foi organizado em camadas simples, com inspiracao em Clean Architecture. A camada de `presentation` recebe as chamadas HTTP e traduz request/response. A camada de `application` concentra os casos de uso da aplicacao. A camada de `domain` protege as regras de negocio. A camada de `infrastructure` contem os detalhes de persistencia.

As regras principais ficaram dentro do dominio `Coupon`, em vez de ficarem no controller ou no repository. Isso deixa o objeto responsavel por proteger suas proprias invariantes, como tamanho do codigo, sanitizacao, valor minimo de desconto, data de expiracao e regra de delete.

Na camada de aplicacao foram criadas classes focadas em uma unica intencao de usuario: `CreateCouponUseCase`, `FindCouponByIdUseCase` e `DeleteCouponUseCase`. A ideia foi evitar um service generico com muitas responsabilidades e deixar mais claro o fluxo de cada operacao.

O soft delete foi modelado pelo status do cupom. Assim, a exclusao nao remove a linha do banco e as informacoes originais continuam disponiveis para auditoria ou consulta posterior.

O H2 foi escolhido por ser suficiente para o desafio e facilitar a execucao local e nos testes, sem exigir infraestrutura externa. Os testes de API sobem o contexto Spring com H2 para validar o comportamento real das rotas, serializacao, validacoes, exception handler e persistencia.

As mensagens de erro foram centralizadas no enum `ApplicationMessage`, evitando strings duplicadas espalhadas pelo codigo e mantendo as respostas da API consistentes.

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
