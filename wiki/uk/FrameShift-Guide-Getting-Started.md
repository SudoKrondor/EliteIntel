# FrameShift Command: перші кроки

Ця сторінка проведе вас від завантаження до робочого [FrameShift Command](FrameShift-Command): як його встановити,
підключити до журналу гри, зорієнтуватися в меню, оновлювати й берегти свої дані.

[[youtube:36dxfPQ5I5Y]]

---

## Встановлення

Завантажте FrameShift Command зі сторінки випусків Домініка:
**[github.com/Domo1702/frameshift-command](https://github.com/Domo1702/frameshift-command/releases/latest)**

- **Windows:** запустіть інсталятор `.exe`. FrameShift Command потребує Microsoft Edge WebView2, який є на більшості
  комп'ютерів; якщо у вас його немає, інсталятор завантажить його сам, тож залишайтеся онлайн. Інсталятор не має
  цифрового підпису, тому Windows може попередити вас перед запуском.
- **Linux (x86-64):** встановіть `.deb` або `.rpm` своїм менеджером пакетів або зробіть AppImage виконуваним і
  запустіть його (деяким дистрибутивам для AppImage потрібен FUSE). FrameShift Command потребує WebKitGTK 4.1 і
  GTK 3; пакети DEB і RPM підтягують їх самі.

**Відеоуроки:** Dominik готує серію відеоуроків з FrameShift Command на своєму YouTube-каналі: **[youtube.com/@Hajdek-M8](https://www.youtube.com/@Hajdek-M8)**.

---

## Підключення журналу гри

Elite Dangerous записує в журнал усе, що ви робите. FrameShift Command читає його і ніколи не змінює. І ніколи
нікуди його не вивантажує.

### Де лежить журнал

| Конфігурація | Де шукає FrameShift Command |
|---|---|
| Windows | `Saved Games\Frontier Developments\Elite Dangerous` у вашій теці користувача |
| Linux, Steam із Proton (також Flatpak Steam) | Префікс Proton гри, у `steamapps/compatdata/359320`, у кожній вашій бібліотеці Steam |
| Linux, інші лаунчери (Lutris, Heroic та інші) | Сам не знаходить: скористайтеся **Browse** |

### Перший запуск

1. Запустіть FrameShift Command. Поки жодного командира не завантажено, Dashboard показує **WELCOME, COMMANDER**.
2. Якщо теку журналу знайдено, з'явиться напис **Journal folder detected on this computer.** Натисніть **Import
   detected journals**.
3. Якщо ні, натисніть **Connect journals**. Відкриється **Settings → Journal Connection**. Натисніть **Browse**,
   виберіть теку, потім натисніть **Import & watch**.

Спершу FrameShift Command імпортує всю історію вашого журналу. Якщо ви граєте роками, це може трохи потривати. Далі
він стежить за новими рядками, поки ви граєте. Він запам'ятовує теку й наступного запуску підключається сам.

**Disconnect** на тій самій сторінці налаштувань припиняє стеження. Те, що вже імпортовано, лишається.

![Вітальна картка FrameShift Command](images/fsc-guide-welcome.png)

### Вибір командира

Випадний список угорі вікна визначає, чиї записи ви бачите. **Following active commander** показує того, ким ви
граєте зараз. Біля кожного командира вказано режим гри: **Live**, **Live Odyssey** або **Legacy**. Legacy має власні
записи; Live і Live Odyssey мають спільні.

Поруч видно ваші кредити, корабель і систему. Кредити між завантаженнями гри є оцінкою: вони уточнюються щоразу, коли
ви завантажуєте гру.

### Чи є з'єднання?

Смуга вгорі кожної сторінки показує стан з'єднання з журналом, **Last sync** і **Data sources**, які ви ввімкнули.

| Стан | Що означає |
|---|---|
| **Watching** | Підключено. Нові події з'являються, поки ви граєте. |
| **Importing** | Читає історію вашого журналу. |
| **Disconnected** | Теку журналу не підключено. |
| **Simulated** | Ви дивитеся змодельований повтор, а не власні записи. |
| **Error** | Щось пішло не так. Перевірте теку в **Settings → Journal Connection**. |

### Спробувати без гри

**Try simulated replay** на вітальній картці завантажує вигаданого командира, щоб ви могли все роздивитися. Банер
повідомляє **SIMULATED REPLAY · All commander records shown here are simulated.**, а **Advance replay** просуває
повтор уперед. Повтор ніколи не чіпає ваших справжніх записів і не робить жодних онлайн-запитів.

Щоб вийти з нього, знову підключіть теку журналу: **Settings → Journal Connection → Import & watch**.

---

## Головне меню

Меню ліворуч починається з Dashboard, далі йдуть три групи. У **Settings → Display & Replay → Interface** параметр
**Navigation layout** перемикає між **Full sidebar**, **Icon rail** і **Automatic**.

| Сторінка | Для чого вона | Посібник |
|---|---|---|
| **Dashboard** | Ваш корабель, система й станція з першого погляду та відкриття цього візиту. | [Dashboard](FrameShift-Guide-Dashboard) |
| **GALAXY INTELLIGENCE** | | |
| **System Search** | Пошук систем, станцій і послуг навколо вас. | [Пошук систем](FrameShift-Guide-System-Search) |
| **HGE Finder** | Де шукати High Grade Emissions із потрібним матеріалом. | [Пошук систем](FrameShift-Guide-System-Search#пошук-hge) |
| **Missions** | Прийняті місії, їхній прогрес і запропонований порядок зупинок. | [Торгівля](FrameShift-Guide-Trade#місії) |
| **Materials** | Ваші матеріали й де взяти ще. | [Матеріали та інженерія](FrameShift-Guide-Materials-Engineering#матеріали) |
| **Commodities** | Де купувати й продавати, торгові маршрути та ваш вантаж. | [Торгівля](FrameShift-Guide-Trade#товари) |
| **OPERATIONS** | | |
| **Engineering** | Інженери, креслення й плани модифікацій. | [Матеріали та інженерія](FrameShift-Guide-Materials-Engineering#інженерія) |
| **Ships & Builds** | Ваш флот, модулі на складі й збережені збірки. | [Кораблі та збірки](FrameShift-Guide-Ships-Builds) |
| **Mining** | Живий кокпіт видобутку і пошук гарячих точок. | [Видобуток і бій](FrameShift-Guide-Mining-Combat#видобуток) |
| **Combat Operations** | Живий бойовий кокпіт: ваш корабель, ваша ціль, нагороди й облігації. | [Видобуток і бій](FrameShift-Guide-Mining-Combat#бойові-операції) |
| **Navigation** | Route Planner: імпорт маршрутів Spansh і політ за ними. | [Навігація та носій](FrameShift-Guide-Navigation-Carrier#планувальник-маршрутів) |
| **Explorer** | Тіла, сканування, ваш прокладений маршрут, екзобіологія й непродані заробітки. | [Дослідження](FrameShift-Guide-Exploration) |
| **Powerplay** | Ваша присяга, ранг і заслуги та системи-цілі. | [Powerplay](FrameShift-Guide-Powerplay) |
| **Fleet Carrier** | Ваш носій флоту, його послуги й стрибки. | [Навігація та носій](FrameShift-Guide-Navigation-Carrier#носій-флоту) |
| **UTILITIES** | | |
| **AI Search** | Запитання про ваші записи з вашим власним ключем OpenAI. | [Налаштування](FrameShift-Guide-Settings#пошук-зі-ші) |
| **Market Alerts** | Збережені ринкові пошуки, які перевіряються знову, поки FrameShift Command відкрито. | [Торгівля](FrameShift-Guide-Trade#ринкові-сповіщення) |
| **Galaxy Map** | Список систем, які ви відвідали. | [Пошук систем](FrameShift-Guide-System-Search#карта-галактики) |
| **Settings** | Журнал, відображення, сповіщення, голос, приватність і дані. | [Налаштування](FrameShift-Guide-Settings) |

---

## Оновлення

**Windows.** FrameShift Command перевіряє наявність нової версії під час запуску і щошість годин. Коли вона є, банер
називає її. Нічого не завантажується, доки ви не натиснете **Update now**. Тоді застосунок закривається, встановлює
оновлення й відкривається знову. Ваші налаштування й дані журналу зберігаються. **Remind me later** ховає банер.
Перевірити вручну або вимкнути автоматичну перевірку можна в **Settings → Data & Updates → Application Updates**.

**Linux.** У Linux оновлення ручні. Завантажте новіший пакет зі сторінки випусків і встановіть його поверх старого
так само, як встановлювали. Ваші дані лишаються.

---

## Ваші дані

Усе, що знає FrameShift Command, зберігається в одній базі даних на вашому комп'ютері, `frameshift.sqlite`:

- **Windows:** `%APPDATA%\com.frameshift.command\`
- **Linux:** `~/.local/share/com.frameshift.command/`

**Settings → Data & Updates → Database & Diagnostics → Read diagnostics** показує точний шлях. Ключів API (OpenAI,
EliteHub) у базі немає: вони зберігаються в сховищі облікових даних вашої системи (Windows Credential Manager або
GNOME Keyring чи KWallet у Linux).

### Резервна копія

Натисніть **Settings → Data & Updates → Database & Diagnostics → Export SQLite backup** і збережіть файл
`frameshift-backup.sqlite`. У ньому ваші приватні записи журналу, тож тримайте його при собі. Збережених макетів
сторінок у ньому немає.

### Відновлення

Кнопки відновлення немає. Щоб відновити вручну:

1. Закрийте FrameShift Command.
2. Перенесіть поточний `frameshift.sqlite` і файли поруч із ним, що закінчуються на `-wal` і `-shm`, у безпечне
   місце.
3. Скопіюйте резервну копію в цю теку й перейменуйте її на `frameshift.sqlite`.
4. Запустіть FrameShift Command.

Справжнім записом є ваші журнали. Якщо базу колись буде втрачено, досить перенести її вбік і знову імпортувати
журнали, і ваш командир відновиться. Те, що існує лише у FrameShift Command, як-от збережені збірки й маршрути,
потребує резервної копії.

---

## Мова

**Settings → Language & Voice** має два окремі вибори.

- **Application language:** **Follow Elite Dangerous**, **Follow operating system** або **Choose manually**.
  FrameShift Command доступний англійською, німецькою, французькою, іспанською, російською та бразильською
  португальською. Нова установка бере мову операційної системи. Переклади нові, і носії мов ще їх перевіряють.
  Кілька підписів лишаються англійською.
- **Speech language:** **Match application language** або будь-яка з шести мов. Можна, наприклад, читати
  німецькою, а слухати англійською. Мовлення потребує голосового рушія: див.
  [Налаштування, голос і приватність](FrameShift-Guide-Settings#голосові-оголошення).

---

## З Elite Intel

Запустіть Elite Intel поруч із FrameShift Command, і VEGA зможе відкривати його сторінки голосом, промовляти його
оголошення голосом вашого корабля й вести вас за планами, які ви в ньому складаєте. Як з'єднати два застосунки,
читайте на сторінці [FrameShift Command з Elite Intel](FrameShift-Elite-Intel).
