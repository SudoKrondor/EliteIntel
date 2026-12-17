# FrameShift Command: Dashboard

Dashboard є інформаційною консоллю корабля у FrameShift Command: ваш командир і корабель, система, у якій ви
перебуваєте, станція, на якій ви стоїте, і те, що ви знайшли в цій системі за цей візит. Усе береться з журналу гри,
тож працює й офлайн.

![Dashboard FrameShift Command](images/fsc-guide-dashboard.png)

---

## Панелі

Наведіть курсор на значення, щоб побачити, звідки й коли воно взялося. Значення, про яке журнал ще не повідомив
FrameShift Command, показано як **Unavailable** або невідоме; FrameShift Command не вгадує.

### COMMANDER / SHIP

Ваше ім'я, ранг, **Power Allegiance**, **Squadron**, **Balance** і **Local Rep**, а також корабель, на якому ви
летите, і його **Jump Range**, **Cargo Capacity**, **Fuel Capacity**, **Hull Integrity**, **Shield Strength**,
**Rebuy Cost** і **DPS (Burst)**. Дальність стрибка з позначкою **max** є максимумом самої гри, а не значенням для
вашого поточного завантаження. **Current Loadout** відкриває корабель на сторінці
[Ships & Builds](FrameShift-Guide-Ships-Builds).

### CURRENT SYSTEM

**Allegiance**, **Government**, **Security**, **Economy**, **Population** і **Controlling faction** системи, її
координати, а також скільки тіл, тіл із кільцями й станцій ви там спостерігали. Лічильники показують те, що бачив
ваш журнал, а не повний перепис. Зірка біля назви додає систему до улюблених. **View System Details** відкриває її в
[System Search](FrameShift-Guide-System-Search).

Зображення радара є прикрасою, а картинки системи й станції є ілюстрацією, а не справжнім місцем.

### Панель станції

Її заголовок каже, де ви: **STATION DOCKED AT**, **CURRENT LOCATION — NOT DOCKED** або
**CURRENT LOCATION — ON FOOT**. Коли ви пристиковані, вона показує тип станції, відстань від зорі прибуття, фракцію,
**Landing pads** і **Station state**, а потім плитки **Station services**. Станцію теж можна позначити зіркою як
улюблену.

Плитки показують послуги, які заявила станція. Підсвічена плитка, на яку можна клацнути, відкриває відповідну сторінку:

