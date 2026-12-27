
# CHANGELOG (українська)

Цей документ містить новини поточного випуску українською. Повна історія (англійською): changelog.md

## Version 1.17.8

- Виправлення: якщо нативна перевірка влучання повертає UNKNOWN_TYPE, для довгого натискання на зображення додається обмежений резервний механізм DOM; враховуються лише візуально влучений елемент і його дочірні зображення з видимим прямокутником, що містить точку дотику, а приймаються лише URL-адреси HTTP(S); нативне розпізнавання зображень, завантаження PDF і наявні завантаження blob: залишаються незмінними, а фактичний ефект ще належить підтвердити на пристрої (refs #389)

## Version 1.17.7

- Зміна: DOM-діагностику відсутнього пункту «Зберегти зображення» розширено стеком елементів, URL-адресою сторінки та додатковим вимірюванням на початку дотику; початковий результат буферизується до відкриття меню, поведінка меню та завантажень залишається незмінною, а фактичну причину на пристрої ще належить підтвердити (refs #389)

## Version 1.17.6

- Зміна: додано DOM-діагностику відсутнього пункту «Зберегти зображення»; позиція дотику, ланцюжок елементів і кандидати зображень записуються до необов’язкового діагностичного журналу без зміни поведінки меню або завантажень; фактичну причину на пристрої ще належить підтвердити (refs #389)

## Version 1.17.5

- Зміна: додано діагностику відсутнього пункту «Зберегти зображення» та відхилення порожніх URL зображень; фактичну причину на пристрої ще належить підтвердити за записаними даними HitTest (refs #389)
- Зміна: додано діагностику області перегляду та запобігано подвійному застосуванню вже оброблених inset-областей вікна; фактичну причину й ефект на пристрої ще належить підтвердити (refs #390)

## Version 1.17.4

- Нове: Налаштування блокувальника реклами тепер пропонують кнопку «Оновити список фільтрів». Вона негайно завантажує всі налаштовані списки фільтрів, показує перебіг, успіх або помилку та деактивується під час оновлення (refs #385)

## Version 1.17.3

- Виправлення: Вбудований журнал змін тепер підтримує обидва префікси маркерів, що використовуються в мовних файлах; розділи 1.17.1 і 1.17.2 знову показують свої записи, а попередня історія залишається читабельною (refs #381)

## Version 1.17.2

- Нове: Глобальні налаштування вебзастосунків тепер пропонують типову пісочницю для нових вебзастосунків. Значення застосовується рівно один раз під час створення; наявні вебзастосунки не змінюються, а перемикачі окремих застосунків і панелі інструментів зберігають попередню поведінку (refs #377)

## Version 1.17.1

- Нове: перемикач пісочниці знову доступний для окремого вебзастосунку та глобально на панелі інструментів. Ізольовані вебзастосунки зберігають власний профіль WebView; після підтвердженого вимкнення ізоляції використовується спільний типовий профіль без видалення наявних даних профілю (refs #360, refs #372)
- Виправлення: заголовки новин тепер використовують адаптивні розміри шрифту та ручний перенос слів, що запобігає розривам усередині слів без видимого дефіса; також виправлено німецьку друкарську помилку в тексті EULA (refs #367)

## Version 1.17.0

* Змінено: вебзастосунки тепер використовують окремі профілі WebView через AndroidX Multi-Profile замість попередньої пісочниці процесу. Оскільки це оновлення запускає кожен вебзастосунок із новим профілем, файли cookie та дані сайтів потрібно один раз відновити, тому можливо, доведеться увійти знову. Налаштування ваших вебзастосунків залишаються без змін (refs #246)

## Version 1.16.7

* Виправлено: під час відновлення вебзастосунків із повної резервної копії тепер зберігається стан пісочниці; застосунки з пісочницею отримують новий ідентифікатор контейнера замість повторного використання імпортованого, а застосунки без пісочниці отримують NO_CONTAINER (refs #357)
* Змінено: експериментальний жест трьома пальцями, його перемикач і всі пов’язані кодові шляхи видалено; горизонтальна навігація двома пальцями та оновлення потягуванням одним пальцем залишаються незмінними (refs #355)

## Version 1.16.6

* Виправлено: WebView тепер отримує повний потік торкальних подій; стабільні ідентифікатори вказівників, домінування напрямку та придушення жесту pinch запобігають хибній навігації назад і повторному виконанню дій жестів, водночас горизонтальна навігація двома й трьома пальцями зберігається (refs #351)
* Змінено: вертикальне перезавантаження двома пальцями замінено потягуванням одним пальцем униз у верхній частині сторінки з використанням наявного налаштування перезавантаження; видимі кнопки масштабування приховано, а індикатор оновлення завершується після завантаження сторінки, помилки головного фрейма та досягнення 100 % (refs #351)

## Version 1.16.5

* Виправлено: постійна передача торкальних подій залишається встановленою навіть після заміни зовнішнього торкального слухача WebView, тому навігація та перезавантаження двома пальцями працюють і при видимих елементах масштабування; пороги жестів, напрямки, рішення про споживання, навігація, перезавантаження та displayZoomControls залишаються незмінними (refs #343)

## Version 1.16.4

* Зміна: діагностичний випуск для відстеження торкальних подій від обробки в активності через контейнери, WebView, слухача та помічник жестів до виконання дії й завантаження сторінки; ідентифікатори жестів, порядкові номери, дані вказівників і обмежені підсумки рухів записуються для кожного процесу без зміни поведінки жестів (refs #339, refs #331, refs #341)

## Version 1.16.3

* Зміна: діагностичний випуск для з’ясування передавання торкальних подій у повідомленій проблемі з багатодотиковими жестами; події активності та слухача, фокус вікна й видимість подання тепер записуються, рутинне журналювання завантаження даних видалено, а одночасні записи до журналу синхронізовано без зміни поведінки жестів (refs #331, refs #336)

## Version 1.16.2

* Зміна: діагностичний випуск для повідомленої проблеми з багатодотиковими жестами; торкальні події, рішення жестів і виконані дії тепер записуються до необов’язкового діагностичного журналу без зміни поведінки (refs #331)

## Version 1.16.1

* Виправлення: Локалізовані журнали змін у застосунку після v1.16.0 все ще показували попередню версію; мовні файли тепер зберігаються в корені репозиторію та збираються CI, тому кожна мова знову показує поточний розділ (fixes #321)
* Зміна: Статичний аналіз коду за допомогою Detekt і Android Lint тепер виконується в CI із замороженими baseline; нові зауваження зривають збірку, а наявні фіксуються у baseline-файлах (refs #324)
* Зміна: Логіку прийняття рішень екрана WebView тепер покрито герметичними тестами для sandbox і контейнерів, багатодотикових жестів і вставок вікна (window insets); логіку без зміни поведінки винесено в допоміжні класи, що тестуються (refs #249)

## Version 1.16.0

* Нова функція: зашифроване повне резервне копіювання: всі вебзастосунки разом із їхніми налаштуваннями та порядком, а також глобальні налаштування можна експортувати в один файл, захищений паролем, та імпортувати на тому самому чи іншому пристрої; ключ виводиться за допомогою Argon2id, файл шифрується AES-256-GCM, імпортовані вебзастосунки завжди створюються як нові записи і зберігають свою початкову адресу (resolves #273)
* Нова функція: нагадування про резервні копії: якщо останній експорт повного резервного копіювання старший за 30 днів, застосунок показує стримане нагадування створити нову зашифровану резервну копію; нагадування можна назавжди вимкнути в налаштуваннях, і дані ніколи не залишають пристрій (resolves #262)

## Version 1.15.6

* Зміна: внутрішня реструктуризація екрана WebView: обробка завантажень, діалог SSL-попередження та зворотні виклики WebView тепер знаходяться в окремих модулях; поведінка та інтерфейс не змінюються (refs #268)
* Зміна: залишкові згадки про назву початкового проєкту було видалено з новин застосунку, файлів README, changelog'ів та заголовка поширення в налаштуваннях (resolves #308)

## Version 1.15.5

* Виправлення: сітка плиток більше не перестрибує помітно між різними кількостями стовпців під час прокручування або під час системних знімків прокручування; попередня кількість стовпців тепер оцінюється за шириною вікна замість нуля, невизначені ширини списку ігноруються, а кожна реальна зміна кількості стовпців записується до протоколу діагностики (виправляє знахідку повторної перевірки на пристрої виправлення сітки v1.15.4, refs #260)

## Version 1.15.4

* Виправлення: на розширених екранах (від 840 dp, напр. планшети та складані пристрої в альбомній орієнтації) сітка плиток у панелі списку двопанельного режиму тепер обчислює кількість стовпців із власної ширини панелі замість повної ширини екрана; раніше плитки стискалися в занадто багато вузьких стовпців, тож іконки більше не було розпізнати, а заголовки були обрізані (виправляє регресію, виявлену під час перевірки на пристрої версії v1.15.3, refs #260)

## Version 1.15.3

* Зміна: застосунок більше не блокує орієнтацію екрана у портретному режимі; на телефонах, планшетах і складаних пристроях він слідує орієнтації пристрою, а обертання екрана зберігає сеанс веб-програми, оскільки зміни орієнтації обробляються без перезапуску активності (resolves #263)
* Виправлення: завантаження з blob: URL-адрес тепер завершуються; раніше вони безшумно зазнавали невдачі, оскільки системний DownloadManager не може отримати blob-URL-адреси, внутрішні для браузера. Blob зчитується безпосередньо на сторінці за допомогою JavaScript і зберігається в папку «Завантаження»; файли понад 64 МБ відхиляються, а коли для веб-програми вимкнено JavaScript, показується підказка (resolves #265)
* Новинка: двопанельний макет на розширених екранах (840dp і більше, напр. планшети та складані пристрої в альбомній орієнтації): плитки залишаються ліворуч, проведення плитки праворуч відкриває її налаштування в правій панелі, а торкання, як і раніше, відкриває веб-програму; на менших екранах застосунок зберігає попередній однопанельний макет (resolves #260)

## Version 1.15.2

* Нове: коли основний вміст сторінки не вдається завантажити (наприклад, без інтернету), застосунок замість порожньої сторінки показує локалізовану сторінку помилки з кнопкою «Спробувати ще раз»; помилки окремих підресурсів ігноруються (resolves #264)
* Нове: значки сайтів зберігаються в кеші сім днів; значок із кешу з’являється миттєво, невдале оновлення зберігає попередній, а під час вимкнення вебзастосунку його кеш очищається (resolves #250)
* Нове: сеанс вебзастосунку відновлюється, коли Android завершив процес у фоні; сторінка продовжується з того місця, де зупинилася, холодний запуск, як і раніше, відкриває базову адресу (resolves #247)
* Зміна: TalkBack: кнопка додавання, навігація назад і плитки вебзастосунків оголошують локалізовані підписи, плитка вимовляє назву вебзастосунку, а кнопки пошуку на сторінці відповідають мінімуму 48dp (resolves #251)
* Зміна: зміцнення CI: публікація потребує вільного тега, заповненого розділу журналу змін і відкритого issue випуску; кожен запуск перевіряє паритет ключів, заповнювачів і CDATA файлів перекладу (resolves #283)

## Version 1.15.1

* Нове: URL-адреса, поділена з іншого застоску через меню поділу Android, відкриває діалог додавання вебзастоску з попередньо заповненою URL-адресою (resolves #266)
* Нове: стримана перевірка оновлень на сторінці інформації; раз на день застосунок надсилає запит до публічного GitHub API і показує повідомлення, коли доступна новіша версія (resolves #248)
* Виправлення: відкриття PDF без встановленого PDF-переглядача більше не призводить до збою; повідомлення вказує на відсутній переглядач (resolves #267)
* Зміна: діагностичний журнал більше не записує беззмістовну застарілу величину maxID (resolves #259)

## Version 1.15.0

* Зміна: екран використаних бібліотек побудовано на AboutLibraries 15.3.0 із сучасним інтерфейсом Compose (темний режим і вбудований пошук) (resolves #153)
* Виправлення: список пресетів user agent більше не показує візуально однакові записи кілька разів (resolves #269)
* Зміна: сторінка «Про застосунок» повідомляє, що екран використаних бібліотек доступний лише англійською (resolves #239)

## Version 1.14.1

* Виправлення: діалог новин знову показується після оновлення; застарілий поріг коду версії ніколи не спрацьовував із послідовними кодами (resolves #235)
* Виправлення: журнал змін показується мовою застосунку; поточний випуск перекладено, старіша історія залишається англійською (resolves #236)
* Виправлення: запис політики конфіденційності на сторінці «Про застосунок» відкриває локалізований файл для мови застосунку (resolves #237)
* Виправлення: панель головного екрана показує кольорову іконку застосунку замість простої білої версії (resolves #238)

## Version 1.14.0

* Нове: мову застосунку тепер можна вибрати в налаштуваннях; дванадцять мов і системна стандартна мова, застосовується негайно (resolves #223)
* Нове: сторінка «Про застосунок» відображається обраною мовою (refs #172)
* Нове: діалог новин доступний десятьма додатковими мовами; поточний випуск перекладено, старіші новини залишаються англійською (refs #172)
* Нове: описи в магазині (назва, короткий і повний текст) доступні тринадцятьма мовами (resolves #211)
* Нове: README та політика конфіденційності доступні на GitHub дванадцятьма мовами (refs #213)
* Зміна: усі фірмові зображення генеруються з одного нового логотипа; старі ресурси та назви native_alpha повністю вилучено (refs #210)
* Виправлення: вступні абзци базового README англійською знову англійською (refs #227)

## Version 1.13.0

* Feature: the app interface is now fully translated into twelve languages (German, English (en-GB), Spanish (incl. es-AR overrides), Italian, Brazilian Portuguese, Hungarian, Slovenian, Croatian, Slovak, Czech, French and Ukrainian); missing keys fall back to the base language (refs #172, #215)
* Change: the privacy policy now names only an email address and the GitHub repository as contact (no postal data) and documents both favicon services the host name is sent to (DuckDuckGo icon service and Google favicon service) (refs #214)

## Version 1.12.2

* Fix: favicons now also load for sites where every previous fetch path fails (no DuckDuckGo icon entry, unreachable /favicon.ico, bot protection), through a fourth fallback that fetches the largest available icon from the Google favicon service as PNG (resolves #195)
* Change: failed favicon fetches now record their cause (exception class and message per fetch path) in the diagnostic log, so field reports show why a path failed (refs #196)

## Version 1.12.1

* Fix: crash when swiping to delete a web app (introduced in v1.12.0): the swipe handler now reports the removal as handled, so the list library no longer removes the outdated position itself; deleting the last tile no longer crashes and middle positions remove the correct entry (resolves #192)
* Fix: favicons delivered as ICO containers now work: the largest embedded PNG is extracted and stored, so the DuckDuckGo icon-service fallback and many /favicon.ico files succeed instead of failing silently (resolves #195)

## Version 1.12.0

* Feature: optional diagnostic log on the About page (off by default): timestamps data manager saves/loads, swipe deletions, add-dialog results and favicon fetch paths, bounded to the last 64 KB and shareable like the crash log (resolves #196)
* Fix: favicon downloads now require decodable image data; bot-protection HTML answers or undecodable .ico files no longer stop the fallback chain, so sites behind bot protection get at least the icon-service fallback (resolves #195)

## Version 1.11.0

* Change: dependency cleanup (refs #153): the unmaintained Hasher JitPack library is replaced by an in-house SHA-256 helper with an identical output format, so existing backups remain restorable; the unmaintained easypermissions library is replaced by in-house permission handling in the web view (behaviour unchanged)
* Change: process-phoenix 2.1.2 -> 3.0.0 (API unchanged) and androidx.biometric 1.1.0 -> 1.4.0; the biometric support check now uses the same authenticators set as the prompt
* Fix: the changelog is now available in-app from the About page, rendered from the repository changelog
* Fix: deleting a web app via the swipe gesture works again in every sorting mode; the entry is removed from the list immediately and stays deleted after an app restart (resolves #192)

## Version 1.10.4

* Fix: duplicate entries on the used-libraries screen are now merged into a single card. The previous configuration only linked duplicates internally, while the screen still rendered one card per artifact; entries with the same group and title are now genuinely merged (refs #175)

## Version 1.10.3

* Fix: the used-libraries list is reduced to the release runtime dependencies; test and build-only libraries (e.g. the two Mockito variants, Espresso, Robolectric) are no longer listed, duplicate entries are merged and platform/BOM entries are excluded. All licensed runtime libraries remain fully listed (resolves #175)
* Fix: the web app titles in the app drawer are no longer clipped at the bottom of the tile; the drag handle is now an overlay in the top right corner instead of consuming vertical space (resolves #176)

## Version 1.10.2

* Fix: the used-libraries screen opened but stayed empty. Since AboutLibraries 12.x the Gradle plugin no longer hooks the JSON generation into the Android build automatically, so the libraries definition file was missing from the APK; the .android plugin only exists for newer, Compose-only versions. The CI workflow now generates aboutlibraries.json (res/raw) before every build (resolves #155)

## Version 1.10.1

* Fix: the used-libraries screen crashed with a NoSuchFieldError since v1.9.1: Material 1.14.0 removed the colorControlNormal attribute from its generated R class while AboutLibraries' view UI still references it at runtime. The v1.9.4 nonTransitiveRClass fix did not address this root cause, as the missing field lives in the Material library's own R class. Material Components is pinned back to 1.12.0, the last verified working version (resolves #155)

## Version 1.10.0

* Feature: the user agent presets are refreshed automatically once a day directly in the app from whatismybrowser.com and cover more browsers (Opera, Vivaldi on all platforms, Yandex Browser, Brave); the selection is grouped by browser and platform with two-line entries and a trailing custom entry for manual input. Bundled presets remain as the offline fallback; a failed refresh never clears the list (resolves #140)
* Refactor: the product flavours (standard, extended, extendedGithub) are removed; the app is built as a single variant with the unchanged applicationId com.sickrager.nativewebapp, so existing installations update in place; all settings sections are always visible now and the dark mode flavour gate is gone (resolves #142)
* Tests: the former live-website favicon tests are replaced by hermetic fixture tests via network seams and CI runs the full unit test suite on every pull request (JDK 21). This uncovered and fixed a bug where meta-refresh redirects kept the trailing quote of the target URL and therefore failed (resolves #163)

## Version 1.9.4

* Fix: the used-libraries screen no longer crashes with a NoSuchFieldError on colorControlNormal. The crash report introduced in v1.9.3 identified the root cause: AboutLibraries' view UI resolves com.google.android.material.R$attr.colorControlNormal at runtime, which no longer exists under the AGP default of non-transitive R classes. android.nonTransitiveRClass=false restores transitive R classes; the long-term fix is the Compose-based AboutLibraries of #153 (resolves #155)

## Version 1.9.3

* Diagnostics: every uncaught crash is now persisted with timestamp and stacktrace to a private log file and can be shared from the About screen ("Send crash log") without adb; the system crash dialog remains unchanged (diagnostics for #155, resolves #159)

## Version 1.9.2

* Fix: the used-libraries screen crashed on opening. AboutLibraries is updated to 12.2.4 (app library and root plugin), the last release that still provides the view-based UI; the 13.x Compose-only jump remains a separate item of #153. A debug log in the click path (tag "NativeWebApp", adb logcat -s NativeWebApp) captures the cause if the crash persists (resolves #155)

## Version 1.9.1

* Dependencies updated to the current stable versions (resolves part of #153): gson 2.11.0 to 2.15.0, material 1.12.0 to 1.14.0, navigation 2.8.9 to 2.9.8, work-runtime 2.10.0 to 2.12.0, robolectric 4.14.1 to 4.18.1, mockito 5.17.0 to 5.25.0. The major version jumps (biometric, aboutlibraries, process-phoenix) are deliberately not part of this release and remain separate items of #153

## Version 1.9.0

* Feature: the web app list can now be sorted via the app menu: manual order (drag and drop), by name A-Z and Z-A with locale-aware collation, or by creation age newest first and oldest first. The drag handle is hidden in computed sorting modes, the selected mode is persisted globally, and the manual order is restored when switching back. Existing web apps receive the migration date as creation date (resolves #147)

## Version 1.8.1

* Namespace cleanup: the code namespace is now com.sickrager.nativewebapp instead of the original code namespace; all sources, tests, the manifest and the sandbox generator were moved accordingly. The applicationId, the sandbox process names and the stored preferences are unchanged, so existing installations update in place with all web apps, sandboxes and settings preserved. Copyright and license notices of the original project remain untouched (resolves #141)

## Version 1.8.0

* Publication metadata: the privacy policy now carries the contact data of the fork maintainer (Christian Neuherz, Graz) instead of the original project; the release workflow marks every published release as LATEST unless it is a beta; version bump to 1.8.0 concludes the Android 16 compatibility series (resolves #145)

## Version 1.7.19

* Cleanup of deprecated APIs without behaviour change: windowOptOutEdgeToEdgeEnforcement (no effect since Android 16) and statusBarColor (deprecated since API 35) removed from the theme, and the dead systemUiVisibility save/restore in the video fullscreen path removed from the WebViewActivity (resolves #137, resolves #138, resolves #139)

## Version 1.7.18

* Fix: under enforced edge-to-edge the system bar insets are now applied as padding on all remaining screens; the toolbar on the settings screens sits below the status bar again and the floating action button on the main screen sits above the navigation bar; the keyboard never covers input fields (resolves #135)

## Version 1.7.17

* Fix for the back gesture: android:enableOnBackInvokedCallback is now set in the manifest, so androidx registers the OnBackPressedDispatcher bridge with the OnBackInvoked API; the system back swipe therefore reaches the back handling again instead of finishing the activity (resolves #133)

## Version 1.7.16

* Fix: the back swipe gesture now navigates back in the page history again; the back handling was moved from the deprecated Activity.onBackPressed to the OnBackPressedDispatcher, because on Android 16+ (targetSdk 36+) the deprecated method is no longer invoked and the system closed the app instead (resolves #131)

## Version 1.7.15

* Fix for the fullscreen fix: under enforced edge-to-edge (Android 15+) the system bar insets are now applied as padding on the content view, so with fullscreen disabled the page is laid out inside the status and navigation bars and the keyboard never covers inputs (resolves #129)

## Version 1.7.14

* Fix: the per-web-app fullscreen switch now works as expected; with fullscreen disabled the status bar and navigation bar are always visible and the page no longer draws behind them under enforced edge-to-edge (resolves #127)

## Version 1.7.13

* App drawer: a short tap on the favicon now opens the web app as well, not only the title (resolves #125)

## Version 1.7.12

* Audit follow-ups (findings 4 to 7): exact host comparison when opening URLs externally, mailto links now open via ACTION_SENDTO, download file names from Content-Disposition are decoded and sanitised against path traversal, and the privacy policy documents the favicon retrieval including the DuckDuckGo icon service fallback (resolves #123)

## Version 1.7.11

* The web app list is now displayed as an app drawer: a responsive grid with at least two tiles per row, each tile showing the favicon and the title; swipe actions, tap-to-open and the long-press favicon refresh remain unchanged (resolves #121)

## Version 1.7.10

* Security hardening (audit finding 3): the web app list (URLs and per-web-app settings, SharedPreferences WEBSITEDATA) is excluded from ADB and cloud backups via explicit backup rules, so it can no longer be extracted from a backup (resolves #116)

## Version 1.7.9

* Security hardening (audit finding 2): WebView file access is now disabled unless the web app itself is a file:// target; the bundled error pages are served over the androidx WebViewAssetLoader instead of file:// URLs, so web content can no longer reach local files through the file scheme (resolves #115)
* Fixed a build error in the WebViewAssetLoader integration: the asset domain constant is DEFAULT_DOMAIN in the current androidx.webkit version (resolves #115)

## Version 1.7.8

* Security hardening (audit finding 1): the cleartext decision is now made explicitly and centrally in a network security config; mixed content is blocked by default and only relaxed for web apps whose user explicitly consented to HTTP (resolves #114)

## Version 1.7.7

* The user agent presets now carry readable labels with the browser version, e.g. "Chrome 158 (Linux)" or "Firefox 162 (macOS)", and a verified Vivaldi 8.1 (Windows) preset was added (source: whatismybrowser.com) (resolves #111)

## Version 1.7.6

* Favicons that are smaller than the display size are scaled up proportionally and center-cropped, so tiny icons no longer appear small in the web app list (resolves #107)

## Version 1.7.5

* Documentation overhaul: README, in-app About page and release notes now describe the app accurately; removed references to a Plus version, documented the APK download via the GitHub Releases page, updated version badges to Android 17 / API level 37, removed the unused NativeWebApp + string resource (resolves #103)
* Fixed a build error caused by the removed NativeWebApp + string resource: the toolbar now always uses the plain app name, as there is only one version of the app (resolves #106)
* Removed the leftover Spanish definition of the NativeWebApp + string resource, which broke the release build (fatal lint error ExtraTranslation, resolves #106)

## Version 1.7.4

* Favicon download with fallback chain for sites that do not serve an icon directly (e.g. facebook.com, hofer.at, geizhals.at): direct /favicon.ico download and the DuckDuckGo icon service are tried as fallbacks (resolves #102)

## Version 1.7.3

* The favicon of a web app in the list can be re-downloaded via a long press on its title (resolves #98)

## Version 1.7.2

* New web apps are now created with the sandbox enabled by default; existing web apps remain unchanged (resolves #97)

## Version 1.7.1

* New in the web app settings: the custom user agent field offers a selection of current browser user agent strings for Chrome, Edge, Firefox and Safari on desktop and mobile platforms, sourced from whatismybrowser.com (resolves #96)

## Version 1.7.0

* Final release of the Kotlin migration: all classes converted to Kotlin across the beta series 1.7.0.1-beta to 1.7.0.4-beta (progresses #32)

## Version 1.7.0.4-beta

* Kotlin migration stage 4 (final): WebViewActivity converted to Kotlin; the build-time sandbox copy generator (createWebViewclassN) now derives the eight container activity copies from the Kotlin source; with this stage the codebase is fully Kotlin and the final 1.7.0 release can follow; no user-facing changes (progresses #32)

## Version 1.7.0.3-beta

* Kotlin migration stage 3: ShortcutDialogFragment converted to Kotlin with identical public APIs; no user-facing changes (progresses #32)

## Version 1.7.0.2-beta

* Kotlin migration stage 2: DataManager converted to Kotlin with identical public APIs (properties surface as the same Java getters/setters); no user-facing changes (progresses #32)

## Version 1.7.0.1-beta

* Start of the Kotlin migration beta series (1.7.0.x-beta): eight utility and model classes converted to Kotlin with identical public APIs; no user-facing changes; the goal is a fully Kotlin codebase at 1.7.0 (progresses #32)

## Version 1.6.4

* Material You: wallpaper-based dynamic color on Android 12+ with the existing palette as fallback; the open-source libraries screen now uses the app's Material 3 theme; the status bar color follows the active theme instead of a fixed signature color (resolves #31)
* Rebranding cleanup: the update-news dialog and the error pages now show the new app logo instead of the outdated logo of the original project; news dialog version heading corrected and extended (resolves #68)

## Version 1.6.3

* The app now requires Android 17 (API level 37): minSdk raised from 28, compile and target SDK raised to 37; build toolchain migrated to Android Gradle Plugin 9.5.3 and Gradle 9.9.3 (required for API 37): built-in Kotlin replaces the Kotlin plugin, removed options dropped by AGP 9, resource-ID switch statements converted to if/else
* Removed obsolete version branches: pre-Android-10 storage-permission flow for downloads (the DownloadManager needs no storage permission), pre-R system bar code, pre-Q checks in the dark-mode helper and the popup menu; removed the now unused WRITE/READ_EXTERNAL_STORAGE permissions (resolves #30)

## Version 1.6.2

* Web app list: every entry now shows the website favicon, fetched directly from the site (jsoup, /favicon.ico fallback) and cached on disk; a colored letter avatar is displayed as fallback (resolves #40)

## Version 1.6.1

* New app icon: abstract geometric mark in violet tones on a light violet background (adaptive launcher icon, shortcut icon and launch screen logo)
* App accent color changed from red to violet (#8E24AA): the complete Material 3 palette (light and dark theme, medium and high contrast variants), the status bar color and the shortcut backgrounds were recolored; error, swipe-action and neutral greys are unchanged (resolves #29)

## Version 1.6.0
First stable release of NativeWebApp, summarizing all changes since v1.5.2 of the original project:

* Project renamed to NativeWebApp (new application ID com.sickrager.nativewebapp, installable alongside the original); About screen, launcher and news pages now reflect the fork
* Vendored adblock-client module with 16 KB page-size alignment (NDK 28): installation on modern 16 KB devices
* Robust adblock initialization: a failing engine no longer crashes the app at launch or when opening web apps
* Fixed the launch crash of web apps introduced by the application-ID change (activities are resolved via the Java package name)
* Fixed crashes: biometric access toggle, image/download saving, long-tap context menu, settings save screen, sandbox restart loops
* Context menu: image saving and a find-in-page search bar with match navigation and counting
* Security: Safe Browsing is enabled by default with a per-web-app switch; the SSL error dialog names the affected page
* Passkeys (WebAuthn) enabled through the native androidx.webkit Credential Manager integration; explicit WebView autofill for password managers
* Dependency updates: jsoup 1.24.1, androidx.webkit 1.14.0
* Continuous APK builds via GitHub Actions with a stable signing key (debug APKs install as updates); releases are published on the GitHub Releases page

Wichtiger Hinweis: NativeWebApp ist ein Hobbyprojekt. Die Software wird ohne Garantie und ohne Gewährleistung bereitgestellt (GPL-3.0); die APKs sind mit einem selbst erzeugten, nicht offiziellen Signaturzertifikat signiert.


## Version 1.5.17
* Passkeys (WebAuthn) are now enabled in the WebView through the native androidx.webkit Credential Manager integration, in browser mode so requests are made for the loaded websites (resolves #8, upstream issue #204)
* Both WebViews now explicitly participate in autofill, improving URL-based suggestions from password managers such as Bitwarden (resolves #8, upstream #121)
* androidx.webkit updated from 1.13.0 to 1.14.0

## Version 1.5.16
* Fixed the build failure of 1.5.15: the new find-in-page vector drawables contained only the path data instead of the complete vector XML

## Version 1.5.15
* New "Find in page" feature: the web view context menu offers a search bar with match navigation (previous/next), live match counting and highlighting via the WebView find API (resolves #7, upstream issue #155)

## Version 1.5.14
* Updated jsoup from 1.14.1 (2021) to 1.24.1, pulling in several years of security and robustness fixes for favicon and metadata retrieval; jsoup is used for icon/title fetching and PWA manifest parsing (resolves #6, upstream issue #161)

## Version 1.5.13
* Safe Browsing is no longer globally disabled: it is enabled by default and can be switched per web app in the expert settings (resolves #5, upstream issue #229)
* The SSL error dialog now names the affected page explicitly, so the warning is no longer mistaken for a certificate problem of the app itself (resolves #5, upstream #37/#43)

## Version 1.5.12
* CI now generates and commits a stable debug signing key on the first build; all subsequent debug APKs are signed identically and can be installed as updates over an existing installation (resolves #17)

## Version 1.5.11
* Fixed sandbox crashes and restart loops: web apps with sandbox enabled but without a valid container id (e.g. inherited from the global web app template) now run without sandbox instead of restarting endlessly or crashing (resolves #18)
* Hardened SandboxManager: container and sandbox ids are validated before array access, and a missing web app during unregistration no longer crashes
* The global web app template can no longer advertise sandbox usage to inheriting web apps

## Version 1.5.10
* Fixed a regression from 1.5.9 where the context menu was never shown again after its first use (the popup menu reference was never reset)
* Added a "Save image" entry to the context menu when the long press hit an image; the download logic was extracted from the DownloadListener and is reused for image saving (resolves #19)
* Cookie header is only added to download requests when cookies exist for the URL

## Version 1.5.9
* Fixed crashes when saving images and downloads: aborting the download when the URL cannot be parsed instead of crashing on a null request, plus a null-safe MIME type check (resolves #3, upstream issue #109)
* Fixed crashes when long-pressing: the context menu now resolves menu items by ID with null checks instead of fixed index positions, and guards against a missing anchor view (resolves #3, upstream issue #115)
* Fixed crashes on the settings save screen: null-safe handling of app tasks and running app processes when closing web apps and killing sandbox processes (resolves #3, upstream issue #105)

## Version 1.5.8
* Fixed a compilation error in the biometric switch refactoring of 1.5.7 (self-referencing listener variable)

## Version 1.5.7
* Reimplemented the biometric access restriction toggle in the activity layer: the switch no longer races between data-binding listener and BiometricPrompt callback, fixing the crash when toggling it (resolves #1, upstream issue #230)

## Version 1.5.6
* Adblock diagnostics in the web view context menu now show the last filter list update time instead of the misleading "has downloaded" flag

## Version 1.5.5
* Updated in-app news pages (de/en) to reflect the NativeWebApp fork, new application ID, 16 KB page-size support and robust adblock initialization

## Version 1.5.4
* Robust adblock engine initialization: a failing or missing adblock engine no longer crashes the app at launch or when opening web apps; the app falls back to the plain WebView (resolves #2, upstream issue #180)

## Version 1.5.3
* Project renamed to NativeWebApp; About screen, privacy policy link and GitHub references now point to sickrager/NativeWebApp
* Vendored adblock-client module with 16 KB page-size alignment (NDK 28), fixing installation on 16 KB devices (resolves #4)
* Continuous APK builds via GitHub Actions

## Version 0.85.1
* Fixed an issue where the app could not restore a backup properly
* Fixed an issue where an unavailable favicon led to a crash during favicon retrieval 
## Version 0.85
* Custom icons supported
* Progress bar indicating reload added
* Custom user-agent option added
* Periodical page refresh option added
* Several minor fixes, e.g., new LibAdblockWebView version (causing a larger APK size)

## Version 0.84
* Web App label on mainscreen can be changed by user
* File downloads are supported
* Location access is supported (experimental)

## Version 0.83
* Multiple Web Apps will be kept open in background (similar to opened tabs in a mobile browser). This behaviour is limited by system settings and your device's RAM.
* Backup & Restore of NativeWebApp settings + Web Apps
* Refined "Go Back" behaviour to get back to NativeWebApp Main Screen from an openend Web App.
* New multi-touch gesture (two-finger down) to reload page.
 
## Version 0.82.1
* Removed Google Play Services dependency for displaying used open-source libraries to comply with F-Droid policy

## Version 0.82
* HTTP connection handling: Added an option "Allow HTTP" on Web App level. Upon establishing a HTTP connection for the first time, the user gets a prompt and can decide to allow HTTP within the currently opened Web App (i.e., the user will not get prompted again).
* SSL error handling: Alert dialog is shown, the user is advised to leave.
* Data savings: Added options to send "Save-data" HTTP header and to block the loading of images.
* Redesigned and restructured the Web App Settings + Global Settings page.
* Added PayPal donation button to About page.


