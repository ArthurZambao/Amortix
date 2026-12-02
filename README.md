# API Financiamento

API REST para simular, contratar, cobrar e quitar financiamentos (SAC e Price).

## Stack

- Java 21, Spring Boot 4.1.3
- Spring Data JPA / Hibernate + Envers
- Flyway + PostgreSQL
- Spring Security (OAuth2 Resource Server + JWT)
- Testcontainers, JaCoCo

Pacote base: `br.com.arthurzambao.financiamento`

## Como rodar

```bash
docker compose up --build
```

API em `http://localhost:8080`. Swagger em `http://localhost:8080/swagger-ui.html`.

### Login inicial

- Email: `admin@financiamento.local`
- Senha: `admin123`

```bash
curl -X POST http://localhost:8080/api/v1/autenticacao/login \
  -H "Content-Type: application/json" \
  -d "{\"email\":\"admin@financiamento.local\",\"senha\":\"admin123\"}"
```

### Desenvolvimento local

```bash
docker compose up postgres -d
./mvnw spring-boot:run
```

Perfil `dev` sobe com Docker Compose Support e SQL log.

## Arquitetura

```
controller → service → repository
                 ↓
              domínio
```

Módulos (package by feature): `cliente`, `amortizacao`, `contrato`, `parcela`, `pagamento`, `inadimplencia`, `renegociacao`, `seguranca`, `compartilhado`.

## Decisões (ADRs curtos)

1. **BigDecimal** — escala 2 (valores) e 6 (taxas), `RoundingMode.HALF_EVEN`, centralizados em `ConfiguracaoMonetaria`. Diferença de centavos na última parcela.
2. **JWT** — emissão com `JwtEncoder` (Nimbus/HS256) no login; validação via `oauth2ResourceServer().jwt()` (sem filtro custom).
3. **Flyway** — `ddl-auto=validate`; schema só por migrations versionadas.
4. **Pagamentos** — ledger imutável (só INSERT) + `Idempotency-Key` + `@Version` em contrato/parcela.

## Testes

```bash
./mvnw test          # unitarios (exclui *IT)
./mvnw verify        # unitarios + IT (Testcontainers/Docker) + JaCoCo
```

> ITs exigem Docker ativo. Formatação Spotless fica para o CI (Temurin 21); JDK 27 local ainda quebra o google-java-format.

## Endpoints principais

| Método | Rota | Descrição |
|--------|------|-----------|
| POST | `/api/v1/autenticacao/login` | JWT |
| POST | `/api/v1/simulacoes` | Simula SAC/Price |
| POST | `/api/v1/contratos` | Contrata |
| POST | `/api/v1/parcelas/{id}/pagamentos` | Paga (header `Idempotency-Key`) |
| POST | `/api/v1/contratos/{id}/quitacao` | Quita |
| POST | `/api/v1/contratos/{id}/renegociacao` | Renegocia |

Regras de desenvolvimento: [.vscode/REGRAS.md](.vscode/REGRAS.md). Estrutura: [.vscode/ESTRUTURA.md](.vscode/ESTRUTURA.md).
