# NativeWebApp v1.15.2 (Português (Brasil))

O NativeWebApp é um fork mantido do Native Alpha (cylonid), publicado sob GPL-3.0. Existe apenas uma versão do aplicativo; os APKs pré-compilados estão disponíveis na página de versões do GitHub.

## Notas da versão v1.15.2
- Novo: quando o conteúdo principal de uma página não pode ser carregado (por exemplo, sem conexão), o aplicativo mostra uma página de erro localizada com um botão para tentar novamente em vez de uma página em branco; erros de sub-recursos são ignorados (resolves #264)
- Novo: os favicons são armazenados em cache por sete dias; o ícone em cache aparece imediatamente, uma atualização com falha mantém o anterior e ao desativar um aplicativo web o cache dele é apagado (resolves #250)
- Novo: a sessão de um aplicativo web é restaurada quando o Android encerrou o processo em segundo plano; a página continua de onde parou, um início a frio continua abrindo o endereço base (resolves #247)
- Mudança: TalkBack: o botão de adicionar, a navegação para voltar e os blocos dos aplicativos web anunciam rótulos localizados, o bloco informa o nome do aplicativo web e os botões de busca na página atendem ao mínimo de 48dp (resolves #251)
- Mudança: reforço de CI: uma publicação exige uma tag livre, uma seção de registro de alterações preenchida e uma issue de release aberta; cada execução verifica a paridade de chaves, marcadores e CDATA dos arquivos de tradução (resolves #283)

Notas completas (inglês): RELEASE_NOTES.md
