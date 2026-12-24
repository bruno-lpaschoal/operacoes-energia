---
number: 2
type: História
issue_id: 2
parent: CP-27
summary: Build recusa violações de arquitetura
labels: fundacao, domain, teste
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
Hoje src/test/java/br/com/brunolpaschoal/operacoes/ArchitectureTests.java verifica a direção das camadas e as dependências do domínio, mas considera as camadas diretamente sob o pacote raiz. Não há isolamento entre contextos, e as regras passam sem classes para checar. Esta história cria os pacotes dos contextos, aplica as regras a cada um e comprova que elas detectam violações.
A história se divide em duas subtarefas: 2.1 (pacotes dos contextos e regras aplicadas ao código) e 2.2 (comprovação de que as regras detectam violações).
Fora do escopo da funcionalidade inteira: classes de negócio em qualquer camada.

OBJETIVO
Como desenvolvedor, quero que o build recuse violações de arquitetura, para que as fronteiras entre camadas e contextos se mantenham ao longo dos épicos.

CRITÉRIOS DE ACEITE
CA1 - Dado que o código respeita as regras, quando o build é executado, então os testes de arquitetura passam. (CEN-04.1)
CA2 - Dada uma classe em domain que depende do Spring ou de outra camada, quando a regra é verificada, então a violação é detectada. (CEN-04.2)
CA3 - Dada uma classe em api que depende de infrastructure, quando a regra é verificada, então a violação é detectada. (CEN-04.3)
CA4 - Dada uma classe em application que depende de infrastructure ou de api, quando a regra é verificada, então a violação é detectada. (CEN-04.4)
CA5 - Dada uma classe em um contexto que depende do outro, quando a regra é verificada em cada sentido, então a violação é detectada. (CEN-04.5)

DEPENDÊNCIAS
Nenhuma. A subtarefa 3.2 (README do projeto) depende desta história.

PRONTO QUANDO
O build ./mvnw clean verify termina em BUILD SUCCESS com 0 testes falhando, os pacotes dos dois contextos existem e cada regra tem ao menos uma violação de exemplo detectada.
