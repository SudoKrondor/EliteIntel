# FrameShift Command: minería y combate

[FrameShift Command](FrameShift-Command) tiene una cabina en directo para cada uno: **Minería** sigue tu dron
prospector, tu refinería y tu carga, y **Operaciones de combate** sigue tu nave, tu objetivo y tus recompensas. Las dos
funcionan a partir del diario del juego mientras juegas. Minería también puede buscar sitios donde minar.

---

## Minería

La página **Minería** tiene dos vistas: **Minería en directo** y **Ubicaciones y búsquedas**. Se abre en Minería en
directo cuando has prospectado hace poco, y recuerda la vista que usaste la última vez.

### Minería en directo

![Cabina de Minería en directo durante una sesión](images/fsc-guide-live-mining.png)

La insignia junto al título indica si las lecturas son en directo (**Estado en directo**) o antiguas (**Último informe
· desactualizado**). Los paneles muestran:

- **Asteroide prospectado actual**: el contenido (Alto, Medio o Bajo), lo que queda, un núcleo (filón madre) si el
  dron prospector encontró uno, y el nivel de reservas del anillo.
- **Lectura del prospector**: los materiales del asteroide, en porcentaje.
- **Drones**: los drones de tu bodega y una estimación de cuántos drones colectores siguen trabajando.
- **Unidades refinadas y carga** y **Sesión de minería**: lo que has refinado y recogido en esta sesión, los asteroides
  fracturados y el **Valor refinado estimado** en total y por hora.
- **Configuración de minería · Configurada**, **Actividad minera reciente** e **Historial de la sesión**.

Aparece un aviso cuando la nave se sobrecalienta o está en peligro.

**Sesiones.** Con **Iniciar sesiones automáticamente** activado (la opción predeterminada), una sesión empieza sola
cuando empiezas a minar. También puedes hacer clic en **Iniciar sesión**. **Detener** la termina y **Restablecer
sesión** empieza una nueva. Una sesión de minería también termina cuando dejas el lugar: saltas, entras en
supercrucero, despliegas un SRV o un caza, cambias de nave o cierras la sesión del juego. Las sesiones anteriores
aparecen en **Historial de la sesión**.

**Precios estimados.** Los valores son estimaciones, no créditos ganados. Despliega **Precios estimados · fuentes y
precios manuales** para mejorarlos:

