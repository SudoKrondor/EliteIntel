# StarVizion: OBS, juegos y VR

Cada Vizlet es una ventana transparente independiente. Esta página explica cómo ponerla donde la quieran tú y tu
público.

| Dónde | Cómo | Windows | Linux |
|---|---|---|---|
| [OBS](#en-obs) | Captura de ventana | Sí | Sí, con **Capture window** activado |
| [Encima de un juego](#encima-del-juego) | Juego en modo sin bordes o en ventana | Sí | Sí |
| [Segundo monitor](#en-un-segundo-monitor) | Arrástrala allí | Sí | Sí |
| [VR](#en-vr) | Desktop+ en SteamVR | Sí | Todavía no |

---

## La ventana del Vizlet

Abre un Vizlet en el editor, despliega el panel de la derecha y elige **Vizlet Window** (ventana del Vizlet). Los
interruptores más usados están también en el nodo del propio Vizlet, en el grafo.

![El panel Vizlet Window](images/sv-vizlet-window.png)

| Ajuste | Qué hace |
|---|---|
| **Width**, **Height**, **X**, **Y** | Ancho, alto y posición. También puedes arrastrar la ventana en el escritorio. |
| **Always on top** | La mantiene encima de las demás ventanas. |
| **Click-through** | Los clics pasan al juego que hay detrás. Mientras está activado, no puedes arrastrar la ventana ni hacer clic derecho en ella. |
| **Locked** | Bloqueada: no se puede arrastrar sin querer. |
| **Open when StarVizion starts** | La recupera en el siguiente arranque si estaba encendida. |
| **Show outline** | Una línea fina alrededor de la ventana, para que encuentres una nueva. OBS y el visor también la muestran, así que **desactívala cuando termines de colocarla**. |
| **When to show** | Cuándo se muestra: **Always** (siempre), o **Show while** (mostrar mientras) o **Hide while** (ocultar mientras) YouTube o Twitch estén conectados. |
| **Showing and hiding** | Cómo aparece y desaparece: **None** (sin efecto), **Fade** (fundido) o **Slide** (deslizamiento) desde un lado, y cuántos segundos tarda. **Try** lo reproduce. |
| **Capture window** | Consulta [En OBS](#en-obs). |
| **Member of** | Los [HoloFrames](StarVizion-Library#holoframes) a los que pertenece. |

Haz clic derecho en la propia ventana del Vizlet para ver **Edit** (editar), **Lock** (bloquear) y **Close** (cerrar).

---

## En OBS

### Windows

1. Enciende el Vizlet.
2. En OBS, añade una fuente: **+ → Captura de ventana** (Window Capture).
3. En **Ventana** (Window), elige la que lleva el nombre de tu Vizlet.
4. En **Método de captura** (Capture Method), elige **Windows 10 (1903 and up)**, es decir, 1903 o posterior. Conserva
   el fondo transparente.
5. Desactiva **Capturar cursor** (Capture Cursor).

### Linux

Un Vizlet normal está por encima de todo, y los programas como OBS no lo ven en su lista de ventanas. Así que primero
conviértelo en una ventana que sí vean:

1. En **Vizlet Window**, activa **Capture window** (ventana de captura).
2. En OBS, añade **Captura de ventana (Xcomposite)** (Window Capture) y elige la ventana con el nombre de tu Vizlet. Las
   ventanas de StarVizion pasan por XWayland, así que esto funciona también en un escritorio Wayland.

![OBS con un Vizlet como fuente de captura de ventana encima de un juego](images/sv-obs-window-capture.png)

> **En Linux, un juego que ocupa toda la pantalla tapa una ventana de captura**, incluso con **Always on top**
> activado. Si quieres la misma imagen encima del juego y en OBS, haz dos: duplica el Vizlet con **Duplicate** y activa
> **Capture window** solo en uno de ellos.

### Si el fondo no es transparente

En Windows solo necesitas **Capture window** para esto: actívalo primero.
Debajo de **Capture window**, pon **Background** (fondo) en **Colour** (color) y elige uno que tu Vizlet no use. Después
añade a la fuente en OBS un filtro **Color Key** (clave de color) con el mismo color.

### Durante el directo

- Usa **Hide** (ocultar) y **Show** (mostrar) en un HoloFrame, en vez de apagarlo y encenderlo. Una ventana oculta sigue
  abierta, y OBS la conserva.
- Si cambias el nombre de un Vizlet, cambia el de su ventana, y puede que tengas que volver a decirle a OBS cuál
  capturar.

---

## Encima del juego

1. Pon el juego en modo **sin bordes** o **en ventana**.
2. Deja **Always on top** activado.
3. Arrastra el Vizlet a su sitio.
4. Activa **Click-through** para que el ratón llegue al juego.

![Vizlets encima de la cabina de un juego](images/sv-over-game.png)

En **pantalla completa exclusiva** el juego es dueño de toda la pantalla, y no se puede dibujar un Vizlet encima. Usa el
modo sin bordes o un segundo monitor.

---

## En un segundo monitor

Arrastra la ventana hasta allí. Funciona con todos los modos de juego, también con la pantalla completa exclusiva. Si
se desconecta un monitor, escribe números nuevos en **X** e **Y** para recuperar la ventana.

---

## En VR

En **Windows**, usa [Desktop+](https://store.steampowered.com/app/1494460/Desktop/), un programa gratuito para SteamVR:

1. Enciende el Vizlet y arranca SteamVR y Desktop+.
2. En Desktop+, añade un **overlay de ventana** (window overlay) y elige la ventana con el nombre de tu Vizlet.
3. Colócalo en tu cabina y ajusta su tamaño y su distancia.

![Un Vizlet junto al joystick en una cabina de VR](images/sv-vr-desktop-plus.png)

En **Linux** todavía no hay forma de hacerlo.

---

## Notas sobre el escritorio en Linux

- En un escritorio Wayland, las ventanas de StarVizion pasan por **XWayland**. Sin XWayland no pueden quedarse encima,
  arrastrarse ni volver adonde estaban.
- Está probado en KDE Plasma. GNOME debería funcionar, pero no lo hemos probado tan a fondo.
- Con escalado fraccionario, una ventana puede verse un poco borrosa. En KDE, el apartado
  **System Settings → Display → Legacy Applications** (Preferencias del sistema, pantalla, aplicaciones heredadas) permite que los programas se
  escalen solos.
