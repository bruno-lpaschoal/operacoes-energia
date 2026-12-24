---
epic: CP-27
title: Fundação do projeto
status: closed
updated: 2026-12-24
---

# CP-27 — Fundação do projeto · Especificação de negócio

## Contexto
O operacoes-energia é um serviço de integração que registrará operações bilaterais de compra e venda de energia elétrica no mercado livre e avisará um contexto de liquidação, que calculará o valor financeiro. É um projeto de estudo e portfólio para uma vaga de Back-End Sênior – Integração.

Antes das funcionalidades de negócio, o projeto precisa de uma base confiável: subir localmente com banco, informar a própria saúde e verificar automaticamente as regras de arquitetura e o build. Os épicos seguintes serão construídos sobre essa base.

## Objetivo
- Como desenvolvedor, quero subir o projeto localmente com um único comando e verificar a sua saúde, para começar a implementar funcionalidades sem preparar o ambiente à mão.
- Como desenvolvedor, quero que o build recuse violações de arquitetura, para que as fronteiras entre camadas e contextos se mantenham ao longo dos épicos.

### Critério de sucesso
1. `./mvnw spring-boot:run` sobe a aplicação e `GET /actuator/health` responde `UP`, com o componente `db` em `UP`.
2. `./mvnw clean verify` termina em BUILD SUCCESS, com os testes de arquitetura e de contexto passando.
3. O workflow do GitHub Actions passa na `main`.

## Comportamento atual
Observado nos arquivos do repositório em 2026-12-24, sem executar o build:

- **Projeto:** gerado pelo Spring Initializr, com Spring Boot 4.2.1, Java 25 e as dependências escolhidas, inclusive Kafka (`pom.xml`).
- **Ambiente local:** `compose.yaml` define PostgreSQL e Kafka.
- **Testes de arquitetura:** `ArchitectureTests.java` verifica a direção das camadas e as dependências do domínio, mas considera as camadas diretamente sob o pacote raiz. Não há verificação de isolamento entre contextos, e as regras passam sem classes para checar.
- **Teste de contexto:** `OperacoesEnergiaApplicationTests.java` sobe a aplicação com PostgreSQL e Kafka em Testcontainers, usando `@ServiceConnection`.
- **Ausentes:** migration inicial, configuração do Actuator, pacotes de camadas e contextos, workflow do GitHub Actions e README.

## Glossário
| Termo | Significado |
|-------|-------------|
| Contexto | Parte do serviço com responsabilidade própria, isolada das demais em um pacote. |
| `trading` | Contexto de registro das operações de compra e venda, chamado de "operacoes" na descrição do épico. |
| `settlement` | Contexto de liquidação, que consumirá os eventos das operações, chamado de "liquidacao" na descrição do épico. |
| Camada | Divisão interna de um contexto: `domain`, `application`, `infrastructure` ou `api`. |
| Saúde | Situação da aplicação e dos seus componentes: `UP` ou `DOWN`. |

## Atores e permissões
| Ator | O que pode fazer | O que não pode |
|------|------------------|----------------|
| Desenvolvedor | Subir a aplicação, executar o build e consultar o resultado do CI | — |
| Qualquer pessoa com acesso à aplicação | Consultar saúde e informações, sem autenticação | Ver detalhes internos dos componentes ou acessar outros endpoints do Actuator |
| GitHub Actions | Executar o build e informar o resultado | Bloquear o merge |

## Escopo

### Dentro
- Projeto do Spring Initializr com as dependências já escolhidas.
- PostgreSQL iniciado automaticamente ao rodar a aplicação localmente.
- Migration inicial, sem objetos de banco.
- Consulta de saúde e de informações da aplicação.
- Pacotes dos contextos `trading` e `settlement` e das suas camadas.
- Testes de arquitetura, incluindo a comprovação de que detectam violações.
- Teste de contexto com PostgreSQL em Testcontainers.
- Workflow do GitHub Actions com o build completo.
- README curto, em português: o que é o projeto, pré-requisitos, como rodar e como testar.

### Fora
- Endpoints e regras de negócio, incluindo a operação de energia — épicos futuros.
- Produção e consumo de mensagens Kafka — épico futuro. As dependências e os contêineres já existentes permanecem.
- Bloqueio de merge na `main` quando o CI falhar — o CI apenas informa o resultado.
- Autenticação e autorização — não fazem parte da fundação.

