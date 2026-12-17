# FrameShift Command: Panel

El Panel es la consola de información de la nave de FrameShift Command: tu comandante y tu nave, el sistema en el
que estás, la estación en la que estás y lo que has encontrado en este sistema durante esta visita. Sale del diario
del juego, así que funciona sin conexión.

![Panel de FrameShift Command](images/fsc-guide-dashboard.png)

---

## Los paneles

Pasa el ratón por encima de un valor para ver de dónde salió y cuándo. Un valor que el diario todavía no le ha dado
a FrameShift Command aparece como **No disponible** o desconocido; FrameShift Command no adivina.

### COMANDANTE / NAVE

Tu nombre, tu rango, **Lealtad del Poder**, **Escuadrón**, **Saldo** y **Rep. local**, con la nave que pilotas y
su **Alcance de salto**, **Capacidad de carga**, **Capacidad de combustible**, **Integridad del casco**, **Fuerza
del escudo**, **Coste de recompra** y **DPS (ráfaga)**. Un alcance de salto marcado como **máx.** es el máximo del
propio juego, no una cifra para tu carga actual. **Configuración actual** abre la nave en
[Naves y configuraciones](FrameShift-Guide-Ships-Builds).

### SISTEMA ACTUAL

La **Lealtad**, el **Gobierno**, la **Seguridad**, la **Economía**, la **Población** y la **Facción controladora**
del sistema, sus coordenadas y cuántos cuerpos, cuerpos con anillos y estaciones has observado allí. Los recuentos
son lo que ha visto tu diario, no un censo completo. La estrella junto al nombre marca el sistema como favorito.
**Ver los detalles del sistema** lo abre en [Búsqueda de sistemas](FrameShift-Guide-System-Search).

La imagen del radar es decorativa, y las ilustraciones del sistema y de la estación son solo eso, ilustraciones, no
el lugar real.

### El panel de la estación

Su título dice dónde estás: **ESTACIÓN DE ATRAQUE**, **UBICACIÓN ACTUAL — SIN ATRACAR** o
**UBICACIÓN ACTUAL — A PIE**. Atracado, muestra el tipo de estación, la distancia a la estrella de llegada, la
facción, las **Plataformas de aterrizaje** y el **Estado de la estación**, y después las casillas de **Servicios de
la estación**. También puedes marcar una estación como favorita con la estrella.

Las casillas muestran los servicios que indicó la estación. Una casilla iluminada en la que puedes hacer clic abre
la página correspondiente:

