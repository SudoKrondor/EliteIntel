# StarVizion: crea tu primer Vizlet

En diez minutos construyes un punto que sigue tu joystick y se ilumina cuando aprietas el gatillo. Por el camino
conoces todos los tipos de pieza que tiene StarVizion.

![El montaje del Vizlet completo en el editor, desde la ventana vacía hasta el punto sobre una rejilla de radar](images/sv-tutorial-build.png "player")

Todo el montaje, desde la ventana vacía hasta el Vizlet terminado, dura aquí 80 segundos. El vídeo no tiene sonido. Ábrelo a
pantalla completa para leer los textos; cada paso se explica más abajo.

---

## Cómo encaja todo

Construyes conectando **nodos**, de izquierda a derecha:

| Nodo | En una frase |
|---|---|
| **Device** (dispositivo) o **Plugin** | De dónde vienen los datos en vivo: tu joystick o tu directo. |
| **Engram** | *Qué* se dibuja: una forma, un texto o un sonido. |
| **Synapse** | Conecta los dos: *qué cambia* cuando cambian los datos. |
| **Kinesis** | *Dónde* está, y cómo se mueve. |
| **Glia** | Cómo *brilla*, se desenfoca y se desvanece. |
| **Vizlet** | La ventana en la que acaba todo. |

Cada conexión es una pieza de puzle. Las piezas que encajan tienen la misma forma, y si algo no puede ir donde lo
sueltas, una línea encima del grafo dice por qué. No puedes romper nada: **Ctrl+Z** deshace cada paso.

---

## 1. Crea la ventana

Abre **EDITOR** y pulsa **+ New Vizlet**. Se abre una ventana vacía con contorno arriba a la derecha de tu monitor. En
el grafo hay un solo nodo, el Vizlet.

## 2. Crea un punto

Pulsa **+ Engram**. En el grafo aparece un círculo naranja, con el nombre listo para escribir. Escribe `Dot` y pulsa
**Intro**.

## 3. Crea la Synapse

1. Pulsa **+ Synapse**, escribe `Follow Stick` y pulsa **Intro**.
2. Arrastra la pieza **Dot**, arriba a la derecha del Engram, hasta **drop here to attach** (suelta aquí para acoplar)
   en la Synapse.
3. Arrastra la pieza de la propia Synapse hasta **drop an Engram or Synapse here** (suelta aquí un Engram o una Synapse)
   en el nodo del Vizlet.

El punto está ahora en el centro de tu ventana.

![El Dot acoplado a la Synapse, y la Synapse en el Vizlet](images/sv-tutorial-dot.png)

## 4. Añade tu joystick

1. A la izquierda, en **DEVICES** (dispositivos), busca tu joystick y arrastra su icono al grafo.
2. Mueve el joystick hacia los lados y mira las barras de **AXES** (ejes). La que se mueve es la que buscas.
3. Arrastra ese eje hasta **drop here to attach** en la Synapse. Recibe una línea propia que dice **Left/right**
   (izquierda/derecha).
4. Haz lo mismo con el eje de adelante y atrás. Se convierte en **Up/down** (arriba/abajo).

Mueve el joystick. El punto lo sigue hasta los bordes de la ventana.

- **¿Va en sentido contrario?** Pulsa el botoncito redondo junto a **Left/right** o **Up/down**.
- **¿Es otra dirección completamente distinta?** Abre la lista de esa línea y elige otra.

No has añadido ninguna **Kinesis**, y sin embargo ahora hay una. La ha añadido StarVizion, porque mover es justo lo que
hace una Kinesis.

![Dos ejes de un joystick en la Synapse, y el punto fuera del centro](images/sv-tutorial-axes.png)

## 5. Ilumínalo con el gatillo

1. Aprieta el gatillo y mira las luces de **BUTTONS** (botones). Abre los demás grupos de ocho si no lo ves.
2. Arrastra ese botón a la Synapse. Va a **WHEN PRESSED** (al pulsar).
3. **Fill in** (rellenar) ya está activado: ahora el punto es un contorno, y se rellena cuando pulsas. Haz clic también
   en **Light up** (iluminar) y **Grow** (crecer).

Las dos imágenes pequeñas muestran el punto **Released** (suelto) y **Pressed** (pulsado). Aprieta el gatillo y míralo
en la ventana.

![WHEN PRESSED con Fill in, Light up y Grow activados](images/sv-tutorial-when-pressed.png)

## 6. Pon anillos detrás

1. Pulsa otra vez **+ Engram** y escribe `Rings`.
2. En el nodo, en **WHAT IT DRAWS** (qué dibuja), abre la forma y elige **Radar**.
3. Arrastra su pieza directamente al nodo del Vizlet. Lo que no se mueve no necesita una Synapse.

La lista del nodo del Vizlet es el orden de las capas: **la línea de arriba está delante**. Arrastra una línea hacia
arriba o hacia abajo para cambiarlo.

![El Engram Rings, conectado directamente al nodo del Vizlet, debajo de Follow Stick](images/sv-tutorial-finished.png)

## 7. Termina

1. Haz doble clic en la pestaña y ponle nombre al Vizlet.
2. Arrastra su ventana a su sitio.
3. Desactiva **Show outline** (mostrar contorno) en el nodo del Vizlet, y activa **Click-through** (los clics lo
   atraviesan) si va encima de un juego.

---

## Ideas para seguir

- Suelta un tercer eje, como el timón, en la Synapse: gira el dibujo.
- Pulsa **+ Glia**, suéltala en la Synapse y prueba **Outer glow** (brillo exterior).
- Arrastra la pieza que hay junto a **BUTTONS** a una Synapse nueva que tenga un círculo. Obtienes una luz por cada
  botón, y puedes [colocarlas en anillo o en cuadrícula](StarVizion-Synapses#muchos-botones-a-la-vez).
- Abre una [plantilla](StarVizion-Library#las-plantillas) y mira cómo está hecha.
