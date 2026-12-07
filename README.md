# NEXUS OMEGA X — CYBORG SYSTEM

Projeto-base Android nativo (Kotlin + Jetpack Compose), preparado para ser enviado a um repositório GitHub e compilado por GitHub Actions.

## O que já está implementado nesta base revisada
- Capa original NEXUS incluída em `app/src/main/res/drawable-nodpi/nexus_cover.png`.
- Telas principais com rolagem vertical; console e histórico usam áreas de conteúdo próprias para manter os controles acessíveis.
- Interface nativa compacta com navegação principal: Início, Console, Sistema e Histórico.
- Registro de comandos tipados e lista permitida (não executa texto arbitrário em shell).
- Comandos locais reais: `help`, `capabilities list`, `diagnostics system`, `battery status`, `memory status`, `history`.
- Resultados marcados como consulta, bloqueio ou falha; não há sucesso fictício para operações privilegiadas.
- Histórico em memória durante a sessão.
- Workflow GitHub Actions que compila o APK de depuração e publica o artefato.

## Limites importantes desta primeira base
Os APKs enviados (SetEdit, Automate, aShellYou e Shizuku) foram inspecionados como arquivos ZIP/APK, incluindo contagem e amostras de entradas; veja `docs/phase2/SOURCE_APK_INVENTORY.md`. Este projeto **não** descompila nem incorpora código binário desses aplicativos. A integração Shizuku, alterações de configurações do Android, automações avançadas, importação de módulos e reversão persistente ainda precisam ser implementadas e testadas individualmente. O nome de uma capacidade não significa que ela esteja habilitada.

O comando `animations inspect` está deliberadamente fora do registro inicial até existir uma implementação de leitura verificada para a API/dispositivo alvo. O projeto não tenta contornar permissões negadas.

## Abrir no GitHub pelo celular
1. Baixe e extraia o ZIP.
2. Crie um repositório vazio no GitHub, por exemplo `nexus-omega-x-cyborg`.
3. Envie **o conteúdo da pasta**, mantendo a estrutura e o diretório `.github/workflows`.
4. Abra a aba **Actions** e aguarde o workflow `Android Debug APK` terminar.
5. Entre na execução concluída, abra **Artifacts** e baixe `nexus-omega-debug-apk`.
6. Extraia o artefato ZIP para obter `app-debug.apk`.

Não envie arquivos APK de terceiros para o repositório. Verifique as licenças e os avisos antes de reutilizar qualquer código de projeto externo.

## Build local
Abra a pasta no Android Studio recente com suporte a Kotlin 2.0 / AGP 8.7.3, sincronize o Gradle e execute `:app:assembleDebug`.

## Próximas fases recomendadas
1. Persistência Room e testes unitários do parser.
2. Integração oficial Shizuku API com verificação de autorização e desconexão.
3. Executor por capacidades com política de risco e recibos verificáveis.
4. Diagnósticos mais completos e leitura pós-operação.
5. Editor de automação com validação de grafo.
6. Testes instrumentados em dispositivo real.

## Licenças
Este scaffold é código original de integração/produto e não inclui código-fonte dos APKs anexados. Consulte `THIRD_PARTY_NOTICES.md` e `REUSE_MANIFEST.md`.
