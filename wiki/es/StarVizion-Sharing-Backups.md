# StarVizion: compartir, copias de seguridad y ajustes

Dale un Vizlet a un amigo, guarda a salvo lo que has hecho y configura StarVizion a tu gusto.

---

## Compartir lo que has hecho

**Para dar:** elige **Export…** (exportar) en el menú **···** de un Vizlet o un HoloFrame, o en el menú del botón derecho
de un nodo o un Cortex. Obtienes un solo archivo, con sus sonidos dentro.

**Para recibir:** pulsa **Import…** (importar) en **LIBRARY** (biblioteca), o suelta el archivo en la ventana de
StarVizion.

![El botón Import… y un Vizlet importado, apagado](images/sv-import.png)

| Compartes | El archivo termina en |
|---|---|
| Un Vizlet | `.svvizlet` |
| Un HoloFrame con sus Vizlets | `.svholoframe` |
| Un Cortex | `.svcortex` |
| Un solo nodo | `.svengram`, `.svsynapse`, `.svkinesis`, `.svglia` |

- Un Vizlet o un HoloFrame importado está en **OFF** (apagado). Míralo primero y enciéndelo después.
- Si se hizo para un mando, [elige el tuyo](StarVizion-Controllers#elegir-otro-dispositivo).
- El número de serie de tus mandos **no** está en el archivo, y tampoco tu clave de YouTube ni tu sesión de Twitch.
- Un archivo no puede ejecutar ningún programa. Solo contiene formas, ajustes y fórmulas.

---

## Copias de seguridad

StarVizion hace una copia de seguridad en el primer arranque de cada día y conserva las siete últimas. Cambia el número
en **Settings → Backups → Automatic** (ajustes, copias de seguridad, automáticas). **Back up now** (hacer copia ahora)
crea una que se conserva hasta que borres su archivo.

![Una copia de seguridad abierta en Settings](images/sv-backup.png)

Haz clic en una copia de seguridad para ver qué contiene, y después:

- **Put back** (recuperar) trae de vuelta una cosa que ya no tienes. Si todavía la tienes, el botón dice **Put back a copy** (recuperar una copia), y la de la copia de seguridad queda junto a la tuya.
- **Put everything back…** (recuperarlo todo) lo deja todo como estaba. Antes se hace una copia de seguridad de lo que
  tienes ahora. Esto no se puede deshacer con **Undo** (deshacer).

Una copia de seguridad no contiene tu tema, la disposición de la ventana, tu clave de YouTube ni tu sesión de Twitch.

Las copias de seguridad están en una carpeta junto a tus datos, indicada en **Backups**. Si se rompe el disco, pierdes
las dos cosas, así que copia una a otro sitio de vez en cuando.

---

## Ajustes

El engranaje de la barra superior los abre.

![La ventana Settings](images/sv-settings.png)

| Ajuste | Qué hace |
|---|---|
| **Theme** | El tema: **Dark** (oscuro), **Light** (claro), **Colour-blind friendly** (apto para daltónicos) o **High contrast** (alto contraste). Cambia StarVizion, nunca tus Vizlets. |
| **Text size** | El tamaño del texto, del 90 al 150 %. **Ctrl** con **+** o **−** también lo cambia, y **Ctrl+0** lo restablece. |
| **Moving dashes on Signal wires** | Rayas en movimiento que muestran en los cables hacia dónde van los datos. |
| **Volume** | Lo fuerte que suenan todos los sonidos. |
| **Updates** | Consulta [Actualizaciones](StarVizion-Getting-Started#actualizaciones). |
| **Backups** | Consulta más arriba. |

---

## Dónde están tus datos

| | Windows | Linux |
|---|---|---|
| Lo que has hecho | `%APPDATA%\StarVizion` | `~/.local/share/StarVizion` |
| Ajustes | `%APPDATA%\StarVizion` | `~/.config/StarVizion` |

Arranca StarVizion con `--data-folder` y una carpeta para tener un segundo conjunto, separado:

```bash
./StarVizion-x86_64.AppImage --data-folder ~/StarVizion-test
```

---

## Lo que sale de tu ordenador

| Cuándo | Qué | A quién |
|---|---|---|
| Al arrancar, si no lo has desactivado | Una consulta sobre la versión más reciente. GitHub ve tu dirección IP, como cualquier sitio web, y nada de lo que haces. | GitHub |
| Una vez al día, si no lo has desactivado | La versión y si es Windows o Linux, con un identificador aleatorio que no dice nada de ti, para saber cuántos usan StarVizion. Google ve tu dirección IP, como cualquier sitio web. | Google (Firebase) |
| Mientras YouTube está conectado | Tu clave de API y el id de tu emisión | Google |
| Mientras Twitch está conectado | Tu sesión | Twitch |

Eso es todo. Lo que haces y lo que creas nunca se cuenta ni se nos envía, y no hay cuenta con nosotros ni publicidad.
Para desactivar el recuento diario, abre **Settings** (ajustes) y quita la marca de **Count this installation** (contar
esta instalación).

La clave y la sesión se guardan en archivos en
tu ordenador, y nunca se escriben en el registro. No están cifradas, así que no le des tu carpeta de datos a nadie.
