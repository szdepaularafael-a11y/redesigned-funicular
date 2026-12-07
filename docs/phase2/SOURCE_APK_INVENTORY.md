# Inventário técnico dos APKs anexados

Inspeção realizada como contêiner ZIP (nomes e contagem de entradas), sem executar os APKs nem descompilar bytecode.

| Arquivo enviado | Tamanho aproximado | Entradas ZIP | Observações visíveis |
|---|---:|---:|---|
| SetEdit (2017) | 57 KB | 19 | Contém `classes.dex`, `AndroidManifest.xml`, layouts e ícones; é um pacote muito pequeno/antigo. |
| Automate 1.54.0 | 9.97 MB | 3.679 | Inclui bibliotecas nativas para múltiplas ABIs e recursos/assets próprios. |
| aShellYou 8.1.1 | 24.24 MB | 1.077 | Inclui bibliotecas nativas para múltiplas ABIs e recursos Material. |
| Shizuku 13.6.0 | 2.60 MB | 945 | Inclui bibliotecas nativas para múltiplas ABIs e assets do próprio projeto. |

## Conclusão

Esses arquivos não podem ser simplesmente fundidos em um único APK: são aplicativos independentes com manifestos, dependências, assinaturas e ciclos de vida próprios. A integração adequada requer APIs públicas e componentes autorizados. O projeto inclui uma capa original e mantém os binários de terceiros fora do aplicativo.

A inspeção ZIP não comprova a licença, a compatibilidade de runtime nem a segurança interna dos binários. Esses itens exigem análise específica antes de qualquer reutilização.