## Regras de negócio
- **RN-01** — Rodar a aplicação localmente inicia o PostgreSQL sem comando adicional, desde que o Docker esteja em execução.
- **RN-02** — A migration inicial é aplicada na subida e não cria nenhum objeto de negócio no banco.
- **RN-03** — A aplicação não inicia se o banco estiver indisponível na subida, e o erro é registrado no log.
- **RN-04** — A saúde geral é `UP` somente se o componente `db` estiver `UP`.
- **RN-05** — Se o banco ficar indisponível com a aplicação em execução, a consulta de saúde responde `DOWN` com HTTP 503.
- **RN-06** — Quando o banco volta a ficar disponível, a saúde retorna a `UP` sem reiniciar a aplicação.
- **RN-07** — A consulta de saúde mostra o nome e o status de cada componente, sem detalhes internos.
- **RN-08** — A consulta de informações mostra o nome e a versão da aplicação.
- **RN-09** — Saúde e informações são consultadas sem autenticação.
- **RN-10** — Somente `health` e `info` ficam expostos entre os endpoints do Actuator.
- **RN-11** — O contexto `trading` tem as camadas `domain`, `application`, `infrastructure` e `api`.
- **RN-12** — O contexto `settlement` tem as camadas `domain`, `application` e `infrastructure`, sem `api`, pois apenas consome eventos.
- **RN-13** — O `domain` não depende do Spring nem das outras camadas; usa somente o JDK e `jakarta.persistence`.
- **RN-14** — A `api` não acessa a `infrastructure` diretamente.
- **RN-15** — A `application` não depende da `infrastructure` nem da `api`.
- **RN-16** — `trading` e `settlement` não dependem um do outro, em nenhum dos sentidos.
- **RN-17** — O build falha quando qualquer uma das regras RN-13 a RN-16 é violada.
- **RN-18** — Testes automatizados comprovam que cada uma das regras RN-13 a RN-16 detecta uma violação, com classes de exemplo existentes somente nos testes.
- **RN-19** — O CI executa `./mvnw clean verify` em todo push na `main` e em todo pull request.
- **RN-20** — A falha do CI é informada no GitHub, mas não bloqueia o merge.

## Fluxos

### Fluxo principal
1. O desenvolvedor, com o Docker em execução, roda `./mvnw spring-boot:run`.
2. Os contêineres locais são iniciados.
3. A migration inicial é aplicada.
4. A aplicação termina de subir.
5. O desenvolvedor consulta `GET /actuator/health` e recebe `UP`, com `db` em `UP`.

### Fluxos alternativos
- **FA-01 — Banco indisponível na subida:** a aplicação não inicia e registra o erro no log.
- **FA-02 — Banco cai durante a execução:** a saúde passa a `DOWN` com HTTP 503 e volta a `UP` quando o banco retorna.
- **FA-03 — Violação de arquitetura:** o build falha e indica a regra e a classe envolvidas.
- **FA-04 — Falha no CI:** o GitHub mostra a execução como falha, e o merge continua permitido.

## Dados
Nenhum dado de negócio é recebido ou armazenado. Dados apresentados nas consultas:

| Campo | Obrigatório | Formato / validação | Exemplo | Observação |
|-------|-------------|---------------------|---------|------------|
| Status geral | Sim | `UP` ou `DOWN` | `UP` | Consulta de saúde |
| Status do componente `db` | Sim | `UP` ou `DOWN` | `UP` | Consulta de saúde, sem detalhes |
| Nome da aplicação | Sim | Texto | `operacoes-energia` | Consulta de informações |
| Versão da aplicação | Sim | Versão declarada no projeto | `0.0.1-SNAPSHOT` | Consulta de informações |

### Estados
Saúde da aplicação, alterada automaticamente conforme a disponibilidade do banco:
- `UP` → `DOWN`: o banco fica indisponível.
- `DOWN` → `UP`: o banco volta a ficar disponível.

## Requisitos e cenários

### REQ-01 — Subida local
Regras relacionadas: RN-01, RN-02, RN-03

