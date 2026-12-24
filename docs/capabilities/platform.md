---
capability: platform
title: Plataforma
prefix: PLT
updated: 2026-12-24
---

# Plataforma

## Visão geral
Base técnica sobre a qual as funcionalidades de negócio do operacoes-energia são construídas. Permite ao desenvolvedor subir a aplicação localmente com um único comando, consultar a sua saúde e a sua versão e confiar em um build que recusa violações de arquitetura, executado também no GitHub Actions.

Não recebe nem armazena dados de negócio.

## Glossário
| Termo | Significado |
|-------|-------------|
| Contexto | Parte do serviço com responsabilidade própria, isolada das demais em um pacote. |
| `trading` | Contexto de registro das operações de compra e venda. |
| `settlement` | Contexto de liquidação, destinado a consumir os eventos das operações. |
| Camada | Divisão interna de um contexto: `domain`, `application`, `infrastructure` ou `api`. |
| Saúde | Situação da aplicação e dos seus componentes: `UP` ou `DOWN`. |
| CI | Integração contínua: execução automática do build no GitHub Actions. |

## Atores e permissões
| Ator | O que pode fazer | O que não pode |
|------|------------------|----------------|
| Desenvolvedor dono do repositório | Subir a aplicação, executar o build, consultar o resultado do CI e integrar código na `main`, como exceção à proteção da branch | — |
| Qualquer pessoa com acesso à aplicação | Consultar saúde e informações, sem autenticação | Ver detalhes internos dos componentes ou acessar outros endpoints do Actuator |
| GitHub Actions | Executar o build e informar o resultado, com permissão somente de leitura do repositório | Alterar o repositório |

## Regras de negócio vigentes

### Subida
- **PLT-RN-01** — Rodar a aplicação localmente inicia o PostgreSQL sem comando adicional, desde que o Docker esteja em execução.
- **PLT-RN-02** — A migration inicial é aplicada na subida e não cria nenhum objeto de negócio no banco.
- **PLT-RN-03** — A aplicação não inicia se o banco estiver indisponível na subida, e o erro é registrado no log.
- **PLT-RN-22** — A aplicação não inicia se as entidades JPA divergirem do esquema do banco; o Hibernate somente valida o esquema, sem alterá-lo.

### Saúde e informações
- **PLT-RN-04** — A saúde geral é `UP` somente se o componente `db` estiver `UP`.
- **PLT-RN-05** — Se o banco ficar indisponível com a aplicação em execução, a consulta de saúde responde `DOWN` com HTTP 503.
- **PLT-RN-06** — Quando o banco volta a ficar disponível, a saúde retorna a `UP` sem reiniciar a aplicação.
- **PLT-RN-07** — A consulta de saúde mostra o nome e o status de cada componente, sem detalhes internos.
- **PLT-RN-08** — A consulta de informações mostra o nome e a versão da aplicação.
- **PLT-RN-09** — Saúde e informações são consultadas sem autenticação.
- **PLT-RN-10** — Somente `health` e `info` ficam expostos entre os endpoints do Actuator.

### Arquitetura
- **PLT-RN-11** — O contexto `trading` tem as camadas `domain`, `application`, `infrastructure` e `api`.
- **PLT-RN-12** — O contexto `settlement` tem as camadas `domain`, `application` e `infrastructure`, sem `api`, pois se destina apenas a consumir eventos.
- **PLT-RN-13** — O `domain` não depende do Spring nem das outras camadas; usa somente o JDK e `jakarta.persistence`.
- **PLT-RN-14** — A `api` não acessa a `infrastructure` diretamente.
- **PLT-RN-15** — A `application` não depende da `infrastructure` nem da `api`.
- **PLT-RN-16** — `trading` e `settlement` não dependem um do outro, em nenhum dos sentidos.
- **PLT-RN-21** — A `infrastructure` não depende da `api`.
- **PLT-RN-17** — O build falha quando qualquer uma das regras PLT-RN-13 a PLT-RN-16 ou a PLT-RN-21 é violada.
- **PLT-RN-18** — Testes automatizados comprovam que cada uma das regras PLT-RN-13 a PLT-RN-16 detecta uma violação, com classes de exemplo existentes somente nos testes.

