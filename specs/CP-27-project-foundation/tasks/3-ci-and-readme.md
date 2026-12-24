---
number: 3
type: História
issue_id: 3
parent: CP-27
summary: Build automático no GitHub e guia de uso
labels: fundacao, deploy, doc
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
O repositório está no GitHub, mas não tem workflow de build nem README. Esta história faz o GitHub executar o build completo automaticamente e dá a quem clona o repositório o necessário para rodar e testar o projeto.
A história se divide em duas subtarefas independentes: 3.1 (workflow de build no GitHub Actions) e 3.2 (README do projeto).
Fora do escopo da funcionalidade inteira: deploy, publicação de imagem, análise estática e bloqueio de merge.

OBJETIVO
Como desenvolvedor, quero que o GitHub execute o build a cada mudança e que o repositório explique como usar o projeto, para perceber falhas cedo e permitir que outra pessoa o rode sem ajuda.

CRITÉRIOS DE ACEITE
CA1 - Dado um push na main, quando o GitHub o recebe, então o workflow executa o build completo e mostra o resultado. (CEN-06.1)
CA2 - Dado um pull request aberto ou atualizado, quando o GitHub o recebe, então o workflow executa o build completo e mostra o resultado no pull request. (CEN-06.2)
CA3 - Dado um pull request cujo build falha, quando o workflow termina, então a falha aparece no pull request e o merge continua permitido. (CEN-06.3)
CA4 - Dada uma branch sem pull request aberto, quando ela recebe um push, então o workflow não é executado. (CEN-06.4)
CA5 - Dada uma pessoa que acabou de clonar o repositório, quando ela lê o README, então encontra o que é o projeto, os pré-requisitos, como rodar e como testar. (CEN-07.1)

DEPENDÊNCIAS
A subtarefa 3.1 não depende de nenhuma outra e pode ser a primeira do épico. A subtarefa 3.2 depende das histórias 1 (Aplicação sobe com banco e informa a sua saúde) e 2 (Build recusa violações de arquitetura).

PRONTO QUANDO
O README está na raiz, o build ./mvnw clean verify termina em BUILD SUCCESS com 0 testes falhando e o desenvolvedor confirmou no GitHub que o workflow passou na main.