- **CEN-01.1 — Subida com sucesso:** Dado que o Docker está em execução, quando o desenvolvedor roda `./mvnw spring-boot:run`, então o PostgreSQL é iniciado, a migration inicial é aplicada e a aplicação sobe.
- **CEN-01.2 — Banco indisponível:** Dado que o banco não está acessível, quando a aplicação é iniciada, então ela encerra a subida e registra o erro de conexão no log.

### REQ-02 — Consulta de saúde
Regras relacionadas: RN-04, RN-05, RN-06, RN-07, RN-09, RN-10

- **CEN-02.1 — Aplicação saudável:** Dado que a aplicação e o banco estão disponíveis, quando alguém consulta `GET /actuator/health` sem se autenticar, então recebe HTTP 200, status geral `UP` e o componente `db` em `UP`, sem detalhes internos.
- **CEN-02.2 — Banco cai:** Dado que a aplicação está em execução, quando o banco fica indisponível e a saúde é consultada, então a resposta é HTTP 503, com status geral `DOWN` e `db` em `DOWN`.
- **CEN-02.3 — Banco retorna:** Dado que a saúde está `DOWN` por falta do banco, quando o banco volta e a saúde é consultada, então a resposta é HTTP 200 com status `UP`, sem reiniciar a aplicação.
- **CEN-02.4 — Endpoint não exposto:** Dado que a aplicação está em execução, quando alguém consulta `GET /actuator/env`, então recebe HTTP 404.

### REQ-03 — Consulta de informações
Regras relacionadas: RN-08, RN-09

- **CEN-03.1 — Informações disponíveis:** Dado que a aplicação está em execução, quando alguém consulta `GET /actuator/info` sem se autenticar, então recebe HTTP 200 com o nome `operacoes-energia` e a versão declarada no projeto.

### REQ-04 — Estrutura e regras de arquitetura
Regras relacionadas: RN-11, RN-12, RN-13, RN-14, RN-15, RN-16, RN-17, RN-18

- **CEN-04.1 — Código conforme:** Dado que o código respeita as regras, quando o build é executado, então os testes de arquitetura passam.
- **CEN-04.2 — Domínio depende do Spring ou de outra camada:** Dada uma classe de exemplo em `domain` que depende do Spring ou de outra camada, quando a regra é verificada, então a violação é detectada.
- **CEN-04.3 — Api acessa infrastructure:** Dada uma classe de exemplo em `api` que depende de `infrastructure`, quando a regra é verificada, então a violação é detectada.
- **CEN-04.4 — Application acessa infrastructure ou api:** Dada uma classe de exemplo em `application` que depende de `infrastructure` ou de `api`, quando a regra é verificada, então a violação é detectada.
- **CEN-04.5 — Contextos se importam:** Dada uma classe de exemplo em um contexto que depende do outro, quando a regra é verificada em cada sentido, então a violação é detectada.

### REQ-05 — Build verificado
Regras relacionadas: RN-02, RN-17

- **CEN-05.1 — Build com sucesso:** Dado que o Docker está em execução, quando `./mvnw clean verify` é executado, então o contexto da aplicação sobe com PostgreSQL em Testcontainers, a migration inicial é aplicada e o resultado é BUILD SUCCESS, com 0 testes falhando.
- **CEN-05.2 — Teste falhando:** Dado que existe um teste falhando, quando `./mvnw clean verify` é executado, então o resultado é BUILD FAILURE.

### REQ-06 — Integração contínua
Regras relacionadas: RN-19, RN-20

- **CEN-06.1 — Push na main:** Dado um push na `main`, quando o GitHub o recebe, então o workflow executa o build completo e mostra o resultado.
- **CEN-06.2 — Pull request:** Dado um pull request aberto ou atualizado, quando o GitHub o recebe, então o workflow executa o build completo e mostra o resultado no pull request.
- **CEN-06.3 — Build falha:** Dado um pull request cujo build falha, quando o workflow termina, então a falha aparece no pull request e o merge continua permitido.
- **CEN-06.4 — Push em outra branch:** Dada uma branch sem pull request aberto, quando ela recebe um push, então o workflow não é executado.

### REQ-07 — README
Regras relacionadas: nenhuma

