# NativeWebApp

![OS](https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![MinVersion](https://img.shields.io/badge/MinVersion-17-red)
![SDK](https://img.shields.io/badge/SDK-37-yellowgreen)
![License](https://img.shields.io/badge/License-GPL--3.0-orange)

NativeWebApp перетворює будь-який вебсайт на вебзастосунок у повноекранному режимі та без рамок за допомогою системної WebView Android. Кожен вебзастосунок зберігає власні налаштування, і його можна запустити з ярлика на головному екрані, точно як нативний застосунок.

Цей проєкт є підтримуваним форком [Native Alpha](https://github.com/cylonid/NativeAlphaForAndroid) від cylonid, перейменованим на NativeWebApp. Весь початковий код ліцензовано під GNU General Public License v3.0; цей форк повністю зберігає ліцензію та початкові примітки про авторські права. Зміни задокументовано у [журналі змін](changelog.md).

## Мови

Цей README також доступний іншими мовами: [English](README.md), [Deutsch](README.de.md), [Español](README.es.md), [Português (Brasil)](README.pt.md), [Magyar](README.hu.md), [Slovenščina](README.sl.md), [Hrvatski](README.hr.md), [Slovenčina](README.sk.md), [Čeština](README.cs.md), [Italiano](README.it.md), [Français](README.fr.md).

## Що він робить

NativeWebApp показує один вебсайт на вебзастосунок у вікні на весь екран без рамок, яке забезпечує системна WebView Android. Кожен вебзастосунок є окремим записом у застосунку, його можна закріпити в лаунчері як ярлик з власною іконкою високої роздільності, і він має власну конфігурацію:

* перелік вебзастосунків у стилі шухляди застосунків: адаптивна сітка показує кілька вебзастосунків у ряді; торкання до favicon або заголовка відкриває вебзастосунок; жести проведення видаляють вебзастосунок або відкривають його налаштування
* перелік вебзастосунків із сортуванням: ручний порядок перетягуванням, за назвою або за датою створення, вибирається з меню застосунку
* JavaScript, cookie та сторонні cookie
* опціональний блокувальник реклами зі списками фільтрів на вибір користувача (до 8 джерел)
* контейнер-пісочниця: вебзастосунок працює у повністю відокремленому процесі, тому cookie та дані не спільні; можливі кілька сеансів входу на той самий сайт
* user agent, зокрема вибір актуальних рядків user agent браузерів, які автоматично оновлюється раз на день безпосередньо у застосунку (whatismybrowser.com) і згрупований за браузером та платформою (Chrome, Edge, Firefox, Safari, Brave, Opera, Vivaldi, Yandex Browser на десктопних і мобільних платформах), плюс власний запис для ручного введення
* доступ до розташування, камери та мікрофона
* повноекранний режим для кожного вебзастосунку: коли вимкнений, панелі стану та навігації залишаються видимими
* темний режим, режим робочого столу, відновлення сеансу та поведінка при запуску
* біометричний захист доступу для кожного вебзастосунку

Інші переваги:

* favicon завантажуються автоматично і будь-коли можуть бути завантажені знову тривалим натисканням на заголовок вебзастосунку; ланцюжок резервних шляхів (пряме завантаження /favicon.ico та служба іконок DuckDuckGo) охоплює сайти, які не віддають іконку напряму; маленькі іконки масштабуються до розміру показу
* навігація жестами мультитач та системним жестом назад (одна сторінка назад в історії)
* режим кіоску та примусовий темний режим за часовим проміжком
* пошук на сторінці з навігацією між збігами, збереження зображення через контекстне меню
* Safe Browsing увімкнено за замовчуванням із перемикачем для кожного вебзастосунку та зрозумілим діалогом помилок SSL
* явна конфігурація мережевої безпеки: змішаний вміст блокується за замовчуванням і дозволений лише для вебзастосунків з явною згодою HTTP
* доступ WebView до файлів вимкнено, якщо вебзастосунок не є ціллю file://; вбудовані сторінки помилок віддаються через androidx WebViewAssetLoader
* перелік вебзастосунків (URL та налаштування для кожного) виключено з резервних копій ADB та хмари явними правилами резервного копіювання
* відкриття зовнішніх URL використовує точне порівняння хостів (рівний або піддомен); посилання mailto відкриваються через ACTION_SENDTO; імена завантажених файлів декодуються та очищаються
* ключі доступу (WebAuthn) і поліпшена інтеграція з менеджером паролів

## Версії

Існує рівно одна версія NativeWebApp, і це та, що збирається з цього репозиторію. Немає редакції Plus, платного варіанту чи збірки з обмеженими функціями; кожна з перелічених вище функцій включена. APK підписано самоствореним, неофіційним сертифікатом підпису.

## Завантаження

Попередньо зібрані APK публікуються для кожного випуску на [сторінці GitHub Releases](https://github.com/sickrager/NativeWebApp/releases). Поточна версія завжди доступна як [останній випуск](https://github.com/sickrager/NativeWebApp/releases/latest). Завантажте APK, перенесіть його на пристрій та встановіть (дозволивши встановлення з невідомих джерел). Ідентифікатор застосунку: `com.sickrager.nativewebapp`, тож застосунок можна встановити поруч з оригінальним Native Alpha.

Альтернативно зберіть його самі за допомогою Android Studio або через включений робочий процес GitHub Actions (артефакти з'являються на вкладці "Actions").

## Вимоги

* Android 17 (рівень API 37) або новіший
* актуальна системна WebView Android; NativeWebApp покладається на системну WebView і не постачається з власним рушієм браузера

## Помітні відмінності від апстріму

* Нативний рушій блокування реклами збирається в самому репозиторії з вирівнюванням сторінки 16 КБ (NDK 28), що робить застосунок придатним до встановлення на сучасних пристроях з 16 КБ та прийнятним для Google Play.
* Автоматизовані зборки APK через GitHub Actions при кожному push, зі стабільним ключем підпису та автоматичною публікацією випусків.
* Уся база коду мігрувала на Kotlin.

## Часті питання

<details>
<summary>П: Навіщо мені цей застосунок, якщо будь-який мобільний браузер вміє те саме?</summary>
Мобільні браузери зазвичай можуть створювати ярлики з nativним виглядом, лише якщо вебсайт пропонує PWA-маніфест. Більшість їх не має. Крім того, у звичайному браузері неможливо налаштувати різні параметри для кожного сайту.
</details>

<details>
<summary>П: Чи можу я тримати кілька сеансів входу на той самий сайт?</summary>
Так, за допомогою функції пісочниці.
</details>

<details>
<summary>П: Чи є цей застосунок окремим браузером з власним рушієм?</summary>
Ні. Він покладається на вбудовану в систему WebView Android. Завжди підтримуйте свою реалізацію WebView актуальною.
</details>

<details>
<summary>П: Чи існує версія Plus чи платна версія з більшими функціями?</summary>
Ні. Існує лише одна версія NativeWebApp, зібрана з цього репозиторію, і вона містить усі функції. Попередньо зібрані APK доступні на сторінці Releases.
</details>

<details>
<summary>П: Де взяти APK?</summary>
На сторінці GitHub Releases цього репозиторію або зібравши самостійно. Дивіться вище розділ «Завантаження».
</details>

## Помітні використані бібліотеки
* [JSoup](https://jsoup.org/)
* [AdblockAndroid](https://github.com/Edsuns/AdblockAndroid) (вбудовано в репозиторій, вирівняно на 16 КБ)
* [Android About Page](https://github.com/medyo/android-about-page)
* [AboutLibraries](https://github.com/mikepenz/AboutLibraries)
* [Drag & Drop n ' Swipe Recyclerview](https://github.com/ernestoyaquello/DragDropSwipeRecyclerview)
* [Robolectric](https://github.com/robolectric/robolectric), [Espresso](https://developer.android.com/training/testing/espresso/) для тестування

## Ліцензія
NativeWebApp це вільне програмне забезпечення: ви можете використовувати, вивчати, поширювати та покращувати його за бажанням. Воно ліцензовано під [GNU General Public License v3.0](LICENSE), опублікованою Free Software Foundation. NativeWebApp базується на [Native Alpha for Android](https://github.com/cylonid/NativeAlphaForAndroid) від cylonid; зміни задокументовані у [журналі змін](changelog.md). Вбудований модуль `adblock-client` містить частини рушія блокування реклами DuckDuckGo, ліцензованого під Apache License 2.0, зі збереженими примітками про авторські права.

## Ліцензійна угода з кінцевим користувачем
THIS SOFTWARE IS PROVIDED "AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE DISCLAIMED. IN NO EVENT SHALL THE AUTHOR BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
