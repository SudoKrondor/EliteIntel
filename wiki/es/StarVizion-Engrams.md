# StarVizion: formas, texto y sonido

Un **Engram** es lo que se dibuja: una forma, un texto, una cuadrícula, o un sonido que se reproduce. Pulsa **+ Engram**
para crear uno. Puede ir directamente en el Vizlet, o en una [Synapse](StarVizion-Synapses) cuando algo deba cambiarlo.

![El nodo de un Engram con sus grupos abiertos](images/sv-engram-node.png)

---

## En el nodo

- **Visible** lo muestra o lo oculta.
- **WHAT IT DRAWS** (qué dibuja) tiene la forma y sus medidas.
- **LOOK** (aspecto) tiene el relleno y el contorno. Cada uno tiene un color y un grado de transparencia. Un contorno
  puede ser **Inside** (interior), **Centre** (centrado) u **Outside** (exterior), y **Solid** (continuo), **Dashed**
  (a rayas) o **Dotted** (de puntos).
- **STARCALC** es para las [fórmulas](StarVizion-Formulas).
- **Edit** (editar) abre el [editor de Engrams](#el-editor-de-engrams).

La cadena junto a **Width** (ancho) y **Height** (alto) mantiene la proporción entre los dos.

El interruptor **In Synapse** (en la Synapse) junto a un ajuste decide si una Synapse muestra una línea para él. Actívalo
en lo que quieras que cambie tu joystick o un botón.

---

## Las formas

| Grupo | Formas |
|---|---|
| Redondas | Circle (círculo), Ellipse (elipse), Half circle (semicírculo), Ring (anillo), Pie wedge (porción), Arc (arco), Arc band (banda en arco) |
| Rectas | Square (cuadrado), Rectangle (rectángulo), Rounded rectangle (rectángulo redondeado), Capsule (cápsula), Bar (barra), Diamond (rombo), Hexagon (hexágono), Polygon (polígono), Trapezoid (trapecio), Parallelogram (paralelogramo) |
| Triángulos y estrellas | Triangle (triángulo), Equal-sided triangle (equilátero), Right triangle (rectángulo), Star (estrella), Heart (corazón) |
| Líneas | Line (línea), Dashed line (línea a rayas), Curve (curva), Polyline (polilínea), Path (trazado), Closed outline (contorno cerrado) |
| Para instrumentos | Arrow (flecha), Chevron (galón), Cross (cruz), X, Crosshair (retícula), Tick marks (marcas de escala), Bracket corners (esquinas de marco) |
| Cuadrículas | Grid (cuadrícula), Dot grid (cuadrícula de puntos), Polar grid (cuadrícula polar), Radar |
| Texto | Text box (cuadro de texto), Text canvas (lienzo de texto) |
| Más | Custom formula (fórmula propia), Audio |

Cada una es un punto de partida. Una **Bar** es un rectángulo con otros números, así que puedes pasar de una a otro.
**Bitmap** está, pero en gris: las imágenes llegarán más adelante.

---

## El editor de Engrams

Pulsa **Edit** en el nodo. El editor se abre en una pestaña propia.

![El editor de Engrams con las formas y un Path en la vista previa](images/sv-engram-editor.png)

A la izquierda eliges una forma, en el centro están sus ajustes, y la vista previa la muestra en grande.

**Dibujar una Line o un Path** en la vista previa:

| Para | Haz esto |
|---|---|
| Añadir un punto al final | Clic |
| Añadir un punto intermedio | **Ctrl**+clic en la línea |
| Mover un punto | Arrástralo |
| Curvar un tramo | Arrastra el rombo de su centro |
| Quitar un punto | Clic derecho en él |

**Back to …** (volver a …) deja la forma como estaba cuando la elegiste.

---

## Texto

Hay dos tipos:

- **Text box** es para palabras que escribes tú, como una etiqueta.
- **Text canvas** es para palabras que vienen de otro sitio, como tu chat. Ponlo en una Synapse y acopla
  [YouTube o Twitch](StarVizion-Live-Chat).

| Ajuste | Qué hace |
|---|---|
| **Font**, **Font size** | La fuente y su tamaño. StarVizion ofrece las fuentes de tu ordenador. |
| **Direction** | En qué dirección va el texto: horizontal, del revés, hacia arriba, hacia abajo, o con las letras derechas una debajo de otra. |
| **Lines align** | Alineación a la izquierda, al centro o a la derecha. |
| **Lines grow** | Hacia dónde van las líneas nuevas. **Up** (arriba) mantiene la última línea abajo, como en un chat. |
| **Wrap width** | Dónde se parte una línea. Con 0 se parte en el borde de la ventana. |

Para un texto encima de un juego, activa el contorno y ponlo en negro. Las letras blancas con borde oscuro se leen sobre
cualquier cosa.

---

## Sonido

Elige **Audio**, pulsa **Choose file** (elegir archivo) y después **Listen** (escuchar). StarVizion acepta archivos WAV,
MP3, Ogg Vorbis y FLAC de hasta 10 MB. Hace su propia copia, así que puedes mover o borrar el tuyo.

Un Audio suena **una vez cuando ocurre algo en tu directo**, como un nuevo seguidor o un Super Chat. Ponlo en una
Synapse y suelta el evento en **WHEN PRESSED** (al pulsar). Consulta
[Alertas](StarVizion-Live-Chat#crear-una-alerta).

**Un botón de tu mando no reproduce ningún sonido.** El nodo dice «stays silent» (se queda en silencio) cuando solo hay
un botón de un mando.

Cada Audio tiene un **Volume** (volumen). El general está en **Settings** (ajustes), y el altavoz de la barra superior
los silencia todos.
