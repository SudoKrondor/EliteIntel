# FrameShift Command: planificador de rutas y transportador de flota

El **Planificador de rutas** sigue una ruta de neutrones o de transportador de flota que hayas trazado en
[Spansh](https://spansh.co.uk), parada a parada, a medida que llegas. La página **Transportador de flota** muestra tu
propio transportador: dónde está, su próximo salto y sus servicios, con una ventana de cuenta atrás que se queda
encima del juego. Las dos funcionan sin conexión, a partir del diario del juego.

---

## Planificador de rutas

Abre **Navegación** en el menú (en **Operaciones**). La página se titula **Planificador de rutas**. FrameShift Command
no traza rutas por sí mismo y nunca traza ninguna en el juego: importa una ruta terminada de Spansh y la sigue.

### Consigue una ruta de Spansh

1. En spansh.co.uk, traza una ruta con el **Neutron Plotter** o con el planificador **Fleet Carrier**.
2. Descarga la ruta terminada como **JSON**. Es el formato que hay que usar.

Un archivo CSV también funciona en FrameShift Command, pero solo con los encabezados de columna en inglés, y no
lleva direcciones de sistema. Elite Intel no puede volar una ruta sin ellas, así que una ruta importada desde CSV se
puede seguir aquí, pero no volar por voz. Las rutas del Galaxy Plotter y las listas de cuerpos de exploración se
rechazan: usa una exportación del Neutron Plotter o del Fleet Carrier.

### Impórtala

1. Haz clic en **Importar archivo de Spansh** y elige el archivo. Se lee en tu ordenador; nada sale a internet. El
   archivo puede ocupar hasta 2 MB, con entre 2 y 2000 sistemas.
2. La vista previa **Importar ruta** muestra el número de paradas, el inicio y el final, y si son **Saltos del
   transportador de flota** o **Puntos de ruta de la nave**. Revisa la lista **Paradas de la ruta**.
3. Cambia el **Nombre de la ruta** si quieres. Empieza siendo el nombre del archivo.
4. Abre **Detalles del archivo** para leer los avisos, por ejemplo que un archivo CSV no tiene direcciones de sistema
   o que el archivo no tiene estimaciones de tritio.
5. Haz clic en **Guardar y seguir** para seguirla ya, o en **Guardar para más tarde** para conservar la ruta que
   estás siguiendo. **Cancelar importación** la descarta.

![Planificador de rutas siguiendo una ruta de transportador](images/fsc-guide-route-planner.png)

### Rutas guardadas

La lista **Rutas guardadas** guarda hasta 20 rutas (muestra **N / 20**), cada una marcada como **En seguimiento**,
**En pausa**, **Completada** o **Guardada**. Haz clic en una ruta para verla. Eso no cambia la ruta que estás
siguiendo: **Mostrar ruta de seguimiento** te devuelve a ella. Para seguir la ruta que estás viendo, haz clic en
**Seguir ruta** (o **Reanudar ruta** si está en pausa, **Reiniciar ruta** si está terminada).

En **Acciones de ruta** puedes **Renombrar** una ruta, **Exportar** como archivo o **Eliminar**. No puedes eliminar
la ruta que estás siguiendo.

### Sigue una ruta

El seguimiento muestra el **SIGUIENTE SISTEMA** en letra grande, cuántas paradas has alcanzado y los años luz que
quedan. El progreso avanza solo cada vez que llegas al siguiente sistema.

- **Copiar siguiente sistema** pone el nombre del siguiente sistema en el portapapeles, listo para pegarlo en el mapa
  galáctico. Cada fila de **Paradas de la ruta** tiene su propio botón de copiar.
- **Pausa** detiene el seguimiento. La ruta conserva su posición.
- **Marcar como alcanzado** da por alcanzada la siguiente parada. Úsalo solo cuando se haya perdido una llegada.
- En **Acciones de ruta**, durante el seguimiento: **Parada anterior** retrocede una parada, y **Corregir siguiente
  parada** con **Fijar siguiente parada** te lleva a cualquier parada de la lista.

Una ruta está vinculada a la nave o al transportador para el que se planificó. Si cambias, la página lo indica: vuelve
a cambiar para seguir con el seguimiento. Las rutas de neutrones enumeran puntos de ruta, no cada salto, y las cifras
de tritio de una ruta de transportador son estimaciones del archivo, no tu depósito.

### HUD de navegación (solo Windows)

El botón del engranaje junto a **Importar archivo de Spansh** abre los ajustes del **HUD de navegación**. El HUD de
navegación es una ventana pequeña que se queda encima del juego y muestra el siguiente sistema y tu progreso. Solo
funciona en Windows. En Linux sus controles aparecen en gris.

- **Mostrar HUD** lo activa. **Bloquear posición y tamaño** y **Dejar pasar los clics** permiten que el ratón llegue
  al juego. **Recuperar / desbloquear HUD** lo devuelve al centro de la pantalla si lo pierdes.
- **Modo**: **Minimal navigation**, **Neutron / ship navigation** (añade impulso, estado del FSD, repostaje y paradas
  de neutrones) o **Fleet Carrier navigation** (añade la cuenta atrás de salida y la estimación de tritio).
- Los controles deslizantes ajustan la opacidad, la escala, el tamaño de fuente y el tamaño de la ventana.
- **Atajos globales opcionales**: activa **Activar atajos globales** para ocultarlo y mostrarlo con Ctrl+Alt+N y
  copiar el siguiente sistema con Ctrl+Alt+C. Puedes elegir otras teclas con Ctrl+Alt.

Juega en modo sin bordes o en ventana: la pantalla completa exclusiva puede ocultarlo.

---

## Transportador de flota

La página **Transportador de flota** muestra el transportador que tienes, tal como lo registró el diario del juego
por última vez. Si dice **No hay ningún transportador propio registrado**, abre una vez la pantalla de gestión de tu
transportador en el juego. Los transportadores de escuadrón y aquellos en los que solo has atracado no se muestran.

- **Resumen**: el nombre del transportador, su indicativo y su ubicación, el **Salto programado** con una cuenta atrás
  en directo y **Copiar destino**, y después **Tritio**, **Capacidad libre**, **Acceso de atraque** y los servicios
  principales.
- **Servicios**: todos los servicios del transportador, cada uno **Activo**, **Suspendido** o **No instalado**.
- **Historial de saltos**: tus últimos 50 saltos, cada uno **Solicitado**, **Cancelado** o **Confirmado**.

Todo lo de aquí es el último estado registrado. La cuenta atrás sigue corriendo cuando se cierra el juego, pero una
cuenta atrás a cero no significa que el transportador haya saltado: la página espera a que el juego notifique el
salto. Los cambios que hiciste mientras FrameShift Command no estaba en marcha aparecen cuando el juego los escribe,
por ejemplo la próxima vez que abras la gestión del transportador.

### La superposición de la cuenta atrás de salto

Marca **Mostrar superposición de salto** abajo del todo de la página. Una ventana pequeña muestra **SALTO EN** con la
cuenta atrás, el destino y la hora de salida. Se queda encima tanto si el juego está en marcha como si no. Funciona en
Windows y en Linux, aunque la nota de la página solo menciona Windows.

![Superposición de la cuenta atrás de salto del transportador sobre el juego](images/fsc-guide-carrier-overlay.png)

Arrastra su cabecera para moverla. Haz clic en **Ajustes de la superposición** en la página para:

- **Bloquear posición** y **Clics atraviesan hasta el juego** (los botones de la superposición dejan de funcionar
  mientras está activado).
- **Mostrar servicios**: añade casillas de reparación, repostaje, rearme y mercado.
- **Anchura**, **Tamaño de texto** y **Opacidad de fondo**.
- **Arriba a la derecha** / **Abajo a la derecha**: la coloca en esa esquina de su pantalla.
- **Desbloquear y recentrar la superposición**: la recupera si se ha perdido o está bloqueada.

La × de la superposición la oculta. Juega en modo sin bordes o en ventana: la pantalla completa exclusiva puede
ocultarla.

---

## Con Elite Intel

Elite Intel enumera las rutas de transportador y de neutrones que guardaste en el planificador de rutas y vuela la que
elijas, mientras FrameShift Command la sigue. Consulta [Rutas guardadas](FrameShift-Saved-Routes).
