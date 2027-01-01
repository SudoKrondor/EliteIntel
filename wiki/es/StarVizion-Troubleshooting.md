# StarVizion: solución de problemas

Mira primero **Problems** (problemas) en la barra inferior. Muestra lo que hay que arreglar, y **Show in graph** (mostrar
en el grafo) te lleva allí. El **Output Log** (registro), a su lado, dice qué ha pasado y cuándo.

---

## Al arrancar

**Windows dice «Windows protegió su PC» (Windows protected your PC).** StarVizion no tiene un certificado de pago. Haz
clic en **Más información** (More info) y después en **Ejecutar de todas formas** (Run anyway).

**Windows dice que lo bloqueó el Control inteligente de aplicaciones (Smart App Control).** No se puede hacer una
excepción para un solo programa. StarVizion no puede funcionar mientras esa función esté activada.

**La AppImage no hace nada en Linux.** Hazla ejecutable con `chmod +x` y arráncala desde un terminal para ver qué dice.
Si falta FUSE, instala `fuse3`. Tu distribución tiene que ser de 2022 o posterior.

**«StarVizion is already running.» (StarVizion ya está en marcha).** Solo uno puede usar tus datos a la vez. Busca su
ventana, o ciérralo en el administrador de tareas.

**Dice que no se puede abrir lo que has hecho.** El archivo está dañado, o lo ha guardado un StarVizion más nuevo.
**Start with a new one** (empezar con uno nuevo) conserva el archivo antiguo al lado, con otro nombre. Después recupera una
[copia de seguridad](StarVizion-Sharing-Backups#copias-de-seguridad). O pulsa **Quit** (salir) e instala la versión más
reciente.

---

## No veo mi Vizlet

1. ¿Está en **ON** (encendido) en **LIBRARY** (biblioteca)? Si dice **ON, hidden** (encendido, oculto), pulsa **Show**
   (mostrar) en su HoloFrame, o mira **When to show** (cuándo mostrar) en los ajustes de su ventana.
2. ¿Hay algo en el **nodo del Vizlet**? Solo se dibuja lo que está en su lista.
3. Activa **Show outline** (mostrar contorno). Puede que la ventana esté ahí, sin nada dentro.
4. En **Vizlet Window** (ventana del Vizlet), pon **X** e **Y** en 100. Puede que esté en un monitor que ya no existe.
5. ¿Está el juego en pantalla completa exclusiva? Usa el modo **sin bordes**.

---

## No se mueve

- Mira el nodo del dispositivo. ¿Se mueve la barra cuando mueves el joystick? Si no, el dispositivo no está conectado, o
  es otro eje.
- **missing** (falta) o **to match** (por emparejar) en el nodo:
  [elige tu dispositivo](StarVizion-Controllers#elegir-otro-dispositivo).
- ¿Está en rojo la línea de la Synapse? Su fórmula tiene un error.
- ¿Está el eje en la línea correcta? En **Rotation** (rotación) gira, y un círculo que gira parece que está quieto.

**Mi mando no está en la lista.** En Linux, busca un comando
[debajo de los iconos](StarVizion-Controllers#linux-un-mando-que-no-aparece). En Windows, comprueba si el mando funciona
en la ventana de dispositivos de juego del propio Windows.

---

## OBS

**Mi Vizlet no está en la lista de OBS (Linux).** Activa **Capture window** (ventana de captura) en los ajustes de su
ventana.

**El fondo es negro.** En Windows, pon el **Método de captura** (Capture Method) en **Windows 10 (1903 and up)**. O usa un
[fondo de color y un filtro Color Key](StarVizion-On-Screen#si-el-fondo-no-es-transparente).

**El Vizlet ya no está encima del juego desde que activé Capture window (Linux).** Un juego que ocupa toda la pantalla lo
tapa. Duplica el Vizlet y activa **Capture window** solo en uno de ellos.

**Hay un marco fino alrededor.** Desactiva **Show outline**.

---

## No puedo hacer clic en la ventana ni arrastrarla

**Click-through** (los clics la atraviesan) o **Locked** (bloqueada) está activado. Desactívalo en el nodo del Vizlet o en
**Vizlet Window**.

---

## Chat

- **Connect (conectar) está en gris.** Pasa el ratón por encima: dice qué falta.
- **YouTube no se conecta.** ¿Está la emisión en directo, y su chat activado? ¿Es la dirección de esta emisión, y no la de
  la anterior? ¿Está **YouTube Data API v3** habilitada para tu clave?
- **Se detiene con un mensaje sobre la cuota.** Se ha agotado la asignación diaria de Google para tu clave. Vuelve a
  empezar a medianoche, hora del Pacífico.
- **Twitch me pide otra vez que inicie sesión.** Has retirado el permiso en Twitch, o has cambiado la contraseña. Pulsa
  **Connect**.
- **No aparece nada aunque está conectado.** Pulsa **Try chat line** (probar línea de chat). Si esa línea aparece, espera
  a una real.

**No oigo ningún sonido.** ¿Está silenciado el altavoz de la barra superior? ¿Está subido el volumen, en **Settings**
(ajustes) y en el Audio? Un sonido se reproduce solo con un evento de tu directo, no con un botón de tu mando.

---

## Lo que esta beta todavía no puede hacer

- Mostrar imágenes o vídeos
- Usar datos de un juego, o plugins hechos por otros. Está previsto un plugin de Elite Intel.
- Leer el teclado o el ratón
- VR en Linux
- Dibujar encima de un juego en pantalla completa exclusiva
- Idiomas distintos del inglés

---

## Cuéntanoslo

¿Has encontrado algo que no funciona? Ven al [chat de Matrix](https://app.element.io/#/room/#krondor:matrix.org)
([¿es tu primera vez en Matrix?](../Matrix-How-To.html)) o abre una
[incidencia en GitHub](https://github.com/SudoKrondor/StarVizion/issues). Dinos, por favor:

- tu sistema, y si usas Wayland o X11 en Linux,
- qué hiciste y qué viste,
- y qué dice el **Output Log**.

Si el problema es un Vizlet concreto, [expórtalo](StarVizion-Sharing-Backups#compartir-lo-que-has-hecho) y envía también
el archivo.
