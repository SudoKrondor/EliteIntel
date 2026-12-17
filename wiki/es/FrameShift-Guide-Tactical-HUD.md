# FrameShift Command: HUD táctico y superposiciones

El **HUD táctico** dibuja paneles sobre tu cabina: lo que necesitas para la minería, la exobiología o el combate, y
tarjetas de alerta en directo, leídos del diario del juego. Es experimental. FrameShift Command también tiene algunas
ventanas más pequeñas que se quedan encima del juego; aparecen al final de esta página.

---

## Qué muestra el HUD

El HUD tiene un diseño para cada actividad. Cada uno tiene una franja arriba con el nombre del modo, paneles a la
izquierda y a la derecha, una franja abajo y las tarjetas de alerta.

| Diseño | Izquierda | Derecha | Abajo |
|---|---|---|---|
| **Minería** | Tu último escaneo del dron prospector | La sesión de minería: carga, drones, refinado, núcleos | La salida de minería |
| **Exobiología** | Seguimiento de muestras: especie, progreso | Estudio de superficie: posición, rumbo, altitud | La expedición |
| **Combate** | Información del objetivo | Tu estado defensivo | Misiones de combate y sesión |
| **Notificaciones** | Lectura de la nave: escudos, casco, combustible, carga | Navegación | Tu ubicación |

