# Legado para API — estudo de caso executável

Como tirar regra de negócio de **triggers de Oracle Forms** e expor com segurança numa **API REST Java/Quarkus**, sem reescrever o sistema inteiro e sem duplicar a regra.

> Estudo de caso autoral com módulo fictício (pedidos). Nenhum código de cliente ou empregador.

## Problema

No legado Forms típico, a regra vive espalhada: `WHEN-VALIDATE-ITEM` valida desconto, `KEY-COMMIT` recalcula total, `POST-QUERY` decide o que pode editar. Qualquer canal novo (APEX, mobile, integração) precisa reimplementar tudo — e diverge.

## Solução em 3 tempos

1. **Extrair** — a regra sai da trigger para uma package PL/SQL testável ([`db/pedido_pkg.sql`](db/pedido_pkg.sql)), e a tela Forms passa a chamá-la. Comportamento igual, regra única.
2. **Expor** — API REST Quarkus fina sobre a mesma package/tabelas: Resource → Service → Repository, DTO na borda, erro de negócio virando HTTP 422.
3. **Provar** — testes dos dois lados: asserts PL/SQL da package e JUnit do Service, rodando sem banco nos testes unitários Java.

O mapa trigger → destino está em [`docs/mapa-triggers.md`](docs/mapa-triggers.md).

## Arquitetura

```
Forms (legado) ──┐
                 ├──► pedido_pkg (regra única) ──► tabelas Oracle
API Quarkus ─────┘        ▲
  Resource → Service → Repository (SQL parametrizado)
```

## Stack

Oracle Database · PL/SQL · Java 21 · Quarkus · JUnit 5

## Como rodar

Banco (schema de estudo):
```sql
@db/01_modelo.sql
@db/pedido_pkg.sql
@db/test_pedido_pkg.sql
```

API:
```bash
export DB_URL=jdbc:oracle:thin:@//localhost:1521/XEPDB1
export DB_USER=estudo DB_PASSWORD=estudo
./mvnw quarkus:dev   # ou: mvn quarkus:dev
curl -X POST localhost:8080/pedidos -H 'Content-Type: application/json' \
  -d '{"cliente":"Exemplo","itens":[{"descricao":"Item","quantidade":2,"precoUnitario":50}]}'
```

Testes Java: `mvn test`

## O que este projeto demonstra

- Leitura de legado Forms e extração segura de regra, sem big-bang.
- PL/SQL como contrato estável entre canais antigos e novos.
- API REST com camadas claras, validação na borda e regra no domínio/banco.
- Testes automatizados dos dois lados da fronteira.

## Autor

André de Oliveira França — Especialista Oracle | Desenvolvedor Back-end Sênior, 18 anos de Forms & Reports, PL/SQL, APEX e Java/REST.
[LinkedIn](https://www.linkedin.com/in/andre-o-franca) · Série **Oracle na Prática**

Licença MIT.

## Arquitetura

```mermaid
flowchart LR
    F[Trigger Forms<br/>regra presa na tela] -->|extração| PK[pedido_pkg<br/>regra no banco]
    PK --> F
    PK --> API[API Quarkus<br/>Resource · Service · Repository]
    API --> W[Cliente web/mobile]
    TS[Testes PL/SQL e JUnit] --> PK
    TS --> API
```

## O que este projeto demonstra

- Extração segura de regra de negócio do Forms para package
- A mesma regra servindo tela legada e API moderna ao mesmo tempo
- Testes dos dois lados da migração
