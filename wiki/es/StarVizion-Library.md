# StarVizion: biblioteca

La pestaña **LIBRARY** (biblioteca) muestra todo lo que has hecho en tres columnas: tus **Vizlets**, tus **HoloFrames**
y la **Library**, con las plantillas y las piezas que has guardado.

![La pestaña LIBRARY, con Vizlets encendidos, apagados y ocultos](images/sv-library.png)

---

## Tus Vizlets

Cada Vizlet tiene una tarjeta con su imagen y su nombre.

| En la tarjeta | Qué hace |
|---|---|
| **▶** | Enciende o apaga el Vizlet. Encendido, su ventana está en tu escritorio. |
| **OFF**, **ON**, **ON, hidden** | Lo que hace ahora: apagado, encendido, o encendido y oculto. Un Vizlet oculto está en marcha, pero no se ve. |
| Doble clic | Lo abre en el [editor](StarVizion-Editor). |
| **···** | Rename… (cambiar el nombre), Duplicate (duplicar), Save to Library (guardar en la biblioteca), Export… (exportar), Delete… (eliminar) |

![La tarjeta de un Vizlet con su menú abierto](images/sv-vizlet-card.png)

- **+ New Vizlet** crea uno vacío y lo abre en el editor.
- **Import…** trae un archivo que te ha dado otra persona. Consulta
  [Compartir y copias de seguridad](StarVizion-Sharing-Backups).
- Dos Vizlets no pueden tener el mismo nombre. OBS encuentra una ventana por su nombre, así que cada uno necesita el
  suyo.
- Un Vizlet que estaba encendido al cerrar StarVizion vuelve a estarlo la próxima vez, salvo que desactives
  **Open when StarVizion starts** (abrir al arrancar StarVizion) en los
  [ajustes de su ventana](StarVizion-On-Screen#la-ventana-del-vizlet).

**Delete…** es definitivo en cuanto cierras StarVizion. Hasta entonces, **Undo** (deshacer) recupera el Vizlet.

---

## La columna Library

Fíltrala por **Vizlets**, **Nodes** (nodos) o **Cortexes**, y por **Template** (plantillas, las nuestras) o **User**
(usuario, las tuyas), o busca por nombre.

Para usar algo, pulsa su **+**, haz doble clic o arrástralo adonde lo quieras. Siempre recibes **una copia**: cambiarla
nunca cambia la que está en la biblioteca.

Para guardar aquí algo tuyo, usa **Save to Library**. Está en el menú **···** de un Vizlet y en el menú del botón
derecho de un nodo o un Cortex en el editor.

---

## Las plantillas

| Plantilla | Qué muestra | Qué necesita |
|---|---|---|
| **Stick Radar** | Un punto que sigue tu joystick sobre unos anillos. | Un joystick |
| **Throttle Gauge** | Un marcador que se mueve a lo largo de una barra. Haz la ventana más ancha que alta y se pone en horizontal. | Un acelerador |
| **Throttle Bar** | Una barra que se llena con el acelerador. | Un acelerador |
| **Button Lights** | Ocho luces, una por botón. | Cualquier mando con botones |
| **YouTube Chat** | Tu chat en directo de YouTube. | [YouTube](StarVizion-Live-Chat#youtube) |
| **Twitch Chat** | Tu chat en directo de Twitch. | [Twitch](StarVizion-Live-Chat#twitch) |
| **Streaming Chat** | Los dos chats en uno, en el orden en que llegaron las líneas. | YouTube, Twitch o los dos |
| **Super Chat on Top** | Los Super Chats uno tras otro, encima de tu chat de YouTube. | YouTube |
| **Range Rings** | Anillos y radios que llenan la ventana. | Nada |
| **Dot Grid** | Puntos que llenan la ventana. | Nada |

También hay dos plantillas de HoloFrame: **Flight Deck** (Stick Radar, Throttle Bar y Button Lights) y **Streaming**
(Streaming Chat, Stick Radar y Button Lights).

![La lista de + New Vizlet from template](images/sv-templates.png)

Una plantilla con mando dice **missing** (falta) hasta que
[eliges tu propio dispositivo](StarVizion-Controllers#elegir-otro-dispositivo) en su nodo.

---

## HoloFrames

Un **HoloFrame** es un grupo de Vizlets que enciendes, apagas u ocultas a la vez: uno para volar, otro para el directo.
Un Vizlet puede estar en todos los que quieras.

- **+ New HoloFrame** crea uno vacío. O suelta un Vizlet sobre él, y empieza con ese Vizlet dentro.
- Arrastra más Vizlets a su tarjeta.
- **▶** en la tarjeta enciende o apaga todos sus Vizlets.
- **Hide** (ocultar) los quita de la vista sin cerrarlos, y **Show** (mostrar) los devuelve. Las ventanas siguen
  abiertas, así que OBS no las pierde. Sus sonidos también se van apagando.

![La tarjeta de un HoloFrame con tres Vizlets](images/sv-holoframe-card.png)

Apagar un HoloFrame cierra solo los Vizlets que encendió él mismo, y deja los que todavía necesita otro HoloFrame
encendido. Un Vizlet que está en dos HoloFrames solo se oculta cuando los dos están ocultos.

### El editor de HoloFrames

Haz doble clic en la tarjeta de un HoloFrame, o elige **Edit** (editar) en su menú. En el grafo ves el HoloFrame y un
nodo por cada Vizlet que contiene. Arrastra Vizlets desde la izquierda, o saca uno con **×**. Sacarlo no lo elimina.

También puedes arrastrar **YouTube** o **Twitch**, y después elegir en el nodo del HoloFrame:

- **Show while** connected (mostrar mientras haya conexión): todo el conjunto aparece cuando empiezas el directo.
- **Hide while** connected (ocultar mientras haya conexión): desaparece cuando empiezas el directo.

![El editor de HoloFrames con YouTube, mostrado mientras está conectado](images/sv-holoframe-editor.png)