| Casilla | Abre |
|---|---|
| **Equipamiento** | La búsqueda de módulos en [Búsqueda de sistemas](FrameShift-Guide-System-Search#busca-el-vendedor-más-cercano-de-un-módulo) |
| **Astillero** | [Naves y configuraciones](FrameShift-Guide-Ships-Builds) |
| **Mercado de mercancías** | [Mercancías](FrameShift-Guide-Trade#mercancías) |
| **Tablón de misiones** | [Misiones](FrameShift-Guide-Trade#misiones) |
| **Comerciantes** | Comerciantes de materiales e intermediarios tecnológicos en [Búsqueda de sistemas](FrameShift-Guide-System-Search) |

FrameShift Command nunca deduce los servicios de una estación a partir de su tipo. Si el diario no tiene lista de
servicios, dice **No hay ninguna lista de servicios verificada.** Con EDSM activado (**Ajustes → Proveedores y
privacidad → EDSM**), también consulta el informe de la comunidad de EDSM sobre la estación y marca esos datos como
**Notificado por la comunidad**. Los datos del diario se marcan como **Confirmado por el diario**.

### BÚSQUEDA CON IA / ASISTENTE

Un cuadro para hacer una pregunta, como «comerciante de materiales más cercano». Al pulsar la flecha se abre
**Búsqueda con IA** con tu pregunta ya escrita; no la envía hasta que lo hagas tú. Necesita tu propia clave de
OpenAI y tu consentimiento. Hasta entonces muestra **Opcional · configurar en Ajustes**. Consulta
[Búsqueda con IA](FrameShift-Guide-Settings#búsqueda-con-ia).

### Botón de ruta

Con una ruta trazada en el mapa galáctico, la barra de herramientas muestra **Ruta de exploración · N puntos de
ruta**. Abre la ruta en [Exploración](FrameShift-Guide-Exploration).

---

## Descubrimientos del sistema actual

Abajo, **Descubrimientos del sistema actual** reúne lo que FrameShift Command detectó en este sistema durante esta
visita, en tres paneles:

- **Minería:** puntos calientes y anillos prístinos. **Abrir Minería** lleva a [Minería](FrameShift-Guide-Mining-Combat).
- **HGE:** emisiones de alto grado confirmadas y previstas. **Abrir Buscador de HGE** lleva al [Buscador de HGE](FrameShift-Guide-System-Search#buscador-de-hge).
- **Exobiología:** una tarjeta de resumen cuando aquí puede haber vida. **Abrir Exploración** muestra los detalles.

Marca una entrada como leída o descártala. La X de la parte superior de un panel vacía ese panel para esta visita.
Arrastra el borde inferior para hacer la ventana más alta o más baja; el botón de restablecer la devuelve a la
altura automática.

---

## Avisos de llegada

Cuando saltas a un sistema, FrameShift Command te dice lo que merece la pena saber allí:

| Aviso | Cuándo |
|---|---|
| **Emisiones de alto grado confirmadas** | Tu diario muestra en este sistema una HGE que no ha caducado. Indica el tiempo que le queda. |
| **Posibles materiales de emisiones de alto grado** | El estado de facción y la lealtad del sistema cumplen las reglas de una HGE para un material. Es una previsión, no una señal. |
| **Punto caliente con reservas prístinas identificado** / **Punto caliente detectado** | Cartografiaste aquí un anillo con puntos calientes o, con Spansh activado, Spansh tiene informes de ellos para este sistema. |

Un aviso aparece como una pequeña tarjeta durante unos segundos. **Abrir detalles** te lleva al sitio adecuado: una
HGE confirmada a **Confirmado en el sistema actual** del Buscador de HGE, una prevista a **Buscar sistemas
candidatos** con el material ya puesto, un aviso de minería a Minería. Si llegan varios, se ponen en cola. Todos los
avisos van también a Descubrimientos del sistema actual, para que puedas leerlos después.

Los avisos solo salen del juego en directo. No saltan con tu historial del diario, en la repetición simulada ni para
el sistema en el que estás cuando arranca FrameShift Command: primero necesitas un salto.

Las HGE previstas dependen de estados de facción que cambian, y los informes de Spansh pueden estar desfasados.

### Ajustes de las ventanas emergentes

En **Ajustes → Notificaciones y superposición**:

- **Destino de las notificaciones:** **Solo FrameShift Command** (la opción predeterminada), **Solo superposición en
  Elite Dangerous**, **Aplicación y superposición en el juego** o **Ventanas emergentes desactivadas**. Con las
  ventanas emergentes desactivadas, los avisos siguen yendo a Descubrimientos del sistema actual.
- **Duración de la ventana emergente:** 3, 5 o 10 segundos. **Reproducir un sonido de notificación** añade un
  sonido.
- **Categorías de notificaciones:** desactiva **HGE** o **Minería** para dejar de recibir esos avisos del todo.

Las opciones de superposición en el juego muestran las tarjetas sobre el propio juego. Son **solo para Windows**: en
Linux, los avisos solo aparecen en FrameShift Command. Consulta [Ajustes](FrameShift-Guide-Settings#notificaciones-y-superposición)
para el monitor, la posición y el tamaño. FrameShift Command también puede decir en voz alta los avisos de HGE y de
minería en cuanto activas los [avisos de voz](FrameShift-Guide-Settings#avisos-de-voz).

---

## MATERIALES RECOGIDOS

Cuando recoges materiales mientras juegas, aparece un aviso **MATERIALES RECOGIDOS** en la parte superior del Panel.
Enumera tus últimas recogidas con cuántas unidades tienes frente al límite, y cuánto **espacio libre** te queda.
Desaparece a los 30 segundos, o ciérralo con su X.

---

## Personalizar

**Personalizar**, en la barra de herramientas, abre los ajustes del Panel. Pulsa **Hecho** para cerrarlos.

- **Espaciado:** **Compacto** o **Amplio**.
- **Mostrar servicios de estación no indicados:** muestra también los servicios que una estación no indicó, en gris y
  marcados como **No figura**.
- **Guardar diseño**, **Cargar guardado** y **Restablecer predeterminado** guardan y restauran el diseño de tu
  Panel. Los diseños se guardan en el almacenamiento de la ventana de la app, no en la base de datos, así que una
  copia de seguridad de la base de datos no los incluye.

---

## Con Elite Intel

Di *«Abre el panel en FrameShift»* y Vega lleva FrameShift Command a esta página. Con los avisos de voz activados y
**Hablar a través de Elite Intel** activado, Vega dice los avisos de llegada con la voz de tu nave. Consulta
[Control por voz](FrameShift-Voice-Control) y [FrameShift Command con Elite Intel](FrameShift-Elite-Intel).