- **Obtener precios de venta cercanos** busca compradores a menos de 100 LY con informes de menos de un día. Usa los
  mismos servicios de mercado que la página Mercancías (consulta
  [Comercio](FrameShift-Guide-Trade#de-dónde-salen-los-datos-de-mercado)) y solo se ejecuta cuando haces clic.
  **Detener búsqueda** la cancela.
- O escribe tu propio precio en Cr/t para una mercancía y haz clic en **Guardar precios manuales**. Vacía un campo
  para quitar tu precio.

El número de drones colectores es una estimación por tiempo. El juego no informa del calor en porcentaje, del
contenido de los depósitos de la refinería ni de los fragmentos, así que FrameShift Command no los muestra.

### Busca un sitio donde minar

**Ubicaciones y búsquedas** busca en tus propios escaneos y en los informes de la comunidad.

1. Elige **Minería de asteroides** o **Minería de superficie con el Rhino**.
2. Para asteroides, elige **Sitios registrados** (puntos calientes que tú u otros habéis escaneado) o **Ubicaciones
   de prospección** (anillos cuyo tipo puede contener la mercancía, todavía por explorar). Para la minería de
   superficie con el Rhino, usa **Sitios registrados**.
3. Elige la **Mercancía** (asteroides) o la **Cobertura de recursos** (Rhino).
4. Deja **Sistema de referencia** en blanco para buscar alrededor de tu sistema actual, o escribe uno. Ajusta el
   **Radio de búsqueda** (de 100 a 5000 LY).
5. Acota la búsqueda si quieres: **Reserva** y **Tipo de anillo** (asteroides), **Fuente** (**Diario + comunidad** o
   **Solo confirmados por el diario**), **Antigüedad de la observación**, el número mínimo de puntos calientes o de
   sitios, **Solo el sistema de referencia** y **Solo favoritos**. **Restablecer filtros** los borra.
6. Haz clic en **Buscar ubicaciones**.

La tabla **Ubicaciones de minería** se puede ordenar por distancia, actualidad, nivel de reservas o número de
informes. **Ver detalles** muestra una ubicación, donde puedes **Copiar sistema**, **Añadir a favoritos** o abrir la
búsqueda de venta de Mercancías.

Conviene saber:

- Las búsquedas de la comunidad usan Spansh: activa **Permitir búsquedas cercanas en Spansh** en **Ajustes →
  Proveedores y privacidad → Spansh**. Sin eso, solo se busca en los escaneos de tu propio diario.
- El número de puntos calientes no dice si se solapan ni cuál es el rendimiento. Un anillo de prospección es un
  candidato, no un punto caliente confirmado.
- Los sitios del Rhino se cuentan por cuerpo. FrameShift Command no puede saber qué recurso tiene un sitio ni en qué
  lugar del cuerpo está.
- Los informes de la comunidad pueden estar desfasados o incompletos. Que un lugar no aparezca en la lista no demuestra
  que no haya nada.

### Vende lo que has minado

Abajo del todo en **Ubicaciones y búsquedas**, **Vender recursos mineros** tiene un selector **Mercancía a vender** y
**Abrir Mercancías → Vender**, que hace una búsqueda de venta de esa mercancía en la página Mercancías. La página
Mercancías tiene además un panel **Minería → Vender recursos** que estima tus ingresos con los compradores
encontrados.

---

## Operaciones de combate

**Operaciones de combate** tiene cuatro pestañas:

| Pestaña | Qué muestra |
|---|---|
| **Combate en directo** | Tu nave, el último objetivo que escaneaste, los totales de esta sesión y los eventos recientes. |
| **Objetivos** | Los pilotos que escaneaste hace poco. |
| **Recompensas** | Los totales de la sesión y **Recompensas y cobros**: recompensas y bonos de combate concedidos y cobrados. |
| **Historial** | **Sesiones de combate completadas** con sus totales, e **Historial de operaciones registradas**. |

![Pestaña Combate en directo](images/fsc-guide-live-combat.png)

En **Combate en directo**, **Mi nave — Estado de combate** ocupa la parte de arriba: casco, escudos, armamento, grupo
de fuego, puntos del distribuidor de energía, combustible, carga, asistencia de vuelo, modo silencioso, bloqueo de
masa y calor, con tus armas y su munición. Un aviso te alerta, por ejemplo **BAJO ATAQUE**, **ESCUDOS CAÍDOS** o
**INTERDICCIÓN REGISTRADA**. Debajo, **Objetivo escaneado actual** muestra el piloto, su rango, su estado legal, su
facción y su recompensa.

Son los últimos valores que notificó el juego. La munición no baja mientras disparas, la carga del escudo en
porcentaje no está disponible y los puntos muestran adónde enviaste la energía, no lo que queda en el condensador.

**Sesiones.** Una sesión de combate empieza sola con la actividad de combate (o haz clic en **Iniciar sesión**).
Conserva sus totales en supercrucero, al atracar y en los saltos, y termina cuando cierras la sesión del juego,
cambias de nave o pierdes la nave, o haces clic en **Detener**. **Restablecer sesión** archiva la sesión actual en
**Historial** y empieza una nueva. Las recompensas y los bonos concedidos se cuentan como recompensas, no como bajas.

**Ordena los paneles.** Haz clic en **Ordenar paneles** y después arrastra un panel por su asa o usa sus botones de
flecha. Haz clic en **Terminar de ordenar** cuando acabes. **Restablecer orden de paneles** los devuelve a su sitio.
El orden se guarda para cada comandante.

Operaciones de combate no necesita ningún servicio en línea.

---

## Ajustes de la cabina y avisos de voz

Cada cabina tiene sus propios **Ajustes de la cabina** (en la barra de herramientas), así que minería y combate se
configuran por separado:

- **Iniciar sesiones automáticamente**: empieza una sesión con la actividad de minería o de combate. Activado al
  principio.
- **Notificaciones en directo**: muestra las alertas de la cabina como ventanas emergentes. Desactivado al principio.
- **Avisos de voz aplicables**: dice en voz alta las alertas de la cabina. Desactivado al principio.
- **Mostrar estimaciones de valor**, **Densidad compacta**, **Historial reciente** (cuántos eventos conservar) e
  interruptores para ocultar los paneles que no usas.
- Solo minería: **Sustitución de la capacidad total de colectores** y **Sustitución de la vida útil del colector
  (segundos)**, para corregir la estimación de drones colectores según tus controladores de drones.

Los avisos de voz necesitan dos interruptores más, en **Ajustes → Avisos de voz**: los avisos de voz tienen que estar
activados, con **Alertas en directo de la cabina de minería (opcional)** o **Alertas de la cabina de combate
(opcional)**. Las alertas de minería cubren una buena lectura del prospector, un filón madre, la carga que se llena o
está llena, y el calor. Las alertas de combate cubren daños en el casco, escudos caídos y recuperados, ataques,
interdicciones, un caza perdido, y recompensas y bonos concedidos. Cada alerta espera un rato antes de repetirse.

El HUD táctico muestra información de minería y de combate sobre el propio juego: consulta
[HUD táctico](FrameShift-Guide-Tactical-HUD).

---

## Con Elite Intel

Elite Intel puede abrir Minería y Operaciones de combate por voz, y activar o desactivar el HUD táctico: consulta
[Control por voz](FrameShift-Voice-Control). Con **Hablar a través de Elite Intel** activado, Vega dice las alertas de
la cabina: consulta [Una voz para las dos apps](FrameShift-Elite-Intel#una-voz-para-las-dos-apps).
