# FrameShift Command con Elite Intel

Elite Intel es la voz. [FrameShift Command](FrameShift-Command) es el planificador y el panel. Cada uno funciona por
sí solo. Usa los dos, conéctalos, y planificas en FrameShift Command mientras Vega vuela el plan contigo: abre sus
páginas, le pide configuraciones, ingenieros, rutas y objetivos, pone las respuestas en el
[overlay HUD](UI-HUD-Overlay) de Elite Intel, traza las rutas y fija los recordatorios.

![FrameShift Command y Elite Intel lado a lado](images/fsc-and-ei-side-by-side.png)

---

## Conectar las dos apps

No hay nada que activar en Elite Intel. FrameShift Command establece la conexión, y está desactivada hasta que la
activas:

1. Inicia Elite Intel.
2. En FrameShift Command, abre **Ajustes → Integraciones → Elite Intel**.
3. Activa **Activar la conexión con Elite Intel**.

Vega avisa cuando FrameShift Command se conecta, y otra vez cuando se va. Con **Reconectar automáticamente mientras
esté activada** activado, da igual qué app inicies primero: FrameShift Command sigue intentándolo y se conecta en
cuanto Elite Intel está en marcha.

![FrameShift Command, Ajustes, Integraciones, Elite Intel](images/fsc-settings-elite-intel.png)

Las dos apps se comunican por una conexión dentro de tu propio ordenador (`127.0.0.1`). Nada sale a internet, y
ninguna de las dos envía nada de la otra a nadie. Elite Intel debe ejecutarse en el mismo ordenador que FrameShift
Command. La dirección está en **Ajustes de conexión avanzados**, y no deberías necesitar cambiarla nunca.

> Los servicios en línea propios de FrameShift Command (Spansh, EDSM, Canonn, EliteHub y su Búsqueda con IA) se
> activan y desactivan en los ajustes de FrameShift Command, cada uno con tu consentimiento. Elite Intel no los
> cambia.

---

## Una voz para las dos apps

FrameShift Command también puede hablar: sus avisos y las alertas de su HUD táctico. Con **Hablar a través de Elite
Intel** activado, como viene de serie, Vega los dice con la voz de tu nave mientras las apps están conectadas, y
FrameShift Command usa su propia voz solo cuando no lo están. Las dos apps nunca hablan a la vez.

- **Probar la voz de Elite Intel**, bajo el mismo interruptor, envía una frase de prueba. Deberías oírla desde Elite
  Intel.
- Vega dice las frases de FrameShift Command palabra por palabra, en el idioma en que FrameShift Command las
  escribió.
- Puedes hablar por encima de una frase normal, igual que con Vega. Una alerta urgente termina primero.
- FrameShift Command elige lo que anuncia. Para oír menos, desactiva categorías en FrameShift Command, en
  **Ajustes → Avisos de voz** y en los ajustes de **Notificaciones** del HUD táctico. Consulta
  [Ajustes, voz y privacidad](FrameShift-Guide-Settings).

---

## Lo que pueden hacer juntas

Todo lo que sigue funciona por voz, y solo mientras FrameShift Command está conectado. Sin él, Vega ni siquiera
ofrece estas órdenes, así que ninguna puede disparar otra cosa por error. Como todas las órdenes de Vega, necesitan
el juego en marcha y en primer plano.

| | Lo que consigues |
|---|---|
| [Control por voz](FrameShift-Voice-Control) | Abre cualquier página o pestaña de FrameShift Command por voz, y enciende o apaga su HUD táctico. |
| [Búsqueda de HGE](FrameShift-HGE-Search) | Pregunta a FrameShift Command dónde encontrar un material de emisión de alto grado, ve los sistemas en el overlay y vuela a uno por su número. |
| [Configuraciones de nave](FrameShift-Ship-Builds) | Elige una configuración que guardaste en FrameShift Command. Vega encuentra dónde comprar las piezas que faltan, traza la ruta y mantiene la lista de compra en el overlay. |
| [Ingeniería](FrameShift-Engineering) | Modifica una configuración guardada: qué ingenieros, en qué orden, y los materiales que te faltan. O pregunta quién puede modificar uno de tus módulos. |
| [Rutas guardadas](FrameShift-Saved-Routes) | Vuela una ruta de portanaves o de neutrones que importaste en FrameShift Command. |
| [Alertas y Powerplay](FrameShift-Saved-Places) | Vuela al sistema de una alerta de mercado, o a un objetivo de Powerplay que guardaste en FrameShift Command. |