### Integração contínua
- **PLT-RN-19** — O CI executa `./mvnw clean verify` em todo push na `main` e em todo pull request.
- **PLT-RN-20** — A falha do CI é informada no GitHub e não bloqueia o merge feito pelo dono do repositório, que é exceção na proteção da `main`.

## Requisitos e cenários

### PLT-REQ-01 — Subida local
Regras relacionadas: PLT-RN-01, PLT-RN-02, PLT-RN-03, PLT-RN-22

- **Cenário — Subida com sucesso:** Dado que o Docker está em execução, quando o desenvolvedor roda `./mvnw spring-boot:run`, então o PostgreSQL é iniciado, a migration inicial é aplicada e a aplicação sobe.
- **Cenário — Banco indisponível:** Dado que o banco não está acessível, quando a aplicação é iniciada, então ela encerra a subida e registra o erro de conexão no log.
- **Cenário — Esquema divergente:** Dada uma entidade JPA cuja tabela não existe no banco, quando a aplicação é iniciada, então ela encerra a subida com erro de validação do esquema.

### PLT-REQ-02 — Consulta de saúde
Regras relacionadas: PLT-RN-04, PLT-RN-05, PLT-RN-06, PLT-RN-07, PLT-RN-09, PLT-RN-10

- **Cenário — Aplicação saudável:** Dado que a aplicação e o banco estão disponíveis, quando alguém consulta `GET /actuator/health` sem se autenticar, então recebe HTTP 200, status geral `UP` e o componente `db` em `UP`, sem detalhes internos.
- **Cenário — Banco cai:** Dado que a aplicação está em execução, quando o banco fica indisponível e a saúde é consultada, então a resposta é HTTP 503, com status geral `DOWN` e `db` em `DOWN`.
- **Cenário — Banco retorna:** Dado que a saúde está `DOWN` por falta do banco, quando o banco volta e a saúde é consultada, então a resposta é HTTP 200 com status `UP`, sem reiniciar a aplicação.
- **Cenário — Endpoint não exposto:** Dado que a aplicação está em execução, quando alguém consulta `GET /actuator/env`, então recebe HTTP 404.

### PLT-REQ-03 — Consulta de informações
Regras relacionadas: PLT-RN-08, PLT-RN-09

- **Cenário — Informações disponíveis:** Dado que a aplicação está em execução, quando alguém consulta `GET /actuator/info` sem se autenticar, então recebe HTTP 200 com o nome `operacoes-energia` e a versão declarada no projeto.

### PLT-REQ-04 — Estrutura e regras de arquitetura
Regras relacionadas: PLT-RN-11 a PLT-RN-18, PLT-RN-21

- **Cenário — Código conforme:** Dado que o código respeita as regras, quando o build é executado, então os testes de arquitetura passam.
- **Cenário — Domínio depende do Spring ou de outra camada:** Dada uma classe em `domain` que depende do Spring ou de outra camada, quando a regra é verificada, então a violação é detectada.
- **Cenário — Api acessa infrastructure:** Dada uma classe em `api` que depende de `infrastructure`, quando a regra é verificada, então a violação é detectada.
- **Cenário — Application acessa infrastructure ou api:** Dada uma classe em `application` que depende de `infrastructure` ou de `api`, quando a regra é verificada, então a violação é detectada.
- **Cenário — Infrastructure acessa api:** Dada uma classe em `infrastructure` que depende de `api`, quando a regra é verificada, então a violação é detectada.
- **Cenário — Contextos se importam:** Dada uma classe em um contexto que depende do outro, quando a regra é verificada em cada sentido, então a violação é detectada.

### PLT-REQ-05 — Build verificado
Regras relacionadas: PLT-RN-02, PLT-RN-17

- **Cenário — Build com sucesso:** Dado que o Docker está em execução, quando `./mvnw clean verify` é executado, então o contexto da aplicação sobe com PostgreSQL em Testcontainers, a migration inicial é aplicada e o resultado é BUILD SUCCESS, com 0 testes falhando.
- **Cenário — Teste falhando:** Dado que existe um teste falhando, quando `./mvnw clean verify` é executado, então o resultado é BUILD FAILURE.

