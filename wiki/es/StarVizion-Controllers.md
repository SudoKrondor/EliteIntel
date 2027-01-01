# StarVizion: mandos

StarVizion muestra todos los joysticks, aceleradores, pedales, volantes, gamepads y cajas de botones que reconoce tu
ordenador. Solo los lee, así que no estorba a ningún juego ni a ningún otro programa.

---

## Poner un mando en el grafo

En **Input sources → DEVICES** (fuentes de entrada, dispositivos), arrastra su icono al grafo. Un punto verde significa
que está conectado.

![Un nodo de dispositivo con sus ejes y botones](images/sv-device-node.png)

- **AXES** (ejes) tiene una barra por eje, que se llena desde el centro. Mueve algo y mira qué barra se mueve.
- **BUTTONS** (botones) tiene una luz por botón, en grupos de ocho. Las cuatro direcciones de una seta (hat) son los
  últimos botones.
- **In use only** (solo en uso) oculta todo lo que no está conectado.
- **DEVICE INFO** (información del dispositivo) tiene los detalles, y te deja elegir otro icono.

Haz doble clic en el título para darle al dispositivo un nombre propio, como `Left stick`. Haz clic en el nombre de un
eje o de un botón para ponerle nombre, como `Yaw` o `Trigger`. Los nombres se usan en todos los Vizlets y en las
[fórmulas](StarVizion-Formulas).

---

## Qué hacer con un eje o un botón

Arrástralo a una [Synapse](StarVizion-Synapses):

- **Un eje** en **drop here to attach** (suelta aquí para acoplar) mueve o gira el dibujo. En una de las líneas, como
  **Width** (ancho), cambia eso.
- **Un botón** va en **WHEN PRESSED** (al pulsar), y tú eliges qué pasa.
- **La pieza que hay junto a BUTTONS**, o junto a un grupo de ocho, trae todos esos botones a la vez.

Un eje va de −1 a 1, con el 0 en el centro. Un acelerador suele estar en −1 en un extremo y en 1 en el otro.

---

## Elegir otro dispositivo

Tienes un joystick nuevo, o una plantilla o el Vizlet de un amigo se hizo con otro. No hace falta rehacer nada:

1. Abre el selector de arriba en el nodo del dispositivo y elige el tuyo. O suelta el icono de tu dispositivo en el
   nodo.
2. Si los dos no son del mismo modelo, se abre **MATCH SIGNALS** (emparejar señales), con una línea por cada eje y botón
   en uso.
3. Pulsa **Move it** (muévelo) y mueve el eje, o **Press it** (púlsalo) y pulsa el botón. O elígelo en la lista. **Esc**
   lo detiene.

![MATCH SIGNALS con un eje todavía por emparejar](images/sv-match-signals.png)

El signo de interrogación en el título del nodo dice qué ocurre:

| Dice | Significado |
|---|---|
| **unplugged** | Desconectado. El dispositivo ya estuvo aquí antes. Conéctalo y todo sigue. |
| **missing** | Falta. El Vizlet se hizo con un dispositivo que este ordenador nunca ha tenido. Elige el tuyo. |
| **2 to match** | Dos por emparejar. Dos ejes o botones todavía necesitan un sitio en el dispositivo nuevo. |

---

## Dos del mismo modelo

Dos joysticks idénticos se distinguen por su número de serie. Si los tuyos no tienen, puede que StarVizion te pregunte
cuál es cuál: mueve uno, mira las barras pequeñas y responde **Yes** (sí) o **No**.

---

## Linux: un mando que no aparece

Linux no reconoce como joystick todos los dispositivos, por ejemplo algunos frenos de mano, pedales y cajas de botones.
Cuando StarVizion ve uno así, su nombre está debajo de los iconos en **Input sources**, con un comando:

1. Pulsa **Copy** (copiar).
2. Pega el comando en un terminal y ejecútalo. Te pide la contraseña. Solo se hace una vez.
3. El dispositivo aparece al momento, sin reiniciar.

![El comando para un mando que Linux oculta](images/sv-linux-hidden-controller.png)

StarVizion nunca ejecuta el comando por su cuenta. El comando te da acceso solo a ese modelo.

---

## Lo que falta por ahora

El teclado y el ratón no son fuentes de entrada en esta versión.