Cada app sigue el diario del juego por su cuenta. Si una se equivoca en algo, a la otra no le afecta. FrameShift
Command sigue a un comandante cada vez: cuando sigue a uno distinto del comandante con el que juegas, Vega lo dice
y no hace nada.

---

## Todos los comandos

No tienes que decirlos palabra por palabra. Son ejemplos: di lo que quieres decir, y Vega lo entiende. Las
palabras entre *[corchetes]* las pones tú. La [pestaña Acciones → Comandos integrados](UI-Actions-Tab) de Elite
Intel también los lista, con las frases en tu idioma.

### Páginas y el HUD táctico

| Di | Qué pasa |
|---|---|
| *«Abre materiales en FrameShift»* | FrameShift Command va a esa página. Cualquier página de su menú. |
| *«Muestra la pestaña fabricados en FrameShift»* | La página, en esa pestaña. |
| *«Apaga el HUD de FrameShift»*, *«oculta el HUD táctico»* | Apaga el HUD táctico de FrameShift Command. |
| *«Enciende el HUD de FrameShift»*, *«muestra el HUD táctico»* | Lo vuelve a encender. |

### Búsqueda de HGE

| Di | Qué pasa |
|---|---|
| *«Usa FrameShift para buscar [material]»* | El Buscador de HGE de FrameShift Command busca, y los sistemas van al overlay. |
| *«Usa FrameShift para buscar [material] en un radio de [200] años luz»* | Lo mismo, dentro de ese alcance. |
| *«Navega al candidato [3]»* | Traza la ruta a ese sistema. |
| *«Muestra la lista HGE»* / *«cierra la lista de candidatos»* | Vuelve a mostrar la tarjeta, o la guarda. |

### Configuraciones de nave y piezas

| Di | Qué pasa |
|---|---|
| *«Muestra mis configuraciones de nave»* | Tus configuraciones guardadas en el overlay, numeradas. |
| *«Piezas para la configuración [2]»*, *«compra piezas para la configuración [2]»* | Encuentra las tiendas, traza la ruta a la primera y pone la lista de compra en el overlay. |
| *«Piezas para esta nave»*, *«busca piezas para esta nave en FrameShift»* | Lo mismo, para la configuración hecha a partir de la nave que pilotas. |
| *«Cierra la lista de configuraciones»* | Guarda la tarjeta de configuraciones. Los números siguen funcionando. |
| *«Vacía la lista de compra»* | Descarta la lista de compra. |

### Ingeniería

| Di | Qué pasa |
|---|---|
| *«Modifica la configuración [2]»*, *«ingenieros para la configuración [2]»* | El plan de ingeniería de esa configuración: ruta al primer ingeniero, plan en el overlay. |
| *«¿Qué ingeniería le falta a esta nave?»* | El plan para la configuración hecha a partir de la nave que pilotas. |
| *«Busca un comerciante para mis materiales de ingeniería»* | Traza la ruta al comerciante de materiales más cercano para los intercambios que sugiere el plan. |
| *«Borra el plan de ingeniería»* | Descarta el plan. |
| *«¿Quién puede modificar mi [motor de distorsión] a grado [5]?»*, *«ingeniero más cercano para mis [escudos]»* | Los ingenieros que pueden trabajar ese módulo instalado, en el overlay. |
| *«Navegar al ingeniero [2]»* | Traza la ruta a ese ingeniero y fija un recordatorio. |
| *«Cierra la lista de ingenieros»* | Guarda la tarjeta. Los números siguen funcionando. |

