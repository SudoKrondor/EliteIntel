# StarVizion: Synapses

Una **Synapse** es donde tus datos se encuentran con tu dibujo. Acóplale una forma, suelta en ella un eje o un botón, y
la forma se mueve, crece, gira o se ilumina.

![El nodo de una Synapse con sus partes](images/sv-synapse-node.png)

---

## Acoplar cosas

Todo va en **drop here to attach** (suelta aquí para acoplar):

| Suelta | Qué pasa |
|---|---|
| Un **Engram** | Se dibuja. Puedes acoplar varios. |
| Un **eje** | El primero mueve el dibujo en **Left/right** (izquierda/derecha), el segundo en **Up/down** (arriba/abajo), y el tercero es **Rotation** (rotación). Elige otro en la lista de la línea. |
| Un **botón** | Va a [WHEN PRESSED](#al-pulsar-when-pressed). |
| Una **Kinesis** o una **Glia** | Se [mueve](StarVizion-Motion-Effects#kinesis-posición-y-movimiento) o [brilla](StarVizion-Motion-Effects#glia-brillo-desenfoque-y-color). Una de cada. |
| Un **plugin** | Sus elementos se pueden usar en textos y fórmulas. |
| Otra **Synapse** | Todo su dibujo se mueve y cambia junto con esta. |

Después arrastra la pieza de la propia Synapse al nodo del Vizlet.

---

## Las líneas

Debajo de **WHEN PRESSED** hay una línea por cada cosa que la Synapse puede cambiar, agrupadas según el nodo del que
vienen. Suelta un eje en una línea, y eso es lo que cambia.

| En una línea | Para qué sirve |
|---|---|
| El botoncito redondo | Invierte el sentido. |
| La casilla con **°** o **px** | Hasta dónde llega el eje en su máximo. |
| **Fit** y **Pixels** | En **Fit** (ajustar), un eje en su máximo llega al borde de la ventana, sea cual sea su tamaño. En **Pixels** (píxeles), 1 es un píxel. |
| Una casilla con **only here** (solo aquí) | Has cambiado un valor solo en esta Synapse. La **×** lo deja como estaba. |
| **ƒ** | Abre la [fórmula](StarVizion-Formulas). En rojo significa que tiene un error. |

¿No está la línea que necesitas? Ve al Engram, la Kinesis o la Glia, y activa **In Synapse** (en la Synapse) junto a ese
ajuste.

**Filled only** (solo las ocupadas) oculta todas las líneas que no están en uso.

---

## Al pulsar (WHEN PRESSED)

Suelta un botón en la Synapse y elige qué hace. Puedes activar varios efectos a la vez.

| Efecto | Suelto | Pulsado |
|---|---|---|
| **Fill in** (rellenar) | Un contorno | Relleno |
| **Change colour** (cambiar de color) | Su propio color | El color que elijas, rojo al principio |
| **Light up** (iluminar) | Como es | Brilla |
| **Brighten** (avivar) | Tenue | Vivo |
| **Grow** (crecer) | Como es | 1,3 veces más grande |
| **Appear** (aparecer) | No está | Está |

![WHEN PRESSED con dos efectos activados](images/sv-when-pressed.png)

Las líneas que usa un efecto reciben dos casillas, **Released** (suelto) y **Pressed** (pulsado), donde pones tus propios
valores. Un efecto en gris dice por qué lo está cuando pasas el ratón por encima.

Un evento de tu directo, como un nuevo seguidor, funciona exactamente igual que un botón. Consulta
[Alertas](StarVizion-Live-Chat#crear-una-alerta).

### Muchos botones a la vez

Arrastra a la Synapse la pieza que hay junto a **BUTTONS** en un dispositivo, o junto a un grupo de ocho. La forma se
dibuja una vez por cada botón, y cada copia responde al suyo.

En **Arrange** (organizar), colócalas en **Ring** (anillo), **Row** (fila), **Column** (columna) o **Grid**
(cuadrícula).

Para poner cada una exactamente donde está en tu mando real, pulsa **Edit** (editar) en la Synapse y elige
**Place buttons** (colocar botones) en la vista previa.

![Botones colocados como en el mando real, uno de ellos pulsado](images/sv-place-buttons.png)

---

## Tamaño y posición del dibujo

En **DRAWING SIZE AND PLACE** (tamaño y posición del dibujo) le das a la Synapse una parte de la ventana, por ejemplo la
mitad izquierda. Los nueve puntos eligen a qué esquina o borde se sujeta. Lo que queda fuera de esa parte se recorta.

---

## Copias

**Copies** (copias) dibuja la misma forma muchas veces. Actívalo y escribe cuántas:

| Escribes | Obtienes |
|---|---|
| `Dot * 4` | Cuatro puntos en el mismo sitio |
| `Dot * (5, 3)` | Cinco a lo ancho y tres a lo alto |

En las líneas de debajo dices en qué se diferencia cada copia, con las palabras `copy`, `copies`, `column`, `columns`, `row` y `rows`:

```text
Dot * (5, 3)
  OffsetX = spread(column, columns, SynapseWidth)
  OffsetY = spread(row, rows, SynapseHeight)
```

Esto reparte quince puntos de manera uniforme por el dibujo. Puede haber 100 copias como máximo.

---

## El editor de Synapses

Pulsa **Edit** en el nodo, o haz doble clic en una parte vacía de él, para tener más espacio.

![El editor de Synapses con la vista previa y TRY IT](images/sv-synapse-editor.png)

- **PREVIEW** (vista previa) muestra el dibujo **In the Vizlet window** (en la ventana del Vizlet) o **Close up** (de
  cerca). Arrastra su marco para moverlo o cambiar su tamaño.
- **TRY IT** (pruébalo) juega con el dibujo sin tocar el mando: desliza un eje, o mantén pulsado un botón.
  **Back to real** (volver a lo real) lo termina.
- Las pestañas tienen las fórmulas, todas en un mismo sitio, y los botones.
