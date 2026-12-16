# NativeWebApp v1.15.3 (Português (Brasil))

O NativeWebApp é um fork mantido do Native Alpha (cylonid), publicado sob GPL-3.0. Existe apenas uma versão do aplicativo; os APKs pré-compilados estão disponíveis na página de versões do GitHub.

## Notas da versão v1.15.3
- Mudança: o aplicativo não bloqueia mais a orientação da tela em retrato; em celulares, tablets e dobráveis ele segue a orientação do dispositivo, e girar a tela preserva a sessão do web app porque as mudanças de orientação são tratadas sem reiniciar a activity (resolves #263)
- Correção: downloads de URLs blob: agora são concluídos; antes falhavam silenciosamente porque o DownloadManager do sistema não consegue buscar URLs blob internas do navegador. O blob é lido dentro da página via JavaScript e salvo em Downloads; arquivos acima de 64 MB são rejeitados e um aviso é exibido quando o JavaScript está desativado para o web app (resolves #265)
- Novo: layout de dois painéis em telas ampliadas (840dp ou mais, p. ex. tablets e dobráveis na horizontal): os blocos ficam à esquerda, deslizar um bloco para a direita abre as configurações dele no painel direito, e tocá-lo continua abrindo o web app; em telas menores o aplicativo mantém o layout de painel único sem alterações (resolves #260)

Notas completas (inglês): RELEASE_NOTES.md