- **CEN-07.1 — Primeiro uso:** Dada uma pessoa que acabou de clonar o repositório, quando ela lê o README, então encontra o que é o projeto, os pré-requisitos, como rodar e como testar.

## Erros e mensagens
Este épico não define mensagens próprias; valem as respostas e os logs padrão das ferramentas.

| Situação | O que é apresentado | Pode tentar de novo? |
|----------|---------------------|----------------------|
| Banco indisponível na subida | Erro de conexão no log; a aplicação não inicia | Sim, após restabelecer o banco |
| Banco indisponível durante a execução | HTTP 503 com status `DOWN` | Sim |
| Violação de arquitetura | BUILD FAILURE com a regra e a classe envolvidas | Sim, após corrigir o código |

## Notificações e integrações
O resultado do build é mostrado no GitHub, no commit ou no pull request. Não há outras notificações definidas neste épico nem integração com sistemas externos.

## Requisitos não funcionais
- **Segurança:** as consultas públicas não expõem detalhes internos, e nenhum segredo real é versionado.
- **Volume e desempenho:** não se aplica; o uso é local e de estudo.
- **LGPD e auditoria:** não se aplica; não há dados pessoais nem de negócio.

## Impacto no que já existe
- As verificações de arquitetura atuais passam a considerar as camadas dentro de cada contexto.
- A consulta de saúde passa a mostrar os componentes, além do status geral.
- **Regressão:** o teste de contexto atual continua passando, e PostgreSQL e Kafka continuam disponíveis no ambiente local e nos testes.

## Capacidades impactadas
- `platform` (nova) — saúde, informações, regras de arquitetura e CI.

## Restrições técnicas informadas
- Java 25, Spring Boot 4, Maven, PostgreSQL, Flyway, Docker Compose, Testcontainers e ArchUnit.
- Um único projeto Maven, com os contextos em pacotes separados: `br.com.brunolpaschoal.operacoes.trading` e `br.com.brunolpaschoal.operacoes.settlement`.
- Docker Compose Support inicia o banco ao rodar a aplicação.
- Migration inicial `V1__baseline.sql`, vazia ou somente com um comentário.
- Saúde e informações pelo Spring Boot Actuator.
- Teste de contexto com Testcontainers e `@ServiceConnection`.
- CI no GitHub Actions com `./mvnw clean verify`.

## Decisões tomadas
- 2026-12-24 — Kafka permanece no `pom.xml`, no `compose.yaml` e nos testes — será usado mais adiante no projeto.
- 2026-12-24 — O épico inclui um README curto.
- 2026-12-24 — O CI apenas informa o resultado, sem bloquear o merge.
- 2026-12-24 — Os contextos se chamam `trading` e `settlement`, sob o pacote raiz `operacoes` — segue a regra de código em inglês e evita repetir `operacoes`.
- 2026-12-24 — `settlement` não tem a camada `api` — apenas consome eventos.
- 2026-12-24 — Os testes comprovam que as regras de arquitetura detectam violações — sem código de negócio, elas passariam sem verificar nada.
- 2026-12-24 — A saúde mostra nome e status dos componentes, sem detalhes — atende ao critério de aceite e expõe menos.
- 2026-12-24 — A consulta de informações mostra nome e versão da aplicação.
- 2026-12-24 — Sem banco na subida, a aplicação não inicia; se ele cair depois, a saúde responde `DOWN` com HTTP 503 até o retorno.
- 2026-12-24 — O CI roda em push na `main` e em todo pull request — evita executar duas vezes o mesmo commit.
- 2026-12-24 — O README é escrito em português — mesma língua da documentação do projeto.
- 2026-12-24 — O épico cria a capacidade `platform` — os próximos épicos poderão consultar essas regras.

## Pendências
Nenhuma.

---

### Checklist de prontidão (não remover)
- [x] Objetivo e critério de sucesso claros
- [x] Todos os atores com permissões definidas
- [x] Escopo "fora" explícito
- [x] Toda RN é atômica e verificável
- [x] Todo REQ tem cenário de sucesso e, quando aplicável, de erro
- [x] Mensagens de erro com texto definido
- [x] Impacto e regressão avaliados
- [x] Capacidades impactadas listadas
- [x] Nenhuma decisão técnica tomada nesta fase (exceto restrições informadas)
- [x] Pendências: nenhuma
