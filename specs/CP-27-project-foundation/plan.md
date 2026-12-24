---
epic: CP-27
title: Fundação do projeto
status: closed
updated: 2026-12-24
---

# CP-27 — Fundação do projeto · Planejamento técnico

> Fonte de negócio: `specify.md` (status ready em 2026-12-24).

## Visão da solução
O projeto já compila e sobe em teste com PostgreSQL e Kafka. Este épico completa a fundação sem adicionar dependências ao `pom.xml`:

1. `application.yml` passa a configurar o Actuator (saúde com componentes e sem detalhes; informações com nome e versão) e os padrões do JPA.
2. `V1__baseline.sql`, somente com um comentário, inicia o histórico do Flyway.
3. Os pacotes de `trading` e `settlement` são criados com `package-info.java`, pois o Git não versiona pastas vazias.
4. As regras de arquitetura saem de `ArchitectureTests` para `ArchitectureRules`, que recebe os pacotes como parâmetro. As mesmas regras são aplicadas ao código real, onde devem passar, e às classes de exemplo, onde devem detectar cada violação.
5. Testes de integração cobrem saúde, informações, migration, queda e retorno do banco e subida sem banco.
6. O GitHub Actions executa o build completo em push na `main` e em pull requests.
7. O README explica como rodar e testar.

Fluxo local: `spring-boot:run` → Docker Compose Support inicia os contêineres → Flyway aplica a V1 → Hibernate valida o esquema → a aplicação atende em `http://localhost:8080`.

## Impacto por camada

### Domain
Sem classes. Somente `package-info.java` em `trading.domain` e `settlement.domain`.

### Application
Sem classes. Somente `package-info.java` em `trading.application` e `settlement.application`.

### Infrastructure
Sem classes. `package-info.java` em `trading.infrastructure` e `settlement.infrastructure`, migration inicial, `application.yml`, `compose.yaml` e workflow do GitHub Actions.

### Api
Sem controllers. `package-info.java` somente em `trading.api`; `settlement` não tem `api` (RN-12). Os endpoints de saúde e informações vêm do Actuator.

### MVC e Tools
Não se aplicam a este projeto.

## Modelo de dados

### Tabelas e colunas
Nenhuma tabela de negócio. O Flyway cria e mantém a sua própria tabela, `flyway_schema_history`.

### Lookup tables e seeds
Não se aplica.

### Migrations
| Nome | Cobre | Observação |
|------|-------|------------|
| `V1__baseline.sql` | Nenhum objeto | Contém somente `-- Baseline: business tables are created by the following migrations.` Não editar depois de aplicada, pois o Flyway valida o checksum. |

## Contratos

### Entidades, repositórios e serviços
Não se aplica: o épico não tem código de negócio.

### Endpoints
Todos fornecidos pelo Actuator, sem autenticação.

| Método | Rota | Policy | Request | Response | Status codes |
|--------|------|--------|---------|----------|--------------|
| GET | `/actuator/health` | Pública | — | `status` e `components.<nome>.status` | 200 (`UP`), 503 (`DOWN`) |
| GET | `/actuator/info` | Pública | — | `app.name` e `app.version` | 200 |
| GET | `/actuator/env` e demais endpoints do Actuator | Não expostos | — | — | 404 |

Trecho relevante da resposta de saúde. Outros componentes padrão do Spring Boot também aparecem, sempre só com o status:

```json
{ "status": "UP", "components": { "db": { "status": "UP" } } }
```

Resposta de informações:

```json
{ "app": { "name": "operacoes-energia", "version": "0.0.1-SNAPSHOT" } }
```

### Regras de arquitetura (somente teste)
```java
final class ArchitectureRules {
	// RN-13: only the context's own domain, "java.." and "jakarta.persistence.."
	static ArchRule domainDependsOnlyOnJdkAndJpa(String contextPackage)
	// RN-13, RN-14, RN-15: layeredArchitecture() with optional layers
	static ArchRule layersRespectDependencyDirection(String contextPackage)
	// RN-16: called once for each direction
	static ArchRule contextDoesNotDependOn(String contextPackage, String otherContextPackage)
}
```

