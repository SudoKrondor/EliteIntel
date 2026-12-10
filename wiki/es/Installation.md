# Instalación

Elite Intel **V2.0** es la versión actual.

---

## <img src="images/linux.png" class="inline" height="20" alt="Linux"> Linux <img src="images/windows.png" class="inline" height="20" alt="Windows"> Windows

1. Descarga el [👉**instalador**👈](https://github.com/SudoKrondor/EliteIntel/releases).
2. Ejecuta el instalador y sigue las instrucciones en pantalla.
3. Arranca Elite Intel. **La primera vez, un asistente de configuración te guía por todo** lo que no puede
   averiguar por sí mismo.

Configuración completada. Siguiente: [**la interfaz, pestaña a pestaña**](UI).

### El asistente de configuración

El asistente solo se abre en una instalación nueva, antes de la ventana principal. Solo pregunta lo que no puede
averiguar por sí mismo, muestra una marca verde por todo lo que encontró y no dice nada en voz alta. **Atrás**
funciona en cada pantalla, y si lo dejas a medias, la próxima vez sigue desde donde lo dejaste.

| Pantalla | Qué hace |
|---|---|
| **Idioma** | Cada idioma aparece con su propio nombre, y el idioma de tu ordenador ya está elegido. |
| **Elite Dangerous** | Encuentra el juego: Steam, Epic, Frontier u Oculus. ¿No lo encuentra? **Buscarlo yo**: sirve cualquier carpeta cerca del juego. |
| **Archivos del juego** | Solo aparece si falta algo. ¿Nuevo en el juego? Arráncalo una vez; el asistente lo nota y sigue. |
| **Micrófono** | Elige el micrófono cuya barra se mueve al hablar y después **Probar mi micrófono**: guarda silencio y luego cuenta hasta 12. |
| **IA** | Si tu ordenador puede con el juego y la IA a la vez, ofrece LM Studio, que se instala en su propia ventana mientras sigues. Si no, Claude en línea, unos 1-3 $ por cada 100 horas de juego: **Abrir la Claude Console**, crear una clave, pegarla, **Probar**. También están otros servicios en línea y tu propio servidor de IA. |
| **Controles** | Asigna a teclas libres los controles que pulsa VEGA. Nada de lo que usas ahora cambia. Con un preset de serie del juego, tus controles se guardan antes como un preset propio, **Elite-Intel**, y se hace una copia de seguridad. |
| **Listo** | Qué decir para despertar a VEGA (*"despierta"*) y para que duerma (*"vete a dormir"*), que los comandos solo funcionan con la ventana del juego delante, pulsar para hablar y una voz de prueba. En Windows, una casilla sobre ejecutar como administrador. |

Una suscripción a Claude.ai (Pro o Max) no es una clave: necesitas una de la
[Claude Console](https://platform.claude.com). Si el juego está abierto cuando se añaden los controles, abre
*Opciones → Controles* en el juego y ciérralo, o reinicia el juego.

Todo lo que configura el asistente se puede cambiar después: la IA en [Servicios → Servicios de IA](UI-Settings-Tab),
los controles en la [pestaña BindForge](UI-Bindings-Tab), el micrófono en la [pestaña Vega](UI-Vega-Tab) →
**CALIBRAR AUDIO**.

---

## Lo que Elite Intel configura por ti

Tres cosas que conviene conocer antes de empezar con una instalación nueva.

### LM Studio, instalado por ti

Si LM Studio es solo para Elite Intel, **deja que Elite Intel lo instale. Es la forma recomendada.**
Pulsa **Instalar LM Studio** en [Servicios → Servicios de IA](UI-Settings-Tab) → **LMStudio**. Elite
Intel instala LM Studio, descarga y carga el modelo, lo prueba y rellena **Dirección** y **Modelo** por
ti. A partir de ahí arranca LM Studio con sus servicios y lo detiene cuando los detienes o cierras la
aplicación, así que el modelo usa la memoria de tu tarjeta gráfica solo mientras Elite Intel está en
marcha. **Desinstalar LM Studio** lo quita de nuevo.

El botón solo aparece cuando tus tarjetas gráficas pueden con el juego y el modelo a la vez: una NVIDIA
de la serie RTX 30 o posterior con 16 GB, dos de esas tarjetas con 16 GB entre las dos, o
tarjetas AMD con la misma memoria, en beta. La [guía de LLM local](installing-local-llms) tiene los
detalles. Si también usas LM Studio para otras cosas, instálalo tú: Elite Intel solo añade el modelo y
rellena los campos, y nunca arranca, detiene ni quita tu LM Studio.

### Tu HOTAS, joysticks y pedales

La primera vez que abres la [pestaña BindForge](UI-Bindings-Tab), hace copia de seguridad de tus
archivos de controles, encuentra cada copia del juego en este PC y mira qué hay conectado. De serie, el
juego conoce muchos mandos solo por un identificador de hardware. BindForge ofrece un nombre de verdad,
como *Throttle* o *Pedals*, a cada mando que no lo tiene, y puedes **Omitir** este paso.

![Mandos con nombre en el Diseñador de alias](images/ui-bindings-alias-designer.png)

Después, en el [Diseñador de alias](UI-Bindings-Tab#diseñador-de-alias), pulsa el **engranaje** de un
mando para etiquetar sus botones, ejes y hats. Pulsa un botón y su casilla se ilumina, así sabes cuál
es cuál. Las etiquetas aparecen en la pantalla de Controles del juego y en el Editor de bindings.

![Etiquetas de botones en el Editor de dispositivo](images/ui-bindings-device-editor.png)

### El juego en más de una tienda

¿Tienes Elite Dangerous en Steam y en Epic? Todas las copias comparten un solo conjunto de controles,
pero cada una guarda su propia lista de tus mandos y nombres de botones. Cuando las listas no
coinciden, tus controles pueden funcionar en una copia y volver a teclado y ratón en otra. BindForge
lo detecta la primera vez que lo abres y ofrece **Igualar tus copias del juego**:

![Igualar tus copias del juego](images/install-reconcile-welcome.png)

1. **Conectar** — conecta los mandos con los que vuelas. Pulsa un botón y su fila se ilumina.
2. **Elegir** — responde unas preguntas cortas, como qué nombre conservar para un mando que cada copia
   llama de forma distinta. Tus controles siguen el nombre que elijas. ¿Demasiadas preguntas?
   **Dejarlo todo como en una de mis copias...** lo configura todo como en la copia que más juegas.
3. **Revisar** — mira exactamente lo que tendrá cada copia, y por qué, antes de que cambie nada.

![Revisar el resultado](images/install-reconcile-check.png)

**Nada cambia hasta el último paso, y antes se hace copia de seguridad de todo.** **Ahora no** deja tus
archivos como están. Si más adelante cambian los archivos de controles de una copia, por ejemplo tras
una actualización del juego, BindForge solo pregunta **¿Qué configuración es la actual?** y ajusta las
demás.

---

### ¿Nuevo en Elite Dangerous?

El juego crea sus archivos de controles solo cuando has cambiado algo, y sin ellos Elite Intel no puede manejar
tu nave. Completa tu entrenamiento de comandante y luego, en *Opciones → Controles* del juego, pon el movimiento
de la interfaz del mapa galáctico en las teclas de flecha y aplica.

### FrameShift Command, la app asociada

Opcional. [FrameShift Command](FrameShift-Command) es un planificador y panel de otro desarrollador. Instálalo,
activa su conexión con Elite Intel, y Vega puede abrir sus páginas, comprar las piezas de tus configuraciones
guardadas, planificar su ingeniería y volar tus rutas guardadas. Consulta
[FrameShift Command con Elite Intel](FrameShift-Elite-Intel).

### Pasar a otro ordenador

[**Copia de ajustes y datos**](UI-Settings-Tab), en la pestaña Servicios, guarda tus ajustes, tus datos y tus
comandos personalizados en un archivo que puedes restaurar en el ordenador nuevo.

---

### Desinstalación (Linux)

```shell
~/.var/app/elite.intel.app/uninstall
```

----
Para problemas, usa **Informar de un error** en la pestaña Vega: envía tu descripción directamente al equipo, sin necesidad de cuenta. Para charlar con nosotros, únete a la comunidad en Matrix con una cuenta gratuita. Lo mejor es la app Element, pero para una charla rápida sirve cualquier navegador moderno. Los informes de errores y los pull requests son bienvenidos.

Comunidad 👉[**Matrix**](https://app.element.io/#/room/#krondor:matrix.org)👈
