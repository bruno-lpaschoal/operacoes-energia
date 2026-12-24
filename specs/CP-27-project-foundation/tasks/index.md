---
epic: CP-27
title: Fundação do projeto
updated: 2026-12-24
---

# CP-27 — Fundação do projeto · Tarefas

Status possíveis: `pendente`, `em andamento`, `implementada`, `bloqueada`.
A coluna **Jira** é preenchida depois da importação do `jira.csv`. Os nomes dos arquivos nunca mudam.

| Nº | Tipo | Resumo | Arquivo | Jira | Depende de | Estimativa | Status |
|----|------|--------|---------|------|------------|------------|--------|
| 1 | História | Aplicação sobe com banco e informa a sua saúde | 1-local-startup-and-health.md | CP-36 | — | 2h | implementada |
| 1.1 | Subtarefa | Migration inicial, padrões do JPA e versões fixas das imagens | 1.1-baseline-migration.md | CP-39 | — | 1h | implementada |
| 1.2 | Subtarefa | Consulta de saúde e de informações | 1.2-health-and-info.md | CP-40 | 1.1 | 1h | implementada |
| 2 | História | Build recusa violações de arquitetura | 2-architecture-rules.md | CP-37 | — | 2h | implementada |
| 2.1 | Subtarefa | Pacotes dos contextos e regras aplicadas ao código | 2.1-context-packages-and-rules.md | CP-41 | — | 1h | implementada |
| 2.2 | Subtarefa | Comprovação de que as regras detectam violações | 2.2-architecture-rules-proof.md | CP-42 | 2.1 | 1h | implementada |
| 3 | História | Build automático no GitHub e guia de uso | 3-ci-and-readme.md | CP-38 | 1, 2 (somente a 3.2) | 2h | implementada |
| 3.1 | Subtarefa | Workflow de build no GitHub Actions | 3.1-github-actions-build.md | CP-43 | — | 1h | implementada |
| 3.2 | Subtarefa | README do projeto | 3.2-readme.md | CP-44 | 1.2, 2.1 | 1h | implementada |

**Total do épico:** 6h

**Ordem de execução:** 3.1 → 1.1 → 1.2 → 2.1 → 2.2 → 3.2. A 3.1 vem primeiro para que o GitHub já verifique as demais tarefas.

## Fechamento

Respostas do desenvolvedor em 2026-12-24:
- Código integrado na `main`; subida local, saúde e informações validadas em runtime.
- Workflow Build aprovado na `main` (CA1 da 3.1).
- Resultado em pull request não validado, pois ainda não houve pull request (CA2 da 3.1; CEN-06.2 e CEN-06.3).
- A `main` tem proteção, com exceção para o usuário do desenvolvedor. Diverge do CA3 da 3.1 e da rastreabilidade da RN-20 no `plan.md`, que previam nenhuma proteção. Regra vigente: PLT-RN-20 em `docs/capabilities/platform.md`.

Épico encerrado em 2026-12-24 por /sdd:close.
