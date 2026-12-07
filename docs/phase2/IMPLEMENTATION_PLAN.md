# Plano de implementação

## Fase 1 — Base de repositório
- Projeto Kotlin/Compose.
- Workflow de build Android.
- Console com lista de comandos permitidos.
- Diagnósticos básicos locais.

## Fase 2 — Núcleo formal
- Lexer/parser e AST tipada.
- Capability registry e política de risco.
- Testes unitários reais.

## Fase 3 — Persistência e recibos
- Room, histórico paginado, preferências.
- Estado de execução e evidências de verificação.

## Fase 4 — Integrações
- Shizuku API oficial.
- Fluxo de autorização, desconexão e indisponibilidade.
- Sem fallback para contornar autorização.

## Fase 5 — Automação
- Grafo tipado, validação, limites e cancelamento.
- Exportação/importação com schema versionado.

## Fase 6 — Release
- Testes de integração e UI.
- Revisão de licenças e segurança.
- Build release assinado pelo proprietário.