- `contextPackage` é o pacote completo do contexto, por exemplo `br.com.brunolpaschoal.operacoes.trading`.
- As duas primeiras preservam as definições atuais de `ArchitectureTests`, trocando `ROOT` por `contextPackage`.
- A terceira usa `noClasses().that().resideInAPackage(contextPackage + "..").should().dependOnClassesThat().resideInAPackage(otherContextPackage + "..")`.
- A primeira e a terceira usam `allowEmptyShould(true)`, e a segunda usa `withOptionalLayers(true)`, porque os pacotes ainda não têm classes.

### Classes de exemplo com violações (somente teste)
Pacote base: `br.com.brunolpaschoal.operacoes.archfixtures`. Nenhuma tem anotação do Spring, para não ser registrada pelo component scan. A dependência é um campo do tipo indicado.

| Classe | Depende de | Regra que deve detectar |
|--------|------------|-------------------------|
| `trading.domain.DomainDependingOnSpring` | `org.springframework.context.ApplicationContext` | `domainDependsOnlyOnJdkAndJpa` |
| `trading.domain.DomainDependingOnApplication` | `trading.application.ApplicationSample` | `domainDependsOnlyOnJdkAndJpa` e `layersRespectDependencyDirection` |
| `trading.api.ApiDependingOnInfrastructure` | `trading.infrastructure.InfrastructureSample` | `layersRespectDependencyDirection` |
| `trading.application.ApplicationDependingOnInfrastructure` | `trading.infrastructure.InfrastructureSample` | `layersRespectDependencyDirection` |
| `trading.application.ApplicationDependingOnApi` | `trading.api.ApiSample` | `layersRespectDependencyDirection` |
| `trading.application.TradingDependingOnSettlement` | `settlement.application.SettlementSample` | `contextDoesNotDependOn(trading, settlement)` |
| `settlement.application.SettlementDependingOnTrading` | `trading.application.ApplicationSample` | `contextDoesNotDependOn(settlement, trading)` |

Classes de apoio, vazias: `trading.application.ApplicationSample`, `trading.infrastructure.InfrastructureSample`, `trading.api.ApiSample` e `settlement.application.SettlementSample`.

Cada verificação usa `rule.evaluate(fixtureClasses)`, exige `hasViolation()` e confere que `getFailureReport().getDetails()` cita a classe esperada. Assim, uma violação não encobre a falta de outra.

### Testes
| Classe | Verificações | Configuração |
|--------|--------------|--------------|
| `ArchitectureTests` (alterar) | As três regras passam no código real, em `trading` e `settlement`, com isolamento nos dois sentidos | Unitário, com `DoNotIncludeTests` |
| `ArchitectureRulesTests` (criar) | Cada linha da tabela de violações | Unitário, importando somente `archfixtures` |
| `OperacoesEnergiaApplicationTests` (alterar) | `contextLoads`; a versão 1 consta com sucesso em `flyway_schema_history`; não há outra tabela no esquema `public` | `@SpringBootTest`, `@AutoConfigureMockMvc`, `TestcontainersConfiguration` |
| `ActuatorEndpointsTests` (criar) | Saúde 200, `UP`, `db` em `UP` e sem `components.db.details`; `info` com exatamente nome e versão; `/actuator/env` com 404 | Mesmas anotações da classe anterior, para reutilizar o contexto e os contêineres |
| `DatabaseOutageTests` (criar) | Saúde `UP` → pausa do contêiner → 503, com geral e `db` em `DOWN` → retomada → 200 e `UP`, no mesmo contexto | Contêiner PostgreSQL próprio com `@Container` e `@ServiceConnection`; `@DirtiesContext` |
| `StartupWithoutDatabaseTests` (criar) | A subida lança exceção com causa raiz `java.net.ConnectException`, e o log contém `Application run failed` | `SpringApplicationBuilder` e `OutputCaptureExtension`, sem Docker |

Detalhes de `DatabaseOutageTests`:
- Pausa e retomada com `pauseContainerCmd` e `unpauseContainerCmd` do cliente Docker do Testcontainers. Não usar `stop`/`start`, que pode mudar a porta publicada.
- A retomada também ocorre em `@AfterEach`, se o contêiner ainda estiver pausado.
- A volta a `UP` é aguardada com Awaitility, por até 30 s. A biblioteca já vem com o `spring-boot-starter-test`.
- Propriedades exclusivas deste teste, para que ele não espere 30 s nem fique preso:
  - `spring.datasource.hikari.connection-timeout=2000`
  - `spring.datasource.hikari.validation-timeout=1000`
  - `spring.datasource.hikari.data-source-properties.socketTimeout=2`

