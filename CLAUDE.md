# operacoes-energia

Serviço de registro de operações de compra e venda de energia, com Outbox, Kafka e consumidor de liquidação idempotente. Projeto de estudo de Java 25 e Spring Boot 4.

## Configuração SDD

- **Chave do projeto no Jira:** OPE
- **Pasta de especificações:** `specs/`
- **Pasta de capacidades:** `docs/capabilities/`
- **Comando de build:** `./mvnw clean verify`
- **Critério do build:** BUILD SUCCESS, 0 testes falhando
- **Gerar migration:** criar à mão `src/main/resources/db/migration/V<n>__<descricao>.sql` (Flyway não gera migration)
- **Aplicar migration (somente o desenvolvedor executa):** aplicada pelo Flyway na subida da aplicação (`./mvnw spring-boot:run`)
- **Ordem das camadas:** domain → application → infrastructure → api
- **Labels usuais:** api, domain, infra, mensageria, teste, doc, deploy, seguranca
- **Formato de commit:** `<CHAVE-JIRA> - <Resumo>`

## Padrões técnicos (prevalecem sobre o /sdd:standards)

- Java 25, Spring Boot 4, Maven. Nada de .NET, EF Core ou `dotnet`.
- Pacotes por camada dentro de `br.com.brunolpaschoal.operacoes`; regras de dependência verificadas com ArchUnit.
- Persistência com Spring Data JPA; esquema somente por migrations do Flyway.
- Erros tratados centralmente com `@RestControllerAdvice` e respostas no formato Problem Details (RFC 9457).
- Eventos publicados somente pela tabela de outbox, nunca direto do serviço.
- Consumidor Kafka idempotente, com retry e DLQ.
- Testes de integração com Testcontainers (Postgres e Kafka); Docker precisa estar rodando.
- Configuração em `application.yml`; nenhum segredo versionado.
