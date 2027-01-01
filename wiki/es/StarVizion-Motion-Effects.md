# StarVizion: movimiento y efectos

Dos nodos dan vida a un dibujo. Una **Kinesis** dice dónde está y cómo se mueve. Una **Glia** lo hace brillar, lo
desenfoca y lo desvanece. Pulsa **+ Kinesis** o **+ Glia** y suéltala en una [Synapse](StarVizion-Synapses). Una sola
puede servir a varias Synapses.

**0 significa apagado.** Todos los efectos empiezan en 0 y funcionan en cuanto les das un número.

---

## Kinesis: posición y movimiento

![El nodo de una Kinesis](images/sv-kinesis-node.png)

### Posición

| Ajuste | Qué hace |
|---|---|
| **Position X**, **Position Y** | Dónde está el dibujo. En **Fit** (ajustar), 100 % es el borde de la ventana. |
| **Rotation** | Lo gira en el sentido de las agujas del reloj, en grados. |
| **Scale X**, **Scale Y** | Lo grande que es. Por debajo de 0 queda reflejado. |
| **Pivot X**, **Pivot Y** | El pivote: el punto por el que se coloca, alrededor del que gira y desde el que crece. |

**Vale la pena conocer el pivote.** Una barra que debe crecer hacia arriba necesita el pivote en su borde inferior, y una
aguja lo necesita en su base. Si se queda en el centro, la barra crece hacia los dos lados y la aguja gira como una
hélice.

### Transiciones

Se reproducen cuando llega un dibujo o un texto, como el siguiente Super Chat.

| Ajuste | Qué hace |
|---|---|
| **Typewriter** | Máquina de escribir: escribe un texto, a tantas letras por segundo. |
| **Fade in** | Segundos que tarda en aparecer. |
| **Slide in**, **Slide from** | Segundos que tarda en entrar, y desde qué lado. |
| **Leave same way** | Sale igual que ha entrado. |

### Animaciones

Están siempre en marcha.

| Ajuste | Qué hace |
|---|---|
| **Wave**, **Wave speed** | Onda y su velocidad: sube y baja. En un texto, lo hace cada letra. |
| **Shake** | Sacudida: da saltos. |
| **Scroll long** | Una línea demasiado larga para la ventana va pasando, como un rótulo de noticias. |

---

## Glia: brillo, desenfoque y color

![El nodo de una Glia, y lo que le hace a una forma](images/sv-glia-node.png)

| Grupo | Qué hace |
|---|---|
| **Opacity and blending** | Lo transparente que es, y cómo se mezcla con lo que tiene detrás en el mismo Vizlet: **Normal**, **Add** (sumar), **Screen** (trama) o **Multiply** (multiplicar). |
| **Outer glow** | Luz a su alrededor. |
| **Inner glow** | Luz dentro de su borde. |
| **Drop shadow** | Una sombra detrás. |
| **Blur** | Lo desenfoca. |
| **Gradient** | Degradado: pasa de un color a otro, en línea o desde el centro. |
| **Edge fade** | Lo desvanece hacia los bordes. |
| **Colour tint** | Lo tiñe todo de un color. |
| **Pulse and flicker** | Hace que la luz suba y baje, o que parpadee como una lámpara rota. |

En la barra de **Gradient**, haz clic para añadir un color, arrastra uno para moverlo, y arrástralo hacia abajo, fuera de
la barra, para quitarlo.

> **Parpadeo y epilepsia fotosensible.** Un parpadeo rápido puede provocar convulsiones a algunas personas, también entre
> tu público. Que sea lento y pequeño, o déjalo apagado.

---

## Que lo controle tu mando

Todo lo que hay aquí puede seguir un eje o un botón. Activa **In Synapse** (en la Synapse) junto al ajuste, y la Synapse
recibe una línea para él. Suelta el acelerador en **Outer glow**, y cuanto más lo empujes, más brilla.
