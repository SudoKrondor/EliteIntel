# StarVizion: el editor

La pestaña **EDITOR** es donde construyes. Cada Vizlet se abre en una pestaña propia con su grafo, y su ventana real en
el escritorio cambia mientras trabajas. No hay botones de aceptar ni de aplicar.

![El editor con sus tres paneles](images/sv-editor.png)

---

## Las partes de la pantalla

**Izquierda: Input sources (fuentes de entrada).** Todo lo que trae datos en vivo. **DEVICES** son tus mandos,
**PLUGINS** son YouTube, Twitch y Streaming. Arrastra un icono al grafo para usarlo. El cuadro de búsqueda encuentra por
nombre un dispositivo, un eje, un botón o un elemento.

**Centro: el grafo.** Una pestaña por cada Vizlet o HoloFrame abierto. Arrastra una pestaña a un borde para ver dos a la
vez, o fuera de la barra para dejarla flotando. Haz doble clic en ella para cambiar el nombre del Vizlet.

**Derecha: el panel que empieza plegado.** Tiene tres pestañas:

- **Library** (biblioteca) tiene las plantillas y las piezas que has guardado. Arrastra una al grafo.
- **Selected Node** (nodo seleccionado) tiene todos los ajustes del nodo en el que has hecho clic.
- **Vizlet Window** (ventana del Vizlet) tiene los ajustes de la
  [ventana](StarVizion-On-Screen#la-ventana-del-vizlet).

**La barra de herramientas** tiene **+ New Vizlet**, **+ New Vizlet from template** (desde plantilla), después
**+ Engram**, **+ Synapse**, **+ Glia** y **+ Kinesis**, y **Make Cortex** (crear Cortex).

---

## Moverse por el grafo

| Para | Haz esto |
|---|---|
| Mover el grafo | Rueda del ratón, o arrastra una zona vacía del grafo |
| Acercar o alejar | **Ctrl** + rueda del ratón, o los botones de abajo a la derecha |
| Verlo todo | **Fit all** |
| Buscar un nodo | **Ctrl+F**, escribe parte de su nombre, **Intro** para el siguiente |
| Hacer un nodo más pequeño | Doble clic en su barra de título |
| Hacer un nodo más ancho | Arrastra su borde |

---

## Conectar

- **Arrastra una pieza** por su nombre hasta una ranura, o hasta una línea que diga **drop here** (suelta aquí).
- Una pieza puede ir en todas las ranuras que quieras.
- **Para quitarla**, arrástrala fuera de su ranura o usa la **×** que tiene al lado.
- Cuando una pieza no puede ir en un sitio, no cambia nada, y una línea encima del grafo dice por qué.
- **Haz clic en el nombre de una pieza** para cambiar el nombre de lo que representa. Las fórmulas que usan ese nombre
  cambian con él.

---

## Seleccionar, copiar y eliminar

| Para | Haz esto |
|---|---|
| Seleccionar varios nodos | **Ctrl**+clic, o mantén **Ctrl** y arrastra un recuadro. **Mayús** también sirve. |
| Duplicar, con las mismas conexiones | **Ctrl+D** |
| Copiar en este u otro Vizlet | **Ctrl+C**, después **Ctrl+V** en el otro grafo |
| Eliminar | **Supr** o **Retroceso** |
| Deshacer y rehacer | **Ctrl+Z**, y **Ctrl+Y** o **Ctrl+Mayús+Z** |
| Todo lo demás | Clic derecho en el nodo |

Puedes deshacer hasta 500 pasos, hasta que cierres StarVizion.

---

## Casillas numéricas

Arrastra un número a la izquierda o a la derecha para cambiarlo, pulsa las teclas de flecha, o haz clic en él y escribe.
Mantén **Mayús** para pasos más grandes y **Alt** para pasos más finos.

---

## Cortexes: plegar una parte

Cuando un grafo se hace grande, mete una parte en un **Cortex**, un marco con nombre.

1. Selecciona los nodos.
2. Pulsa **Make Cortex** y escribe un nombre.
3. **Collapse** (contraer) lo convierte en un solo nodo pequeño, y **Expand** (expandir) lo vuelve a abrir.

![Un Cortex, expandido y contraído](images/sv-cortex.png)

Todo lo que contiene sigue funcionando. **Ungroup** (desagrupar) quita el marco y deja los nodos. Puedes copiar un Cortex
entero a otro Vizlet, guardarlo en la biblioteca o
[exportarlo](StarVizion-Sharing-Backups#compartir-lo-que-has-hecho). El nodo del Vizlet no puede ir en un Cortex, y otro
Cortex tampoco.

---

## Cuando algo va mal

**Problems** (problemas), en la barra inferior, muestra cuántas cosas hay que arreglar: una fórmula con un error, o un
mando desconectado. **Show in graph** (mostrar en el grafo) abre el Vizlet correspondiente y selecciona el nodo. Hasta
que arregles una fórmula, el dibujo se queda como estaba la última vez que la fórmula funcionó.
