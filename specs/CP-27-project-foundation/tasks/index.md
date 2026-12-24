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
| 1 | História | Aplicação sobe com banco e informa a sua saúde | 1-local-startup-and-health.md | — | — | 2h | pendente |
| 1.1 | Subtarefa | Migration inicial, padrões do JPA e versões fixas das imagens | 1.1-baseline-migration.md | — | — | 1h | pendente |
| 1.2 | Subtarefa | Consulta de saúde e de informações | 1.2-health-and-info.md | — | 1.1 | 1h | pendente |
| 2 | História | Build recusa violações de arquitetura | 2-architecture-rules.md | — | — | 2h | pendente |
| 2.1 | Subtarefa | Pacotes dos contextos e regras aplicadas ao código | 2.1-context-packages-and-rules.md | — | — | 1h | pendente |
| 2.2 | Subtarefa | Comprovação de que as regras detectam violações | 2.2-architecture-rules-proof.md | — | 2.1 | 1h | pendente |
| 3 | História | Build automático no GitHub e guia de uso | 3-ci-and-readme.md | — | 1, 2 (somente a 3.2) | 2h | pendente |
| 3.1 | Subtarefa | Workflow de build no GitHub Actions | 3.1-github-actions-build.md | — | — | 1h | pendente |
| 3.2 | Subtarefa | README do projeto | 3.2-readme.md | — | 1.2, 2.1 | 1h | pendente |

**Total do épico:** 6h

**Ordem de execução:** 3.1 → 1.1 → 1.2 → 2.1 → 2.2 → 3.2. A 3.1 vem primeiro para que o GitHub já verifique as demais tarefas.
