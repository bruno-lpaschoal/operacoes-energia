---
number: 1
type: História
issue_id: 1
parent: CP-27
summary: Aplicação sobe com banco e informa a sua saúde
labels: fundacao, infra, api, teste
---
FLUXO GERAL DO ÉPICO (contexto comum a todos os tickets do épico)
O operacoes-energia é um serviço de integração, em projeto de estudo e portfólio, que registrará operações bilaterais de compra e venda de energia elétrica e avisará um contexto de liquidação para calcular o valor financeiro. O épico CP-27 entrega a fundação do projeto, sem funcionalidade de negócio.
Fluxo completo: o desenvolvedor, com o Docker em execução, roda a aplicação; o Docker Compose Support inicia PostgreSQL e Kafka; o Flyway aplica a migration inicial; o Hibernate valida o esquema; a aplicação atende em http://localhost:8080 e informa saúde e versão pelo Actuator. O build verifica as regras de arquitetura e os testes de integração, e o GitHub Actions executa o mesmo build em push na main e em pull requests.
Arquitetura e regras invioláveis do repositório:
- Java 25, Spring Boot 4.2.1 e Maven, em um único projeto. Pacote raiz: br.com.brunolpaschoal.operacoes.
- Dois contextos em pacotes separados: trading (registro das operações) e settlement (liquidação, que apenas consumirá eventos). Um não depende do outro.
- Camadas: domain, application, infrastructure e api, nesta ordem. O settlement não tem api.
- O domain usa somente o JDK e jakarta.persistence, nunca Spring.
- Esquema de banco somente por migrations do Flyway, escritas à mão. Nunca executar ./mvnw spring-boot:run, pois isso aplica migrations no banco local; o Flyway em Testcontainers é permitido.
- Testes automatizados são obrigatórios. Testes de integração usam Testcontainers, com o Docker em execução.
- Código, nomes e comentários em inglês. Indentação com tab em Java. Classes de teste sem public e com o sufixo Tests.
- Configuração em application.yml. Nenhum segredo versionado e nenhuma dependência nova no pom.xml.
- Commits, branches e push são feitos somente pelo desenvolvedor.
Escopo geral desta fase: ambiente local, saúde e informações, estrutura de pacotes, regras de arquitetura, CI e README. Ficam fora: endpoints e regras de negócio, produção e consumo de mensagens Kafka, bloqueio de merge na main, autenticação e autorização.

CONTEXTO DESTA FUNCIONALIDADE
O projeto gerado pelo Spring Initializr já compila e já tem um teste que sobe a aplicação com PostgreSQL e Kafka em Testcontainers. Faltam a migration inicial e a configuração do Actuator. As imagens dos contêineres usam latest, o que pode quebrar o build sem mudança no código. Esta história deixa a aplicação pronta para subir com o banco versionado e para informar a própria saúde.
A história se divide em duas subtarefas: 1.1 (migration inicial, padrões do JPA e versões fixas das imagens) e 1.2 (consulta de saúde e de informações).
Fora do escopo da funcionalidade inteira: tabelas de negócio, endpoints próprios, uso de mensagens Kafka e autenticação.

OBJETIVO
Como desenvolvedor, quero subir o projeto localmente com um único comando e verificar a sua saúde, para começar a implementar funcionalidades sem preparar o ambiente à mão.

CRITÉRIOS DE ACEITE
CA1 - Dado que o Docker está em execução, quando o desenvolvedor roda ./mvnw spring-boot:run, então o PostgreSQL é iniciado, a migration inicial é aplicada e a aplicação sobe. (CEN-01.1)
CA2 - Dado que o banco não está acessível, quando a aplicação é iniciada, então ela encerra a subida e registra o erro no log. (CEN-01.2)
CA3 - Dado que a aplicação e o banco estão disponíveis, quando alguém consulta GET /actuator/health sem se autenticar, então recebe HTTP 200, status UP e o componente db em UP, sem detalhes. (CEN-02.1)
CA4 - Dado que a aplicação está em execução, quando o banco cai e depois volta, então a saúde responde HTTP 503 com DOWN e, em seguida, HTTP 200 com UP, sem reiniciar a aplicação. (CEN-02.2, CEN-02.3)
CA5 - Dado que a aplicação está em execução, quando alguém consulta GET /actuator/info, então recebe o nome operacoes-energia e a versão declarada no projeto. (CEN-03.1)
CA6 - Dado que o Docker está em execução, quando ./mvnw clean verify é executado, então o resultado é BUILD SUCCESS, com 0 testes falhando. (CEN-05.1)

DEPENDÊNCIAS
Nenhuma. A subtarefa 3.2 (README do projeto) depende desta história.

PRONTO QUANDO
O build ./mvnw clean verify termina em BUILD SUCCESS com 0 testes falhando, a migration V1__baseline.sql está criada e o desenvolvedor confirmou CA1 rodando a aplicação localmente.
