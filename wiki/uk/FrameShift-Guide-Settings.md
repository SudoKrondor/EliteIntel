# FrameShift Command: налаштування, голос і приватність

FrameShift Command працює з вашим журналом гри на вашому комп'ютері. Усе, що виходить у мережу, і все, що він
промовляє вголос, вмикаєте ви тут. Ця сторінка розповідає про **Settings**, голосові оголошення, сторінку AI Search і
про те, що і коли залишає ваш комп'ютер.

---

## Розділи налаштувань

| Розділ | Що в ньому |
|---|---|
| **Journal Connection** | Тека журналу: **Browse**, **Import & watch**, **Disconnect**. Див. [Перші кроки](FrameShift-Guide-Getting-Started#підключення-журналу-гри). |
| **Display & Replay** | **Text size**, **Navigation layout**, **Compact interface**, **Always on top (this session)** і змодельований повтор. |
| **Notifications & Overlay** | Де показуються спливні вікна відкриттів, як довго і які саме. Див. нижче. |
| **Tactical HUD — Experimental** | HUD, що малюється поверх вашого кокпіта. Див. [Tactical HUD](FrameShift-Guide-Tactical-HUD). |
| **Language & Voice** | Мова застосунку й мова мовлення. Див. [Перші кроки](FrameShift-Guide-Getting-Started#мова). |
| **Voice Announcements** | Голосовий рушій, голоси і що промовляється. Див. нижче. |
| **Providers & Privacy** | Кожен онлайн-сервіс із власним перемикачем. Див. нижче. |
| **Integrations** | З'єднання з Elite Intel. Див. кінець цієї сторінки. |
| **Data & Updates** | **Export SQLite backup**, **Read diagnostics** і оновлення. Див. [Перші кроки](FrameShift-Guide-Getting-Started#ваші-дані). |

**Always on top (this session)** тримає FrameShift Command поверх інших вікон, доки ви його не закриєте; це не
зберігається.

---

## Сповіщення та оверлей

Ці налаштування визначають, як з'являються сповіщення про відкриття й прибуття. Коли спливні вікна вимкнено,
сповіщення все одно потрапляють у Current System Discoveries на
[Dashboard](FrameShift-Guide-Dashboard#відкриття-в-поточній-системі).

**Popup Delivery**
- **Notification destination:** **FrameShift Command only** (типово), **Elite Dangerous game overlay only**,
  **Both application and game overlay** або **Popup notifications disabled**.
- **Popup duration:** 3, 5 або 10 секунд. **Play one notification sound:** типово вимкнено.

**Discovery Alerts**
- **Notification categories:** **Exobiology**, **Mining**, **HGE**, **Powerplay**, **Combat**, **Navigation**.
  Вимкнення категорії зупиняє нові сповіщення цього типу, і спливні вікна, і історію.
- **Show sample collection cards:** картка для кожного генетичного зразка з прогресом і орієнтовною вартістю.

**Game Overlay** (лише Windows)
- Показує картки поверх гри. Спершу виберіть пункт призначення, що включає ігровий оверлей; потім задайте **Monitor**
  (**Automatic — game client** знаходить екран, на якому гра), **Position**, **Popup size** і **Opacity**.
- Рядок стану повідомляє, чи бачить FrameShift Command гру. Картки показуються лише тоді, коли гра на передньому
  плані. **Test overlay** надсилає тестову картку: поверніться в гру протягом 30 секунд, щоб її побачити.
- Грайте у вікні без рамок або у віконному режимі. Ексклюзивний повноекранний режим може ховати картки.

У Linux параметри ігрового оверлея сірі, а сповіщення показуються лише у FrameShift Command.

---

## Голосові оголошення

FrameShift Command може промовляти свої сповіщення: про HGE, екзобіологію, гарячі точки видобутку тощо. Він
використовує Supertonic, ті самі 45 голосів, що й Elite Intel, які генеруються на вашому власному комп'ютері. Для
мовлення нічого не надсилається в мережу.

### Встановлення голосового рушія

Голосового рушія немає в інсталяторі. Встановіть його один раз у **Settings → Voice Announcements**:

1. У Linux сторінка показує лише **Install the voice engine**, доки ви його не встановите; налаштування голосу
   з'являються після цього. У Windows відкрийте вкладку **Voice Library**.
2. Натисніть **Download & install Supertonic** (близько 155 МБ). Файли завантажуються, перевіряються й
   розпаковуються.
3. Коли в полі з'явиться **Verified and installed**, усе готово. Відтепер усе працює офлайн.

На ігровому комп'ютері немає інтернету? **Import original archives** приймає натомість два оригінальні завантажені
файли.

### Вкладки

- **General:** **Enable voice announcements** (вимкнено, доки ви не ввімкнете). **Announcement level** вибирає
  **Important discoveries and samples** (типово) або **All enabled categories**. Також **Master speech volume**,
  **Global speech rate**, **Suppress repeated announcements during this system visit** і **Test announcement**.
- **Voice Assignments:** чотири категорії, кожна з власним голосом, гучністю, швидкістю й перемикачами:
  - **HGE:** **Confirmed HGEs**, **Predicted HGE opportunities**, **Expiring confirmed signals**.
  - **Exobiology:** **Biological signals**, **Genetic samples**, **Completed analysis**, **High-value findings**.
  - **Mining:** **Confirmed hotspots**, **Confirmed pristine reserves**, **Community-reported prospects**.
  - **Other:** події Powerplay, попередження бойового кокпіта й навігаційні підказки. Типово вимкнено.
- **Voice Library:** перегляд 45 голосів, **Play Sample**, щоб послухати голос, і призначення його категорії.
- **Advanced:** потоки процесора, звуковий кеш і **Choose model storage folder**, щоб зберігати голоси деінде.

**Stop Playback** угорі одразу вимикає звук. **Notification categories** вище теж діють: тип сповіщень, який ви там
вимкнули, не промовляється.

### Куди йде звук

- **Windows:** **Speech output device** вибирає пристрій виведення, або **Windows default output**. Якщо вибраний
  пристрій зникне, мовлення зупиниться, доки ви не виберете інший.
- **Linux:** мовлення звучить через типовий пристрій виведення системи, через PipeWire або PulseAudio (або ALSA, де
  повзунок гучності не діє). Спрямуйте його в налаштуваннях звуку.

Коли Elite Intel підключено, ці репліки замість нього може промовляти VEGA: див. [З Elite Intel](#з-elite-intel).

---

## Постачальники та приватність

Кожен онлайн-сервіс має власний перемикач у **Settings → Providers & Privacy**, і всі вони спочатку вимкнені. Жоден
не працює під час змодельованого повтору. Дані спільноти можуть бути застарілими: FrameShift Command показує, коли
зроблено кожен запис.

- **EDSM:** **Allow EDSM system lookups**. Подробиці про станції й системи з EDSM для System Search, HGE Finder,
  Missions, Explorer і Dashboard.
- **Spansh:** **Allow Spansh nearby searches**. Пошук навколо системи: станції, послуги, ринки, кандидати HGE і
  гарячі точки видобутку.
- **Powerplay Intelligence:** **Enable EliteHub community data** додає дані Powerplay з EliteHub на сторінку
  Powerplay. Ключ EliteHub необов'язковий.
- **Exobiology Intelligence:** **Allow Canonn read-only system lookups** додає спостереження життя від спільноти
  Canonn.
- **OpenAI Assistant:** для AI Search, див. нижче.
- **EDData** тут немає: його перемикач, **Allow EDData queries (system and filters)**, розташований на сторінці
  [Commodities](FrameShift-Guide-Trade).

---

## Пошук зі ШІ

AI Search відповідає на запитання про ваші власні записи: кораблі, матеріали, інженерів, місії й збережені збірки.
Він також може накидати збірку корабля. Він використовує OpenAI з вашим власним ключем, і за використання ви платите
OpenAI. Усе інше у FrameShift Command працює без нього.

### Налаштування

1. Отримайте ключ API в OpenAI.
2. Відкрийте **Settings → Providers & Privacy → OpenAI Assistant**.
3. Увімкніть **Allow on-demand AI sharing of commander context**.
4. Вставте ключ у **API key** і натисніть **Store key securely**. Стан зміниться на **Key configured**.
5. Виберіть **Model**. **Remove key** знову видаляє ключ.

### Запитання

Відкрийте **AI Search** з меню або пишіть у поле на Dashboard. Введіть запитання й натисніть стрілку. Відповіді
будуються з того, що записав ваш журнал, плюс уже збережених записів спільноти з сервісів, які ви ввімкнули. AI
Search нічого не шукає наживо, тож перевіряйте ціни й наявність у грі. Розмова не зберігається: вона очищається,
коли ви змінюєте командира.

### Чернетка збірки

Попросіть корабель для певної справи, наприклад для дослідження чи видобутку ядер. Відповідь може містити до трьох
карток **Starter draft** з вартістю, дальністю стрибка, вантажем і енергією. **Apply draft to planner** відкриває
чернетку на [Ships & Builds](FrameShift-Guide-Ships-Builds), де планувальник обчислює справжні показники. Нічого не
зберігається, доки ви не збережете самі. Перш ніж купувати, перевірте інженерів і наявність.

### Що надсилається

Лише коли ви натискаєте «надіслати»: ваше запитання і записи, які ШІ просить у FrameShift Command, як-от ваша
поточна система, матеріали, кораблі, інженери, місії й нещодавні збережені збірки. Ваше ім'я користувача прибирається
зі шляхів до файлів. OpenAI отримує вказівку не зберігати запит. Жоден запит ніколи не надсилається через те, що
сталося в грі.

---

## Що залишає ваш комп'ютер

З вашого журналу нічого не вивантажується: ні сам журнал, ні ім'я вашого командира, ні ваша історія. Вивантаження в
Inara чи EDDN немає.

| Перемикач | Що надсилається | Коли |
|---|---|---|
| **Automatically check for updates** (увімкнено від початку) | Запит до сторінки випусків на GitHub; жодних даних командира | Під час запуску і щошість годин; завантаження лише тоді, коли ви натискаєте **Update now** |
| **Allow EDSM system lookups** | Назви систем, які ви шукаєте | Коли ви шукаєте; коли прибуваєте в систему; у фоні для систем прокладеного маршруту |
| **Allow Spansh nearby searches** | Система, навколо якої ви шукаєте, радіус і ваші фільтри | Коли ви шукаєте; також після кожного стрибка, для кандидатів HGE і гарячих точок видобутку поблизу |
| **Enable EliteHub community data** | Назви систем, вибрані держава (Power) і стан | Коли ви шукаєте, а також під час **Automatic Powerplay refresh**, яке повторно використовує результати десять хвилин |
| **Allow Canonn read-only system lookups** | Назва системи, у якій ви перебуваєте | Під час прибуття або коли ви натискаєте **Refresh community data** |
| **Allow EDData queries** (сторінка Commodities) | Назва системи, товар і радіус | Коли ви шукаєте ринки через EDData |
| **Allow on-demand AI sharing of commander context** | Ваше запитання й записи, які просить ШІ | Лише коли ви надсилаєте запитання |
| **Download & install Supertonic** | Звичайне завантаження з GitHub | Лише коли ви це натискаєте |
| **Enable Elite Intel connection** | Команди сторінок і репліки мовлення, лише всередині вашого комп'ютера | Поки з'єднання активне |

---

## З Elite Intel

**Settings → Integrations → Elite Intel** з'єднує FrameShift Command з Elite Intel, запущеним на тому самому
комп'ютері. Увімкніть **Enable Elite Intel connection**, і VEGA зможе відкривати сторінки FrameShift Command, вмикати
й вимикати його Tactical HUD і використовувати ваші збережені збірки, маршрути й цілі Powerplay. Коли ввімкнено
голосові оголошення і **Speak through Elite Intel**, VEGA промовляє оголошення FrameShift Command голосом вашого
корабля, тож два застосунки ніколи не говорять одночасно. Див. [FrameShift Command з Elite Intel](FrameShift-Elite-Intel)
і [Голосове керування](FrameShift-Voice-Control).