### PLT-REQ-06 — Integração contínua
Regras relacionadas: PLT-RN-19, PLT-RN-20

- **Cenário — Push na main:** Dado um push na `main`, quando o GitHub o recebe, então o workflow executa o build completo e mostra o resultado.
- **Cenário — Pull request:** Dado um pull request aberto ou atualizado, quando o GitHub o recebe, então o workflow executa o build completo e mostra o resultado no pull request.
- **Cenário — Build falha:** Dado um pull request cujo build falha, quando o workflow termina, então a falha aparece no pull request e o dono do repositório continua podendo fazer o merge.
- **Cenário — Push em outra branch:** Dada uma branch sem pull request aberto, quando ela recebe um push, então o workflow não é executado.

### PLT-REQ-07 — README
Regras relacionadas: nenhuma

- **Cenário — Primeiro uso:** Dada uma pessoa que acabou de clonar o repositório, quando ela lê o README, então encontra o que é o projeto, os pré-requisitos, como rodar e como testar.

## Dados e estados

| Campo | Consulta | Valores | Exemplo |
|-------|----------|---------|---------|
| `status` | Saúde | `UP` ou `DOWN` | `UP` |
| `components.db.status` | Saúde | `UP` ou `DOWN` | `UP` |
| `app.name` | Informações | Nome declarado no `pom.xml` | `operacoes-energia` |
| `app.version` | Informações | Versão declarada no `pom.xml` | `0.0.1-SNAPSHOT` |

A consulta de saúde mostra também os outros componentes padrão do Spring Boot, sempre só com o status.

A saúde muda automaticamente conforme a disponibilidade do banco:
- `UP` → `DOWN`: o banco fica indisponível.
- `DOWN` → `UP`: o banco volta a ficar disponível.

O banco contém somente `flyway_schema_history`, tabela de controle do Flyway.

## Integrações e notificações
O GitHub mostra o resultado do build no commit ou no pull request. Não há integração com outros sistemas externos.

## Onde está no código
- Configuração da aplicação: `src/main/resources/application.yml`
- Migrations: `src/main/resources/db/migration/`
- Ambiente local: `compose.yaml`
- Contextos: `src/main/java/br/com/brunolpaschoal/operacoes/trading/` e `src/main/java/br/com/brunolpaschoal/operacoes/settlement/`
- Regras de arquitetura (em `src/test/java/br/com/brunolpaschoal/operacoes/`): `ArchitectureRules.java`, `ArchitectureTests.java`, `ArchitectureRulesTests.java` e `archfixtures/`
- Testes de integração (na mesma pasta): `OperacoesEnergiaApplicationTests.java`, `ActuatorEndpointsTests.java`, `DatabaseOutageTests.java` e `StartupWithoutDatabaseTests.java`
- CI: `.github/workflows/build.yml`

## Limitações conhecidas e fora de escopo atual
- A saúde pode levar cerca de 30 s para responder `DOWN` depois da queda do banco, pelo tempo de espera padrão do pool de conexões. Quem consulta com tempo limite menor vê a requisição expirar.
- O Kafka sobe no ambiente local e nos testes, mas a aplicação não produz nem consome mensagens.
- A PLT-RN-21 é verificada no build, mas não tem classe de exemplo que comprove a detecção.
- Nenhum teste impede a criação de uma camada `api` em `settlement` (PLT-RN-12).
- As regras de arquitetura verificam somente as classes dentro de `trading` e `settlement`; classes em outros pacotes não são verificadas.
- A exibição do resultado do CI em pull requests está configurada, mas ainda não foi observada em um pull request real.
- A proteção da `main` é configurada no GitHub e não está versionada no repositório.
- Não há autenticação nem autorização.

## Histórico
| Data | Épico | Mudança |
|------|-------|---------|
| 2026-12-24 | CP-27 | Criação da capacidade: subida local, saúde e informações, regras de arquitetura, build e CI. |
