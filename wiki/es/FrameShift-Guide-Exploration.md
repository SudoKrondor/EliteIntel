# FrameShift Command: exploración y exobiología

La página **Exploración** de [FrameShift Command](FrameShift-Command) sigue tu exploración a partir del diario del
juego: los cuerpos del sistema actual, tu ruta, las especies que estás muestreando y lo que valen tus datos sin vender.
Funciona sin conexión. Dos servicios en línea, EDSM y Canonn, la completan si los activas.

La página tiene cuatro pestañas: **Resumen**, **Ruta activa**, **Sistema y cuerpos** y **Exobiología**. El botón
**Historial y descubrimientos** y el engranaje (ajustes) están arriba.

---

## Resumen

![Resumen de Exploración](images/fsc-guide-explorer-overview.png)

- **Sistema actual** enumera los cuerpos, primero los que tienen señales biológicas, con su tipo, sus señales, hasta
  dónde los has estudiado, la distancia desde el punto de llegada y el valor estimado. **Ver todos los cuerpos**
  muestra el resto. La etiqueta de arriba indica si el escaneo del sistema está completo. Haz clic en un cuerpo para
  ver sus detalles.
- **Ruta** muestra tu ruta trazada y cuántos sistemas quedan. **Abrir planificador de rutas** abre la pestaña **Ruta
  activa**.
- **Hallazgos de exobiología** enumera las especies de los cuerpos del sistema actual, la seguridad que tiene
  FrameShift Command sobre cada una (de **Identificada** a **Prevista** y solo señales), tus muestras y el valor base.

### Estimación de ganancias

La franja de arriba de **Resumen** y de **Exobiología** muestra **Cartografía estimada** y **Exobiología estimada**: lo
que valen los datos que todavía no has vendido, desde tu última venta o tu última muerte. Cada una tiene dos cifras:

- **Base**: el valor sin bonificaciones.
- **Con bonificación de primero***: el valor si cada análisis es el primero registrado, cinco veces el valor base. Es
  el mejor caso, no una promesa.

Son estimaciones. Solo ganas los créditos cuando vendes los datos, y las ventas parciales o los diarios que faltan
pueden hacer que no sean exactas.

---

## Ruta activa

**Ruta activa** sigue una ruta cada vez. Elígela en **Modo de ruta**:

| **Modo de ruta** | La ruta |
|---|---|
| **Ruta del juego** | La ruta trazada en el juego. FrameShift Command solo la lee: trázala o bórrala en el juego. |
| **CSV importado** | Una ruta de un archivo `.csv` de Spansh. Haz clic en **Importar CSV** y elige el archivo. |
| **Destinos guardados** | Tu propia lista. Escribe un **Nombre del sistema** y haz clic en **Añadir destino**. |

- **Paradas de la ruta** enumera cada sistema, marcado como actual, visitado o no visitado, con un botón de copiar.
- **Resumen de la ruta** muestra el siguiente punto de ruta, los saltos y la distancia que quedan y el destino final.
- Haz clic en una parada para verla en **Punto de ruta seleccionado**: su estrella, la distancia hasta ti, si lo has
  visitado y si alguien lo había descubierto antes que tú.
- **Exportar ruta** guarda la ruta como archivo CSV.

Los destinos guardados y las rutas importadas nunca cambian la ruta del juego: trázala allí tú mismo. Esta ruta
también es independiente del planificador de rutas de la página **Navegación**: consulta
[Planificador de rutas y transportador de flota](FrameShift-Guide-Navigation-Carrier).

Con EDSM activado, un nombre de destino en rojo cálido no tiene registro en EDSM, y uno en gris es conocido por EDSM.
Que no haya registro en EDSM no demuestra que nadie haya estado allí.

---

## Sistema y cuerpos

Elige cualquier sistema que hayas registrado en **Sistema registrado** (el actual se marca como **Ubicación en
directo**). La tabla **Cuerpos del sistema** enumera cada cuerpo con su tipo, la distancia desde el punto de llegada,
el estado del escaneo (cartografiado, escaneado o solo señal), las señales biológicas, la atmósfera y la gravedad, y
el valor estimado. **Buscar cuerpos** y **Categoría del cuerpo** reducen la lista. **Detalles** abre un cuerpo, y el
botón de la hoja lo abre en la pestaña **Exobiología**.

---

## Exobiología

![Pestaña Exobiología con una especie en seguimiento](images/fsc-guide-exobiology.png)

### Muestrea una especie

