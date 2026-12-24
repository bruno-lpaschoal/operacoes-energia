# operacoes-energia

Serviço de registro de operações de compra e venda de energia, com Outbox, Kafka e consumidor de liquidação idempotente. Projeto de estudo de Java 25 e Spring Boot 4.

## Configuração SDD

- **Chave do projeto no Jira:** CP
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
- Pacotes por contexto (`trading` e `settlement`) dentro de `br.com.brunolpaschoal.operacoes` e, em cada contexto, por camada; `settlement` não tem `api`; regras de dependência verificadas com ArchUnit.
- Entidades de domínio são também as entidades JPA: `domain` usa somente o JDK e `jakarta.persistence`, nunca Spring; não criar classes `*JpaEntity` separadas.
- Persistência com Spring Data JPA; esquema somente por migrations do Flyway.
- Hibernate somente valida o esquema (`ddl-auto: validate`), com `open-in-view: false`.
- Erros de negócio são exceções de domínio; o Result Pattern do /sdd:standards não se aplica.
- Erros tratados centralmente com `@RestControllerAdvice` e respostas no formato Problem Details (RFC 9457).
- Eventos publicados somente pela tabela de outbox, nunca direto do serviço.
- Consumidor Kafka idempotente, com retry e DLQ.
- Testes automatizados são obrigatórios em toda tarefa (unitários e de integração); a regra "sem testes" do /sdd:standards não se aplica.
- Testes de integração com Testcontainers (Postgres e Kafka); Docker precisa estar rodando.
- Imagens Docker com versão fixa, iguais no `compose.yaml` e nos testes; nunca `latest`.
- O Claude nunca executa `./mvnw spring-boot:run`, pois isso aplica migrations; o Flyway em Testcontainers é permitido.
- Código em inglês (classes, métodos, tabelas, colunas, endpoints); somente o nome do projeto e o pacote raiz ficam em português.
- Configuração em `application.yml`; nenhum segredo versionado.
