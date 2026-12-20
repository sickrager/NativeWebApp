
# NativeWebApp v1.16.6 (Português (Brasil))

O NativeWebApp é um projeto de código aberto independente, publicado sob GPL-3.0. Existe apenas uma versão do aplicativo; os APKs pré-compilados estão disponíveis na página de versões do GitHub.

## Notas da versão v1.16.6

- Correção: o WebView agora recebe o fluxo de toque completo; IDs estáveis de ponteiro, dominância de direção e supressão de pinça evitam navegações para trás incorretas e ações de gesto duplicadas, mantendo a navegação horizontal com dois e três dedos (refs #351)
- Alteração: o recarregamento vertical com dois dedos é substituído pelo puxar para atualizar com um dedo no topo da página usando a configuração de recarregamento existente; os botões de zoom visíveis são ocultados e o indicador de atualização termina ao concluir o carregamento da página, em erros do frame principal e ao chegar a 100 % (refs #351)

Notas completas (inglês): RELEASE_NOTES.md
