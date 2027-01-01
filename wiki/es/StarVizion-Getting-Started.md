# StarVizion: primeros pasos

StarVizion convierte datos en vivo en pequeñas ventanas animadas llamadas **Vizlets**: un punto que sigue tu joystick,
una barra que se llena con el acelerador, el chat de tu directo, un Super Chat que ilumina la pantalla. Ponlas en OBS,
encima del juego, en un segundo monitor o en VR.

StarVizion **solo lee** tus mandos y muestra lo que hacen. Nunca envía ni cambia ninguna entrada, y nunca toca los
archivos del juego. Funciona con cualquier juego, o sin ninguno.

> **Esto es una beta.** La versión 0.5.0 es la primera que se puede descargar. Por ahora la aplicación está solo en
> inglés: estas páginas están traducidas, pero las etiquetas siguen en inglés, tal como las muestra la aplicación.
> Cuéntanos lo que no funcione en el [chat de Matrix](https://app.element.io/#/room/#krondor:matrix.org).

![Un Vizlet con un punto móvil y una barra de acelerador encima de un juego](images/sv-hero-in-game.png)

---

## Descarga

**[Descarga StarVizion desde su página de versiones](https://github.com/SudoKrondor/StarVizion/releases)**

| Tu ordenador | Archivo |
|---|---|
| Windows 10 u 11, 64 bits | `StarVizion-Setup.exe` |
| Linux, 64 bits, una distribución de 2022 o posterior (Ubuntu 22.04, Debian 12, Fedora 36 y más recientes) | `StarVizion-x86_64.AppImage` |

Hasta la versión 1.0, todas las versiones llevan la marca **Pre-release** en esa página. Elige la de arriba del todo y
abre **Assets** si no ves los archivos.

### Windows

1. Abre `StarVizion-Setup.exe`. Puede que el navegador diga que el archivo no se descarga con frecuencia: consérvalo.
2. Es posible que Windows muestre **Windows protegió su PC** (Windows protected your PC), porque StarVizion no tiene un certificado de
   pago. Haz clic en **Más información** (More info) y después en **Ejecutar de todas formas** (Run anyway).
3. Sigue el instalador. Instala la aplicación solo para ti y no pide permisos de administrador.

Si Windows dice que lo bloqueó el **Control inteligente de aplicaciones** (Smart App Control), no se puede hacer una
excepción para un solo programa. StarVizion no puede funcionar en ese ordenador mientras esa función esté activada.

### Linux

1. Pon `StarVizion-x86_64.AppImage` donde quieras guardarlo. Es el programa completo; no se instala nada.
2. Hazlo ejecutable, en las propiedades del archivo o en un terminal:

   ```bash
   chmod +x StarVizion-x86_64.AppImage
   ```

3. Ábrelo. Si dice que falta FUSE, instala `fuse3` con tu gestor de paquetes.

### Comprobar la descarga (opcional)

`SHA256SUMS.txt`, en la misma página, contiene la suma de comprobación de los dos archivos. Compárala con lo que
muestra esto:

```bash
# Windows
certutil -hashfile StarVizion-Setup.exe SHA256
# Linux
sha256sum StarVizion-x86_64.AppImage
```

---

## Tu primer Vizlet en dos minutos

StarVizion trae Vizlets ya hechos, llamados plantillas. Esta necesita un joystick o un gamepad. ¿No tienes ningún mando
a mano? Usa **Dot Grid** o **YouTube Chat** y sáltate los pasos 2 a 5.

1. Abre la pestaña **EDITOR**, pulsa **+ New Vizlet from template** (nuevo Vizlet desde plantilla) y elige
   **Stick Radar**. Su ventana aparece enseguida arriba a la derecha de tu monitor principal, y su grafo se abre en el editor.
2. Busca el nodo que dice **missing** (falta). Es el joystick con el que se hizo la plantilla.
3. En ese nodo, abre el selector de arriba y elige tu joystick.
4. Si el nodo te pide emparejar señales, pulsa **Move it** (muévelo) junto a **Roll** y mueve el joystick hacia los
   lados. Haz lo mismo con **Pitch** y muévelo hacia delante.
5. Mueve el joystick. El punto lo sigue.

![Stick Radar en el editor, con el selector del nodo de dispositivo abierto](images/sv-first-vizlet.png)

Arrastra la ventana adonde la quieras. No hay nada que guardar: StarVizion guarda cada cambio por sí solo, y la barra
superior dice **✔ All changes saved** (todos los cambios guardados).

**¿Y ahora?**

| Quieres | Lee |
|---|---|
| Mostrarlo en OBS, encima del juego o en VR | [OBS, juegos y VR](StarVizion-On-Screen) |
| Crear uno propio, paso a paso | [Crea tu primer Vizlet](StarVizion-First-Vizlet) |
| Mostrar el chat de tu directo, o una alerta con sonido | [Chat y alertas](StarVizion-Live-Chat) |

---

## La ventana principal

![La pestaña LIBRARY con Vizlets, HoloFrames y la biblioteca](images/sv-library.png)

- **LIBRARY** (biblioteca) contiene todo lo que has hecho, y las plantillas. Aquí enciendes y apagas los Vizlets.
  Consulta [Biblioteca](StarVizion-Library).
- **EDITOR** es donde construyes. Consulta [El editor](StarVizion-Editor).
- **La barra superior** tiene también **Undo** (deshacer), **Redo** (rehacer), un botón de altavoz que silencia todos
  los sonidos y el engranaje que abre **Settings** (ajustes).
- **La barra inferior** tiene el **Output Log**, un registro de lo que ha pasado, y **Problems** (problemas), que solo
  muestra lo que hay que arreglar ahora. **Show in graph** (mostrar en el grafo), junto a un problema, te lleva a él.

---

## Actualizaciones

StarVizion busca una versión nueva al arrancar. Cuando la hay, la barra superior la indica:

- **What is new** (novedades) muestra qué ha cambiado.
- **Update and restart** (actualizar y reiniciar) la descarga, comprueba que de verdad viene de nosotros, la instala y
  vuelve a arrancar StarVizion.

Nunca se instala nada por sí solo. Un reinicio cierra tus Vizlets un momento, así que
**no actualices en mitad de un directo**. Si una actualización falla, StarVizion dice por qué, y no se ha cambiado nada.

En **Settings** puedes desactivar **Look for a new version at start** (buscar una versión nueva al arrancar).
**Also offer beta versions** (ofrecer también versiones beta) está activado hasta la 1.0.

Un StarVizion antiguo no puede abrir lo que ha guardado uno más nuevo, así que volver a una versión anterior implica
volver también a una [copia de seguridad](StarVizion-Sharing-Backups#copias-de-seguridad).

---

## Desinstalar

- **Windows:** desinstala StarVizion en **Configuración → Aplicaciones** (Settings → Apps) de Windows.
- **Linux:** borra la AppImage.

Lo que has hecho se conserva. Para quitarlo también, borra estas carpetas:

| Sistema | Carpetas |
|---|---|
| Windows | `%APPDATA%\StarVizion` |
| Linux | `~/.local/share/StarVizion` y `~/.config/StarVizion` |
