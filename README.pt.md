# NativeWebApp

![OS](https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![MinVersion](https://img.shields.io/badge/MinVersion-17-red)
![SDK](https://img.shields.io/badge/SDK-37-yellowgreen)
![License](https://img.shields.io/badge/License-GPL--3.0-orange)

O NativeWebApp transforma qualquer site em um web app de tela cheia e sem bordas usando o WebView do sistema Android. Cada web app mantém suas próprias configurações e pode ser iniciado por um atalho na tela inicial, exatamente como um app nativo.

Este projeto é um fork mantido do [Native Alpha](https://github.com/cylonid/NativeAlphaForAndroid) de cylonid, renomeado para NativeWebApp. Todo o código original está licenciado sob a GNU General Public License v3.0; este fork mantém a licença e os avisos de direitos autorais originais na íntegra. As modificações estão documentadas no [changelog](changelog.md).

## Idiomas

Este README também está disponível em outros idiomas: [English](README.md), [Deutsch](README.de.md), [Español](README.es.md), [Magyar](README.hu.md), [Slovenščina](README.sl.md), [Hrvatski](README.hr.md), [Slovenčina](README.sk.md), [Čeština](README.cs.md), [Italiano](README.it.md), [Français](README.fr.md), [Українська](README.uk.md).

## O que ele faz

O NativeWebApp exibe um site por web app em uma janela de tela cheia e sem bordas baseada no WebView do sistema Android. Cada web app é uma entrada separada no aplicativo, pode ser fixado no launcher como atalho com seu próprio ícone em alta resolução e carrega sua própria configuração:

* lista de web apps estilo gaveta de aplicativos: uma grade responsiva mostra vários web apps por linha; tocar no favicon ou no título abre o web app; gestos de deslizar removem um web app ou abrem suas configurações
* lista de web apps ordenável: ordem manual por arrastar e soltar, por nome ou por data de criação, selecionável no menu do app
* JavaScript, cookies e cookies de terceiros
* bloqueador de anúncios opcional com listas de filtros selecionáveis pelo usuário (até 8 fontes)
* contêiner de sandbox: o web app roda em um processo totalmente separado, portanto cookies e dados não são compartilhados; várias sessões do mesmo site são possíveis
* user agent, incluindo uma seleção de strings de user agent de navegadores atuais que é atualizada automaticamente uma vez por dia diretamente no app (whatismybrowser.com) e agrupada por navegador e plataforma (Chrome, Edge, Firefox, Safari, Brave, Opera, Vivaldi, Yandex Browser em plataformas de desktop e móveis), além de uma entrada personalizada para inserção manual
* acesso a localização, câmera e microfone
* modo de tela cheia por web app: quando desativado, as barras de status e navegação permanecem visíveis
* modo escuro, modo desktop, restauração de sessão e comportamento de inicialização
* proteção de acesso biométrica por web app

Outros destaques:

* os favicons são baixados automaticamente e podem ser baixados novamente a qualquer momento por um toque longo no título do web app; uma cadeia de fallback (download direto de /favicon.ico e o serviço de ícones do DuckDuckGo) cobre sites que não servem um ícone diretamente; ícones pequenos são ampliados para o tamanho de exibição
* navegação por gestos multitoque e o gesto de voltar do sistema (uma página para trás no histórico)
* modo quiosque e modo escuro forçado por período de tempo
* busca na página com navegação entre ocorrências, salvar imagem pelo menu de contexto
* Safe Browsing ativado por padrão com um interruptor por web app e um diálogo claro de erros SSL
* configuração explícita de segurança de rede: conteúdo misto é bloqueado por padrão e permitido apenas para web apps com consentimento HTTP explícito
* o acesso a arquivos do WebView é desativado, salvo quando o web app é um destino file://; as páginas de erro incluídas são servidas pelo androidx WebViewAssetLoader
* a lista de web apps (URLs e configurações por web app) é excluída dos backups de ADB e da nuvem por regras de backup explícitas
* a abertura de URLs externas usa uma comparação exata de host (igual ou subdomínio); links mailto abrem via ACTION_SENDTO; nomes de arquivos baixados são decodificados e higienizados
* passkeys (WebAuthn) e integração aprimorada com o gerenciador de senhas

## Versões

Existe exatamente uma versão do NativeWebApp, e é a compilada deste repositório. Não há edição Plus, variante paga nem build com recursos restritos; todos os recursos listados acima estão incluídos. O APK é assinado com um certificado próprio e não oficial.

## Download

APKs pré-compiladas são publicadas para cada release na [página de Releases do GitHub](https://github.com/sickrager/NativeWebApp/releases). A versão atual está sempre disponível como o [último release](https://github.com/sickrager/NativeWebApp/releases/latest). Baixe o APK, transfira-o para o seu dispositivo e instale-o (permitindo a instalação de fontes desconhecidas). O ID do aplicativo é `com.sickrager.nativewebapp`, portanto o app pode ser instalado junto ao Native Alpha original.

Alternativamente, compile-o você mesmo com o Android Studio ou pelo fluxo de trabalho do GitHub Actions incluído (os artefatos aparecem na aba "Actions").

## Requisitos

* Android 17 (nível de API 37) ou mais recente
* um WebView do sistema Android atualizado; o NativeWebApp depende do WebView do sistema e não inclui seu próprio motor de navegação

## Diferenças notáveis em relação ao upstream

* O motor nativo de bloqueio de anúncios é compilado no próprio repositório com alinhamento de página de 16 KB (NDK 28), tornando o app instalável em dispositivos modernos de 16 KB e aceitável para o Google Play.
* Compilações automatizadas de APK via GitHub Actions a cada push, com chave de assinatura estável e publicação automática de releases.
* Toda a base de código migrada para Kotlin.

## Perguntas frequentes

<details>
<summary>P: Por que preciso deste app se qualquer navegador móvel faz o mesmo?</summary>
Navegadores móveis geralmente só conseguem criar atalhos com aparência nativa se o site oferecer um manifesto PWA. A maioria não oferece. Além disso, não é possível configurar definições diferentes por site em um navegador comum.
</details>

<details>
<summary>P: Posso manter várias sessões do mesmo site?</summary>
Sim, usando o recurso de sandbox.
</details>

<details>
<summary>P: Este app é um navegador dedicado com seu próprio motor?</summary>
Não. Ele depende do WebView do Android integrado ao sistema. Mantenha sempre atualizada a sua implementação do WebView.
</details>

<details>
<summary>P: Existe uma versão Plus ou paga com mais recursos?</summary>
Não. Existe apenas uma versão do NativeWebApp, compilada deste repositório, e ela contém todos os recursos. Há APKs pré-compiladas na página de Releases.
</details>

<details>
<summary>P: Onde consigo o APK?</summary>
Na página de Releases do GitHub deste repositório, ou compilando você mesmo. Veja a seção Download acima.
</details>

## Bibliotecas usadas de destaque
* [JSoup](https://jsoup.org/)
* [AdblockAndroid](https://github.com/Edsuns/AdblockAndroid) (incluído no repositório, alinhado a 16 KB)
* [Android About Page](https://github.com/medyo/android-about-page)
* [AboutLibraries](https://github.com/mikepenz/AboutLibraries)
* [Drag & Drop n ' Swipe Recyclerview](https://github.com/ernestoyaquello/DragDropSwipeRecyclerview)
* [Robolectric](https://github.com/robolectric/robolectric), [Espresso](https://developer.android.com/training/testing/espresso/) para testes

## Licença
O NativeWebApp é Software Livre: você pode usá-lo, estudá-lo, compartilhá-lo e melhorá-lo à vontade. Ele está licenciado sob a [GNU General Public License v3.0](LICENSE), publicada pela Free Software Foundation. O NativeWebApp é baseado no [Native Alpha for Android](https://github.com/cylonid/NativeAlphaForAndroid) de cylonid; as modificações estão documentadas no [changelog](changelog.md). O módulo incluído `adblock-client` contém partes do motor de bloqueio de anúncios do DuckDuckGo, licenciado sob a Apache License 2.0, com os avisos de direitos autorais preservados.

## Contrato de Licença de Usuário Final
THIS SOFTWARE IS PROVIDED "AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE DISCLAIMED. IN NO EVENT SHALL THE AUTHOR BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