1. Elige el cuerpo en **Seleccione un cuerpo registrado**. **Cuerpo actual** muestra su atmósfera, su gravedad, su
   temperatura y sus señales biológicas.
2. **Asistente de Exobiología** enumera las especies que pueden crecer allí, cada una con sus pruebas. Una señal de
   género por sí sola no dice qué especie es: las predicciones a partir de las condiciones del cuerpo son
   posibilidades, no hallazgos.
3. Haz clic en **Seguir especie** en la que estás muestreando. **Especies rastreadas** muestra tus muestras (de 3) y
   su valor base.
4. **Estudio biológico** enumera todas las especies del cuerpo con sus muestras y su estado.

### El seguimiento

**Seguimiento de superficie** (se cambia con **Mostrar predicciones**) muestra tu rumbo, tu posición, la muestra más
cercana que has tomado y la distancia a la que tienes que alejarte de ella para que cuente la siguiente muestra.
Funciona solo con tus muestras registradas.

**Separar seguimiento** abre la misma guía en una pequeña ventana aparte, para que puedas tenerla junto al juego.
Necesita la app de escritorio (Windows o Linux), no el navegador.

---

## Historial y descubrimientos

**Historial y descubrimientos** abre **Historial de exploración y descubrimientos**, con tres pestañas: **Historial**
(lo que observaste), **Lista de control** (los organismos que has registrado) y **Ventas**. Busca por sistema, cuerpo
o especie, filtra por **Fecha registrada** y por categoría, y **Exportar CSV filtrado**. Es solo tu propio diario:
nuevo para tu comandante no significa nuevo para la galaxia.

---

## Notificaciones de exploración

El engranaje abre **Notificaciones de exploración**, con tres partes.

**Inteligencia de exobiología** (también en **Ajustes → Proveedores y privacidad**, para cada comandante):

- **Activar la inteligencia de exobiología**: el interruptor principal de las funciones de exobiología.
- **Incluir informes de la comunidad** y **Actualizar automáticamente los datos de la comunidad al llegar**: usan los
  avistamientos de Canonn.
- **Predicciones ambientales**: sugieren especies a partir de las condiciones del cuerpo.
- **Valor base mínimo para notificar exobiología (Cr)**: 10 000 000 al principio. Los hallazgos menores no generan
  aviso.
- **Permitir consultas de sistemas a Canonn (solo lectura)**: el consentimiento para Canonn, desactivado hasta que lo
  actives.

**Alertas de descubrimiento**: **Señales biológicas confirmadas**, **Análisis genético completado** y **Muestra
genética registrada** están activadas; **Entrada del Códice registrada** y **Cuerpo escaneado de alto valor** están
desactivadas. Las alertas solo salen de eventos nuevos mientras juegas: las actualizaciones de ruta, las llegadas, el
historial importado y la repetición no avisan.

**Dónde aparecen las ventanas emergentes**: los mismos ajustes de entrega que **Ajustes → Notificaciones y
superposición**. **Destino de las notificaciones** las envía a FrameShift Command, sobre el juego, a los dos sitios o
a ninguno. Las ventanas emergentes sobre el juego son solo para Windows: en Linux aparecen en FrameShift Command.
Consulta [Ajustes, voz y privacidad](FrameShift-Guide-Settings).

---

## Servicios en línea

Los dos están desactivados hasta que los actives, y ninguno recibe tu diario ni tu nombre de comandante.

- **EDSM** (**Ajustes → Proveedores y privacidad → EDSM**, **Permitir consultas de sistemas a EDSM**): envía a EDSM
  los nombres de los sistemas de tu ruta para colorear los destinos que conoce. Los resultados se guardan seis horas.
- **Canonn** (**Permitir consultas de sistemas a Canonn (solo lectura)**, en el engranaje de Exploración o en
  Ajustes): envía el sistema actual a Canonn para obtener avistamientos de especies de la comunidad. Los resultados se
  guardan seis horas.

Los avistamientos de la comunidad pueden estar incompletos o desfasados. Los cuerpos, los escaneos, las muestras, el
progreso de la ruta, los valores y el historial salen todos de tu diario y funcionan sin ellos.

---

## Con Elite Intel

Elite Intel puede abrir Exploración y cada una de sus pestañas por voz: consulta
[Control por voz](FrameShift-Voice-Control). Con **Hablar a través de Elite Intel** activado, Vega dice los avisos de
descubrimiento de FrameShift Command: consulta
[Una voz para las dos apps](FrameShift-Elite-Intel#una-voz-para-las-dos-apps).