Detalhes de `StartupWithoutDatabaseTests`:
- Argumentos: `--spring.datasource.url=jdbc:postgresql://localhost:1/unavailable`, `--spring.datasource.username=test`, `--spring.datasource.password=test`, `--spring.docker.compose.enabled=false` e `--server.port=0`.

### Códigos de erro
Nenhum. O `@RestControllerAdvice` com Problem Details será criado no primeiro épico com endpoint de negócio.

## Configuração e segurança
- **Configurações novas** em `application.yml`, iguais em todos os ambientes:

```yaml
spring:
  application:
    name: operacoes-energia
  jpa:
    hibernate:
      ddl-auto: validate
    open-in-view: false

management:
  endpoints:
    web:
      exposure:
        include: health,info
  endpoint:
    health:
      show-components: always
      show-details: never
  info:
    env:
      enabled: true

info:
  app:
    name: '@project.name@'
    version: '@project.version@'
```

- **Imagens:** `postgres:19` e `apache/kafka-native:4.3.1`, em `compose.yaml` e em `TestcontainersConfiguration`. `DatabaseOutageTests` usa a mesma imagem do PostgreSQL.
- **Secrets:** nenhum. As credenciais do `compose.yaml` são fictícias e valem apenas para o contêiner local. O workflow não usa secrets.
- **Autorização:** nenhuma; o Spring Security não está no projeto.
- **CI:** permissão somente de leitura do conteúdo do repositório.
- **Dados sensíveis:** a saúde não mostra detalhes, como tipo do banco e caminho do disco.

### Workflow do GitHub Actions
```yaml
name: Build

on:
  push:
    branches: [main]
  pull_request:

permissions:
  contents: read

jobs:
  build:
    runs-on: ubuntu-latest
    timeout-minutes: 15
    steps:
      - uses: actions/checkout@v7
      - uses: actions/setup-java@v6
        with:
          distribution: temurin
          java-version: '25'
          cache: maven
      - run: ./mvnw clean verify
```

### Conteúdo do README
Em português, com estas seções:
1. **operacoes-energia:** o que é, objetivo de estudo e aviso de que os valores de domínio são simplificados e não seguem regras oficiais da CCEE.
2. **Situação atual:** somente a fundação; o registro de operações e a liquidação virão nos próximos épicos.
3. **Tecnologias.**
4. **Pré-requisitos:** Java 25 e Docker em execução. O Maven não precisa ser instalado, por causa do wrapper.
5. **Como rodar:** `./mvnw spring-boot:run` e as URLs de saúde e informações.
6. **Como testar:** `./mvnw clean verify`.
7. **Estrutura:** contextos, camadas e regras de dependência.

## Arquivos

### A criar
- `src/main/resources/db/migration/V1__baseline.sql` — migration inicial
- `src/main/java/br/com/brunolpaschoal/operacoes/trading/package-info.java` — descrição do contexto
- `src/main/java/br/com/brunolpaschoal/operacoes/trading/{domain,application,infrastructure,api}/package-info.java` — quatro arquivos, um por camada
- `src/main/java/br/com/brunolpaschoal/operacoes/settlement/package-info.java` — descrição do contexto
- `src/main/java/br/com/brunolpaschoal/operacoes/settlement/{domain,application,infrastructure}/package-info.java` — três arquivos, um por camada
- `src/test/java/br/com/brunolpaschoal/operacoes/ArchitectureRules.java` — regras reutilizáveis
- `src/test/java/br/com/brunolpaschoal/operacoes/ArchitectureRulesTests.java` — comprovação de que as regras detectam violações
- `src/test/java/br/com/brunolpaschoal/operacoes/archfixtures/` — as 11 classes de exemplo e de apoio listadas em Contratos
- `src/test/java/br/com/brunolpaschoal/operacoes/ActuatorEndpointsTests.java` — saúde, informações e endpoints não expostos
- `src/test/java/br/com/brunolpaschoal/operacoes/DatabaseOutageTests.java` — queda e retorno do banco
- `src/test/java/br/com/brunolpaschoal/operacoes/StartupWithoutDatabaseTests.java` — subida sem banco
- `.github/workflows/build.yml` — CI
- `README.md` — apresentação e uso