### Rutas guardadas

| Di | Qué pasa |
|---|---|
| *«Lista las rutas de FrameShift»*, *«muestra mis rutas guardadas»* | Tus rutas de portanaves y de neutrones en el overlay, numeradas. |
| *«Usa la ruta de FrameShift [3]»*, *«vuela la ruta [3]»* | Carga esa ruta y empieza a volarla. |
| *«Cierra la lista de rutas»* | Guarda la tarjeta. Los números siguen funcionando. |

### Alertas de mercado y Powerplay

| Di | Qué pasa |
|---|---|
| *«Llévame allí»*, *«traza la ruta allí»*, *«fija rumbo allí»* | En los dos minutos siguientes a una alerta de mercado de FrameShift Command: traza la ruta a ese sistema. |
| *«Muéstrame mis objetivos de Powerplay»* | Si has jurado lealtad a un poder: los objetivos que guardaste en FrameShift Command, en el overlay, numerados. |
| *«Navegar al objetivo de Powerplay [4]»* | Traza la ruta a ese objetivo. |
| *«Cierra la lista de objetivos de Powerplay»* | Guarda la tarjeta. Los números siguen funcionando. |

### Todas las listas numeradas

Los candidatos, las configuraciones, los ingenieros, las rutas y los objetivos de Powerplay son listas numeradas en
el overlay, como los marcadores de Elite Intel. Hay una en pantalla cada vez, y esto funciona con la que esté:

| Di | Qué pasa |
|---|---|
| *«Siguiente página»*, *«página anterior»* | Pasa las páginas de la lista en pantalla. |
| *«Navega al número [3]»* | La fila 3 de los candidatos, ingenieros, objetivos de Powerplay o marcadores en pantalla. |

Una lista se queda en memoria hasta que otra nueva del mismo tipo la sustituye. Cerrar su tarjeta, o dejarla hasta
que se cierre sola, mantiene los números: *«navega al candidato 3»* sigue yendo al candidato 3.

Las listas se muestran en el overlay, o en tu teléfono con el [HUD móvil](Mobile-HUD). Sin ninguno de los dos, Vega
dice cuántos encontró y te pide que actives el overlay para verlos numerados.

---

## Idiomas

FrameShift Command está en inglés, francés, alemán, español, ruso y portugués de Brasil. Cada nombre se queda en el
idioma en que lo ves:

- **Los módulos, materiales y planos** se leen como los muestra tu cliente del juego, así que una pieza en el
  overlay se ve igual que en la pantalla de equipamiento.
- **Las páginas y pestañas de FrameShift Command** se llaman como las muestra FrameShift Command. Llama a una
  página por ese nombre.
- **Todo lo demás** Vega lo dice en el idioma de Elite Intel.

Si usas Elite Intel en italiano, ucraniano o portugués, los nombres del juego llegan en el idioma de tu cliente
del juego, como en el resto de Elite Intel.

---

## Cuando no funciona

| Oyes | Qué hacer |
|---|---|
| Nada: la orden hace otra cosa, o nada | FrameShift Command no está conectado. Revisa **Ajustes → Integraciones → Elite Intel** en FrameShift Command. |
| FrameShift no está conectado | Inicia FrameShift Command y activa **Activar la conexión con Elite Intel**. |
| FrameShift no ha respondido | FrameShift Command está ocupado o bloqueado. Inténtalo de nuevo. Reinícialo si sigue pasando. |
| FrameShift sigue a un comandante distinto del que está en el juego | Cambia FrameShift Command al comandante con el que juegas. |
| Dos voces a la vez | Activa **Hablar a través de Elite Intel** en FrameShift Command. |

Cuando informes de un problema con las dos apps en nuestro [chat de Matrix](https://app.element.io/#/room/#krondor:matrix.org),
di qué versión de cada app usas.
