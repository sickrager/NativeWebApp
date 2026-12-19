
# NativeWebApp v1.16.1 (Português (Brasil))

O NativeWebApp é um projeto de código aberto independente, publicado sob GPL-3.0. Existe apenas uma versão do aplicativo; os APKs pré-compilados estão disponíveis na página de versões do GitHub.

## Notas da versão v1.16.1

- Correção: Os changelogs localizados no aplicativo ainda mostravam a versão anterior após v1.16.0; os arquivos de idioma agora são mantidos na raiz do repositório e agrupados pela CI, então cada idioma volta a mostrar a seção atual (fixes #321)
- Alteração: A análise estática de código com Detekt e Android Lint agora roda na CI com baselines congeladas; novos achados falham a compilação e os existentes ficam registrados nos arquivos de baseline (refs #324)
- Alteração: A lógica de decisão da tela WebView agora é coberta por testes herméticos para sandbox e contêineres, gestos de múltiplos toques e insets de janela; a lógica foi extraída para helpers testáveis sem mudanças de comportamento (refs #249)

Notas completas (inglês): RELEASE_NOTES.md