El diseño de Minería tiene además una indicación de **Aviso del dron prospector**. El HUD elige el diseño según lo
que estés haciendo (consulta [HUD adaptativo](#hud-adaptativo-y-realidad-virtual)).

![HUD táctico sobre la cabina mientras se mina](images/fsc-guide-tactical-hud.png)

---

## Actívalo

1. Asegúrate de que el diario está conectado (**Ajustes → Conexión al diario**).
2. Pon el juego en modo sin bordes o en ventana.
3. Abre **Ajustes → HUD táctico — experimental** y activa **Activar HUD táctico**.

El HUD arranca enseguida con los datos de tu diario en directo, y de nuevo cada vez que arranca FrameShift Command,
hasta que lo desactives. Desactivarlo detiene el HUD y conserva tus diseños. La pestaña **Resumen** tiene
**Iniciar**, **Parar** y **Reiniciar** por si los necesitas.

### Pruébalo con datos de demostración

En **Resumen**, haz clic en **Iniciar modo de prueba del prototipo**. El HUD muestra datos de demostración, marcados
como **DATOS DE DEMOSTRACIÓN**, para que puedas verlo sin volar. **Monitor de prueba del escritorio** elige la pantalla
que usa en este modo (−1 es tu pantalla principal). Haz clic en **Iniciar** para volver a los datos en directo.

---

## Colócalo

La **Vista previa de cabina**, a la izquierda de los ajustes, muestra el HUD tal como se verá. Elige **Minería**,
**Exobiología**, **Combate** o **Notificaciones** encima de ella para escoger el diseño que estás editando. Arrastra un
panel en la vista previa para moverlo, o selecciónalo y usa las teclas de flecha.

En la pestaña **Editor de diseño**:

- **Panel que editar**: el panel izquierdo o el derecho, la franja de arriba o la de abajo, o el **Aviso del dron
  prospector** (solo Minería). Cada uno se puede ocultar con su interruptor de mostrar.
- **Escala del panel**, **Opacidad del panel**, **% horizontal** y **% vertical**. Los paneles laterales tienen además
  **Giro (eje Y)** e **Inclinación**, para ajustarlos al ángulo de tu cabina.
- **Tema**: **Color de acento del HUD** (naranja por defecto), **Opacidad del HUD**, **Opacidad de fondo**, **Tamaño
  de fuente en 1080p**, **Grosor del borde** e **Intensidad del brillo**.
- **Restablecer este diseño** restablece el diseño que estás editando. **Restablecer valores predeterminados del
  HUD**, abajo del todo de la página, lo restablece todo.

**Perfiles de diseño** guarda conjuntos completos de diseños, por ejemplo uno por monitor. Escribe un **Nombre de
perfil** y haz clic en **Guardar los diseños actuales**. Elige un **Perfil guardado** y haz clic en **Cargar diseños**
para volver a él.

---

## Notificaciones

La pestaña **Notificaciones** configura las tarjetas de alerta del HUD. Son independientes de las ventanas emergentes
propias de FrameShift Command.

- **Preajuste de notificaciones**: **Equilibrado** (el predeterminado), **Mínimo**, **Solo críticas**, o uno ajustado
  para **Minería**, **Exobiología**, **Combate** o **Exploración**. Si cambias una regla tú mismo, pasa a
  **Personalizado**.
- **Mostrar notificaciones en directo**, **Notificaciones compactas** y **Resumir los avisos perdidos** (un recuento
  de los avisos que te perdiste mientras el HUD estaba oculto).
- **Privacidad para streamers**, activada por defecto, oculta los detalles de las comunicaciones y de los avisos del
  ala.
- **Leer en voz alta las notificaciones aptas** lee las alertas en voz alta. Necesita la categoría **Otros** activada
  en **Ajustes → Avisos de voz**.
- **Reglas de categoría**: elige una **Categoría de notificación** (seguridad de la nave, minería, combate, misiones,
  etc.) y actívala o desactívala, ajusta su **Prioridad mínima**, un **Tiempo de espera de la categoría** y cuánto
  tiempo se quedan sus tarjetas.
- **Historial de notificaciones en directo** enumera las alertas anteriores, con búsqueda y filtros. Se borra cuando
  se cierra FrameShift Command, salvo que actives **Conservar el historial entre reinicios**.

---

## Visibilidad

El HUD se oculta solo en los menús y los mapas, así que nunca tapa el mapa galáctico, los servicios de la estación, el
FSS, etc. La pestaña **Visibilidad** los enumera como interruptores, todos activados por defecto, además de **Ocultar
cuando el juego pierde el foco**. También se oculta cuando el juego está minimizado.

Algunas pantallas no dan ninguna señal que el HUD pueda leer, como el menú de Escape y las cámaras externas. Para
esas, configura un **Atajo de ocultación de emergencia**: al principio está **No asignado**; elige uno entre
Ctrl+Shift+F1 y Ctrl+Shift+F12. Si otro programa tiene esa tecla, la página lo indica; elige otra. El atajo, o el
botón **Ocultación de emergencia**, oculta el HUD al instante. Sigue oculto hasta que haces clic en **Reanudar cuando
sea posible**.

---

## HUD adaptativo y realidad virtual

**HUD adaptativo** elige el diseño según lo que estés haciendo: minería, exobiología, combate, viaje, comercio. Pon
**Modo de HUD solicitado** en **Automático**, o fija un diseño. Un **Preajuste adaptativo** (**Equilibrio
inteligente**, **Centrado en el combate**, **Centrado en la exploración** y otros) decide a qué presta atención y con
qué facilidad toma el control el combate.

**Realidad virtual** muestra los paneles en tu visor a través de SteamVR. Arranca SteamVR y después pon el **Destino
de presentación** en **Solo RV**, **Escritorio y RV** o **Automático** (**Solo escritorio** es el predeterminado). En
**Diseño espacial** colocas cada panel a tu alrededor; el centro de tu vista se deja despejado.

---

## Plataformas

- **Windows**: juega en modo sin bordes o en ventana.
- **Linux**: necesita una sesión X11 con compositor, o XWayland en un escritorio Wayland, con el juego (Proton)
  ejecutándose en el mismo XWayland. Una sesión Wayland nativa sin XWayland se rechaza.
- La pantalla completa exclusiva no está soportada en ninguno de los dos sistemas.

Si algo falla, la pestaña **Diagnóstico** tiene consejos. En **Revisar el informe de soporte**, **Descargar el
informe de soporte** guarda un informe para enviárselo al autor de FrameShift Command.

---

## Otras superposiciones

| Ventana | Qué es | Cómo activarla | Plataformas |
|---|---|---|---|
| HUD táctico | Los paneles de cabina de esta página | **Ajustes → HUD táctico — experimental → Activar HUD táctico** | Windows, Linux |
| Superposición de salto del transportador | La cuenta atrás de salto de tu transportador, siempre visible | Página Transportador de flota → **Mostrar superposición de salto** | Windows, Linux |
| HUD de navegación | El siguiente sistema de la ruta que sigues | Página Navegación → engranaje → **Mostrar HUD** | Solo Windows |
| Ventanas emergentes de descubrimientos en el juego | Las alertas de FrameShift Command mostradas sobre el juego | **Ajustes → Notificaciones y superposición → Ventanas emergentes → Destino de las notificaciones** | Solo Windows |
| Seguimiento de superficie / Seguimiento de exobiología | Una brújula hacia un sitio de materiales o un organismo, en su propia ventana | Materiales → **Seguimiento**; Exploración → **Separar seguimiento** | Windows, Linux |

Ninguna de ellas toca el juego en sí. Todas necesitan el modo sin bordes o en ventana. Consulta
[Planificador de rutas y transportador de flota](FrameShift-Guide-Navigation-Carrier) para la superposición del
transportador y el HUD de navegación, [Ajustes](FrameShift-Guide-Settings) para las ventanas emergentes, y
[Exploración](FrameShift-Guide-Exploration) y [Materiales e ingeniería](FrameShift-Guide-Materials-Engineering) para
los seguimientos.

---

## Con Elite Intel

Di *«Apaga el HUD de FrameShift»* o *«Muestra el HUD táctico»*: consulta
[Control por voz](FrameShift-Voice-Control#encender-o-apagar-el-hud-táctico). Con Elite Intel conectado, las alertas
habladas del HUD llegan con la voz de Vega: consulta
[Una voz para las dos apps](FrameShift-Elite-Intel#una-voz-para-las-dos-apps).