| Плитка | Відкриває |
|---|---|
| **Outfitting** | Пошук модулів у [System Search](FrameShift-Guide-System-Search#найближчий-продавець-модуля) |
| **Shipyard** | [Ships & Builds](FrameShift-Guide-Ships-Builds) |
| **Commodities Market** | [Commodities](FrameShift-Guide-Trade#товари) |
| **Mission Board** | [Missions](FrameShift-Guide-Trade#місії) |
| **Traders** | Торговців матеріалами й технологічних брокерів у [System Search](FrameShift-Guide-System-Search) |

FrameShift Command ніколи не виводить послуги станції з її типу. Якщо в журналі немає списку послуг, він пише
**No verified service list available.** Якщо ввімкнено EDSM (**Settings → Providers & Privacy → EDSM**), він також
перевіряє дані спільноти EDSM про станцію і позначає їх **Community Reported**. Дані з журналу позначено
**Journal Confirmed**.

### AI SEARCH / ASSISTANT

Поле для запитання, наприклад "nearest material trader". Стрілка відкриває **AI Search** із вже вписаним запитанням;
воно не надсилається, доки ви не надішлете його самі. Потрібні ваш власний ключ OpenAI і ваша згода. Доти в полі
написано **Optional · configure in Settings**. Див. [Пошук зі ШІ](FrameShift-Guide-Settings#пошук-зі-ші).

### Кнопка маршруту

Коли в галактичній карті прокладено маршрут, на панелі інструментів з'являється **Explorer route · N waypoints**.
Вона відкриває маршрут на сторінці [Explorer](FrameShift-Guide-Exploration).

---

## Відкриття в поточній системі

Унизу **Current System Discoveries** збирає те, що FrameShift Command помітив у цій системі за цей візит, у трьох
панелях:

- **Mining:** гарячі точки й незаймані кільця. **Open Mining** веде на [Mining](FrameShift-Guide-Mining-Combat).
- **HGE:** підтверджені й передбачені High Grade Emissions. **Open HGE Finder** веде на
  [HGE Finder](FrameShift-Guide-System-Search#пошук-hge).
- **Exobiology:** зведена картка, коли тут можливе життя. **Open Explorer** показує подробиці.

Позначте запис прочитаним або відхиліть його. Хрестик угорі панелі очищає її для цього візиту. Перетягніть нижній
край, щоб зробити вікно вищим чи нижчим; кнопка скидання повертає автоматичну висоту.

---

## Сповіщення про прибуття

Коли ви стрибаєте в систему, FrameShift Command повідомляє, що там варто знати:

| Сповіщення | Коли |
|---|---|
| **High Grade Emissions confirmed** | Ваш журнал показує в цій системі HGE, яке ще не зникло. Показано, скільки часу лишилося. |
| **Potential HGE materials** | Стан і приналежність фракції системи відповідають правилам для матеріалу HGE. Це передбачення, а не сигнал. |
| **Pristine mining hotspot identified** / **Mining hotspot detected** | Ви картографували тут кільце з гарячими точками або, якщо ввімкнено Spansh, у Spansh є повідомлення про них для цієї системи. |

Сповіщення з'являється на кілька секунд маленькою карткою. **Open details** веде в потрібне місце: підтверджене HGE
у **Confirmed in current system** на HGE Finder, передбачене в **Find candidate systems** із уже вписаним матеріалом,
сповіщення про видобуток у Mining. Кілька прибуттів стають у чергу. Кожне сповіщення також потрапляє в Current System
Discoveries, тож його можна прочитати пізніше.

Сповіщення надходять лише під час живої гри. Вони не спрацьовують для історії журналу, у змодельованому повторі або
для системи, у якій ви перебуваєте, коли запускається FrameShift Command: спершу потрібен один стрибок.

Передбачені HGE залежать від станів фракцій, які змінюються, а дані Spansh можуть бути застарілими.

### Налаштування спливних вікон

У **Settings → Notifications & Overlay**:

- **Notification destination:** **FrameShift Command only** (типово), **Elite Dangerous game overlay only**,
  **Both application and game overlay** або **Popup notifications disabled**. Коли спливні вікна вимкнено,
  сповіщення все одно потрапляють у Current System Discoveries.
- **Popup duration:** 3, 5 або 10 секунд. **Play one notification sound** додає звук.
- **Notification categories:** вимкніть **HGE** або **Mining**, щоб зовсім прибрати ці сповіщення.

Варіанти з ігровим оверлеєм показують картки поверх самої гри. Вони працюють **лише у Windows**: у Linux сповіщення
показуються тільки у FrameShift Command. Про монітор, положення й розмір читайте в розділі
[Налаштування](FrameShift-Guide-Settings#сповіщення-та-оверлей). FrameShift Command також може промовляти сповіщення
про HGE і видобуток, щойно ви ввімкнете [голосові оголошення](FrameShift-Guide-Settings#голосові-оголошення).

---

## MATERIALS COLLECTED

Коли під час гри ви підбираєте матеріали, угорі Dashboard з'являється сповіщення **MATERIALS COLLECTED**. Воно
перелічує останні знахідки, скільки їх у вас відносно ліміту і скільки ще місця (**space left**). Воно зникає через
30 секунд, або закрийте його хрестиком.

---

## Налаштування вигляду

**Customize** на панелі інструментів відкриває налаштування Dashboard. Натисніть **Done**, щоб закрити їх.

- **Spacing:** **Compact** або **Comfortable**.
- **Show unlisted station services:** показує також послуги, яких станція не заявила, сірим кольором і з позначкою
  **Not listed**.
- **Save layout**, **Load saved** і **Reset default** зберігають і відновлюють макет Dashboard. Макети зберігаються
  у сховищі вікна застосунку, а не в базі даних, тож резервна копія бази їх не містить.

---

## З Elite Intel

Скажіть *«відкрий дашборд у фреймшифті»*, і VEGA відкриє цю сторінку у FrameShift Command. Коли ввімкнено голосові
оголошення і **Speak through Elite Intel**, VEGA промовляє сповіщення про прибуття голосом вашого корабля. Див.
[Голосове керування](FrameShift-Voice-Control) і [FrameShift Command з Elite Intel](FrameShift-Elite-Intel).
