# operacoes-energia

Serviço de integração que registra operações bilaterais de compra e venda de energia elétrica e avisa um contexto de liquidação para calcular o valor financeiro.

Este é um projeto de estudo. Os valores de domínio são simplificados e não seguem regras oficiais da CCEE.

## Situação atual

Somente a fundação do projeto está pronta: ambiente local, consulta de saúde e de informações, regras de arquitetura e build automático. O registro de operações e a liquidação virão nos próximos épicos.

## Tecnologias

- Java 25
- Spring Boot 4
- Maven
- PostgreSQL
- Flyway
- Apache Kafka
- Docker Compose
- Testcontainers
- ArchUnit

O Kafka já sobe no ambiente local, mas ainda não é usado pela aplicação.

## Pré-requisitos

- Java 25.
- Docker em execução.
- Portas 8080 (aplicação) e 9092 (Kafka) livres.

O Maven não precisa ser instalado, pois o projeto usa o wrapper (`./mvnw`).

## Como rodar

Na raiz do projeto:

```bash
./mvnw spring-boot:run
```

O comando inicia os contêineres do PostgreSQL e do Kafka, aplica as migrations e sobe a aplicação. Depois, consulte:

- <http://localhost:8080/actuator/health>: deve responder `UP`, com o componente `db` também em `UP`.
- <http://localhost:8080/actuator/info>: mostra o nome e a versão da aplicação.

## Como testar

Com o Docker em execução:

```bash
./mvnw clean verify
```

O build executa os testes de arquitetura e de integração. Ele também roda no GitHub Actions, em push na `main` e em pull requests.

## Estrutura

O código fica no pacote `br.com.brunolpaschoal.operacoes`, dividido em dois contextos:

| Contexto | Responsabilidade | Camadas |
|----------|------------------|---------|
| `trading` | Registro das operações | `domain`, `application`, `infrastructure` e `api` |
| `settlement` | Liquidação | `domain`, `application` e `infrastructure` |

Regras de arquitetura:

- O `domain` usa somente o JDK e `jakarta.persistence`.
- A `application` não depende de `infrastructure` nem de `api`.
- A `api` não acessa a `infrastructure` diretamente.
- Os contextos não dependem um do outro.

O build falha se alguma dessas regras for violada.