### A alterar
- `src/main/resources/application.yml` — configurações listadas acima
- `compose.yaml` — versões das imagens
- `src/test/java/br/com/brunolpaschoal/operacoes/TestcontainersConfiguration.java` — versões das imagens
- `src/test/java/br/com/brunolpaschoal/operacoes/ArchitectureTests.java` — usa `ArchitectureRules` em cada contexto
- `src/test/java/br/com/brunolpaschoal/operacoes/OperacoesEnergiaApplicationTests.java` — verifica a migration
- `CLAUDE.md` — a regra de pacotes passa a ser: "Pacotes por contexto (`trading` e `settlement`) dentro de `br.com.brunolpaschoal.operacoes` e, em cada contexto, por camada; `settlement` não tem `api`; regras de dependência verificadas com ArchUnit."

## Referências de padrão
| Artefato | Imitar |
|----------|--------|
| Regra ArchUnit | `src/test/java/br/com/brunolpaschoal/operacoes/ArchitectureTests.java` |
| Teste de integração | `src/test/java/br/com/brunolpaschoal/operacoes/OperacoesEnergiaApplicationTests.java` |
| Contêiner de teste | `src/test/java/br/com/brunolpaschoal/operacoes/TestcontainersConfiguration.java` |
| Migration, `package-info.java`, workflow e README | Sem referência no projeto; seguir os contratos deste plano |

Estilo do código existente: indentação com tab em Java, classes de teste sem `public` e com o sufixo `Tests`, comentários em inglês.

## Rastreabilidade
| Item | Garantido em |
|------|--------------|
| RN-01 | `spring-boot-docker-compose` (já no `pom.xml`) e `compose.yaml`; validação manual |
| RN-02 | `V1__baseline.sql`; `OperacoesEnergiaApplicationTests` |
| RN-03 | Conexão do Flyway na subida; `StartupWithoutDatabaseTests` |
| RN-04 | Indicador `db` do Actuator; `ActuatorEndpointsTests` e `DatabaseOutageTests` |
| RN-05, RN-06 | Indicador `db` e pool de conexões; `DatabaseOutageTests` |
| RN-07 | `show-components: always` e `show-details: never`; `ActuatorEndpointsTests` |
| RN-08 | `info.app.*` e `management.info.env.enabled`; `ActuatorEndpointsTests` |
| RN-09 | Ausência de Spring Security; `ActuatorEndpointsTests` consulta sem credenciais |
| RN-10 | `management.endpoints.web.exposure.include`; `ActuatorEndpointsTests` |
| RN-11, RN-12 | `package-info.java` de cada camada |
| RN-13 | `domainDependsOnlyOnJdkAndJpa` e `layersRespectDependencyDirection` |
| RN-14, RN-15 | `layersRespectDependencyDirection` |
| RN-16 | `contextDoesNotDependOn`, nos dois sentidos |
| RN-17 | `ArchitectureTests`, executado por `./mvnw clean verify` |
| RN-18 | `ArchitectureRulesTests` e `archfixtures` |
| RN-19 | Gatilhos de `.github/workflows/build.yml` |
| RN-20 | Nenhuma proteção de branch configurada no GitHub |
| REQ-01 (CEN-01.1) | Docker Compose Support e Flyway; validação manual pelo desenvolvedor |
| REQ-01 (CEN-01.2) | `StartupWithoutDatabaseTests` |
| REQ-02 (CEN-02.1, CEN-02.4) | `ActuatorEndpointsTests` |
| REQ-02 (CEN-02.2, CEN-02.3) | `DatabaseOutageTests` |
| REQ-03 (CEN-03.1) | `ActuatorEndpointsTests` |
| REQ-04 (CEN-04.1) | `ArchitectureTests` |
| REQ-04 (CEN-04.2 a CEN-04.5) | `ArchitectureRulesTests` |
| REQ-05 (CEN-05.1) | `OperacoesEnergiaApplicationTests` e `./mvnw clean verify` |
| REQ-05 (CEN-05.2) | Comportamento padrão do Maven Surefire |
| REQ-06 (CEN-06.1 a CEN-06.4) | `.github/workflows/build.yml`; conferência no GitHub após o push |
| REQ-07 (CEN-07.1) | `README.md` |

