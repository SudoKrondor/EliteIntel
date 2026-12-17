# FrameShift Command: голосове керування

Коли [FrameShift Command підключено](FrameShift-Elite-Intel), ви можете відкривати його сторінки, не знімаючи рук
із джойстика, і вмикати й вимикати його Tactical HUD.

---

## Відкрити сторінку чи вкладку

Назвіть сторінку й скажіть «фреймшифт», щоб «Вега» знала, про який застосунок ідеться:

- *«Відкрий Materials у фреймшифті.»*
- *«Відкрий вкладку Manufactured у фреймшифті.»*
- *«Перемкни фреймшифт на Engineering Planner.»*
- *«Покажи HGE Finder у фреймшифті.»*

FrameShift Command переходить на цю сторінку, а «Вега» каже, яку саме відкрито. Назвіть вкладку, і сторінка
відкриється на ній. Назвіть лише сторінку, і вона відкриється на тій вкладці, де була востаннє.

![FrameShift Command, Materials, Manufactured](images/fsc-materials-tab.png)

Сторінки, які можна відкрити:

| Сторінка | Вкладки, які можна назвати |
|---|---|
| Dashboard | |
| System Search | |
| HGE Finder | |
| Missions | |
| Materials | Raw, Manufactured, Encoded, Trade planner |
| Commodities | Buy, Sell, Trade Routes, My Cargo |
| Engineering | Overview, Engineering Planner, Unlock Tree, Pinned Blueprints |
| Ships & Builds | My Fleet, Stored Modules, Build Planner, Saved Builds |
| Mining | |
| Combat Operations | |
| Route Planner | |
| Explorer | Overview, Active Route, System & Bodies, Exobiology |
| Powerplay | |
| Fleet Carrier | Overview, Services, Jump history |
| AI Search | |
| Market Alerts | |
| Galaxy Map | |
| Settings | Tactical HUD |

Називайте сторінку так, як її показує FrameShift Command, його власною мовою. FrameShift Command повідомляє Elite
Intel свої сторінки щоразу, коли підключається, і знову, коли ви змінюєте його мову, тож сторінку, додану в новій
версії FrameShift Command, можна відкрити без оновлення Elite Intel.

---

## Увімкнути або вимкнути Tactical HUD

FrameShift Command має власну ігрову накладку, [Tactical HUD](FrameShift-Guide-Tactical-HUD). Її можна вимкнути
або повернути:

- *«Вимкни худ фреймшифта.»* / *«Сховай тактичний худ.»* / *«Прибери худ фреймшифта.»*
- *«Увімкни худ фреймшифта.»* / *«Покажи тактичний худ.»* / *«Поверни худ фреймшифта.»*

Це те саме, що перемикач **Enable Tactical HUD** на сторінці Tactical HUD у FrameShift Command, і цей перемикач
слідує за тим, що ви сказали. Мова про весь HUD: які картки він показує і де, ви налаштовуєте у FrameShift Command.
Власна [HUD-накладка](UI-HUD-Overlay) Elite Intel окрема, і *«покажи оверлей»* та *«сховай оверлей»* і далі
працюють лише з нею.

| Ви чуєте | Що це означає |
|---|---|
| HUD FrameShift увімкнено | Він увімкнений і малюється. |
| HUD FrameShift увімкнено. Він з'явиться, щойно цей екран це дозволить | Він увімкнений, але ховається на цьому екрані, наприклад на карті галактики. Він повернеться, коли ви з нього вийдете. |
| Екстрене приховування досі тримає його поза екраном | Увімкнення HUD також знімає екстрене приховування FrameShift Command, але цього разу не вдалося. Натисніть **Resume when eligible** у розділі **Visibility** його налаштувань Tactical HUD. |
| HUD FrameShift ще не готовий | FrameShift Command ще запускається. Спробуйте за хвилину. |

![Tactical HUD FrameShift Command](images/fsc-tactical-hud.png)

---

## Коли не працює

| Ви чуєте | Що робити |
|---|---|
| FrameShift не підключено | Запустіть FrameShift Command і перевірте **Settings → Integrations → Elite Intel**. |
| FrameShift не відповів | FrameShift Command зайнятий або завис. Спробуйте ще раз. Якщо це повторюється, перезапустіть його. |
| У FrameShift немає такої сторінки | Цієї сторінки чи вкладки немає у вашій версії FrameShift Command. Подивіться в таблицю вище або в застосунок. |
| FrameShift не зміг відкрити | FrameShift Command відмовив. Чому, він пише на власному екрані. |

Щоб «Вега» вимовляла сповіщення FrameShift Command, див.
[Один голос для обох застосунків](FrameShift-Elite-Intel#один-голос-для-обох-застосунків).