## Decisões técnicas
- **DT-01 — Versões das imagens:** fixar `postgres:19` e `apache/kafka-native:4.3.1` no compose e nos testes. Alternativa descartada: `latest` — o build poderia quebrar sem mudança no código.
- **DT-02 — Tempo de espera do pool:** manter o padrão de 30 s na aplicação, por decisão do desenvolvedor. Alternativa descartada: reduzir para 5 s — detectaria a queda antes, mas afetaria todo acesso ao banco. Os tempos menores valem somente em `DatabaseOutageTests`.
- **DT-03 — Teste de queda do banco:** pausar e retomar um contêiner exclusivo. Alternativas descartadas: `DataSource` falso — não comprova a recuperação real; Toxiproxy — acrescenta dependência e contêiner.
- **DT-04 — Informações da aplicação:** propriedades `info.app.*` preenchidas pelo Maven. Alternativa descartada: `build-info` — expõe também grupo, artefato e data do build.
- **DT-05 — Padrões do JPA:** `ddl-auto: validate` e `open-in-view: false`. Alternativa descartada: manter os padrões do Spring Boot — não haveria conferência do esquema, e o aviso no log permaneceria.
- **DT-06 — Regras de arquitetura:** classe `ArchitectureRules`, parametrizada por pacote. Alternativa descartada: duplicar as regras para os exemplos — a regra comprovada poderia divergir da aplicada.
- **DT-07 — Pacotes sem classes:** `package-info.java` com uma frase sobre a responsabilidade do pacote. Alternativa descartada: `.gitkeep` — não documenta nada e deixa arquivo estranho ao Java no código-fonte.
- **DT-08 — Java no CI:** distribuição Temurin 25, com cache do Maven. Alternativa descartada: sem cache — baixaria todas as dependências a cada execução.

## Riscos
| Risco | Impacto | Mitigação |
|-------|---------|-----------|
| Com DT-02, a saúde pode levar cerca de 30 s para responder `DOWN` | Quem consulta com tempo limite menor vê a requisição expirar, em vez de HTTP 503 | Aceito para uso local; reavaliar se houver monitoramento ou deploy |
| Queda de rede sem encerramento da conexão, logo após o uso dela: o pool não a revalida nos primeiros 500 ms, e a verificação do Spring Boot não tem tempo limite | A consulta de saúde pode ficar presa além de 30 s | Improvável no uso local, em que parar o contêiner encerra as conexões; se necessário, definir `socketTimeout` no driver |
| Pausar o contêiner torna o teste instável | Falhas intermitentes no build | Contêiner exclusivo, `socketTimeout` no teste, espera com Awaitility e retomada garantida |
| Editar `V1__baseline.sql` depois de aplicada | A aplicação não sobe, por divergência de checksum | Nunca editar migrations aplicadas; criar uma nova versão |
| Porta 9092 ou 8080 ocupada na máquina local | A aplicação não sobe | Citar as portas no README |
| Regras de arquitetura sem classes reais para verificar | Falsa sensação de cobertura | `ArchitectureRulesTests` comprova a detecção com as classes de exemplo |

## Impacto operacional
- Não há deploy.
- O Docker precisa estar em execução para rodar a aplicação e o build.
- Validação manual pelo desenvolvedor, porque o Claude não executa `spring-boot:run`:
  1. `./mvnw spring-boot:run` e consulta a `/actuator/health` e `/actuator/info`.
  2. Resultado do workflow no GitHub após o push.

## Pendências
Nenhuma.

---

### Checklist de prontidão (não remover)
- [x] Toda RN e todo REQ do specify.md aparecem na rastreabilidade
- [x] Contratos com assinaturas e tipos completos
- [x] Modelo de dados com tipos, nulabilidade, índices e FKs
- [x] Migrations nomeadas e com escopo definido
- [x] Arquivos a criar/alterar com caminho real
- [x] Referência de padrão para cada tipo de artefato novo
- [x] Configurações e secrets mapeados por ambiente
- [x] Nenhum padrão novo sem aprovação registrada em DT-xx
- [x] Riscos avaliados
- [x] Pendências: nenhuma
