# FrameShift Command: primeros pasos

Esta página te lleva de la descarga a un [FrameShift Command](FrameShift-Command) que funciona: instalarlo,
conectarlo al diario del juego, orientarte por el menú, mantenerlo al día y guardar tus datos a salvo.

[[youtube:36dxfPQ5I5Y]]

---

## Instalación

Descarga FrameShift Command desde la página de versiones de Dominik:
**[github.com/Domo1702/frameshift-command](https://github.com/Domo1702/frameshift-command/releases/latest)**

- **Windows:** ejecuta el instalador `.exe`. FrameShift Command necesita Microsoft Edge WebView2, que tienen casi
  todos los PC; si el tuyo no lo tiene, el instalador lo descarga, así que sigue conectado. El instalador no está
  firmado, así que Windows puede avisarte antes de ejecutarlo.
- **Linux (x86-64):** instala el `.deb` o el `.rpm` con tu gestor de paquetes, o haz ejecutable la AppImage y
  arráncala (algunas distribuciones necesitan FUSE para las AppImage). FrameShift Command necesita WebKitGTK 4.1 y
  GTK 3; los paquetes DEB y RPM los instalan.

**Guías en vídeo:** Dominik está preparando una serie de vídeos tutoriales de FrameShift Command en su canal de YouTube, **[youtube.com/@Hajdek-M8](https://www.youtube.com/@Hajdek-M8)**.

---

## Conecta el diario del juego

Elite Dangerous escribe un diario de todo lo que haces. FrameShift Command lo lee y nunca lo modifica. Tampoco lo
sube nunca a ningún sitio.

### Dónde está el diario

| Instalación | Dónde busca FrameShift Command |
|---|---|
| Windows | `Saved Games\Frontier Developments\Elite Dangerous` en tu carpeta de usuario |
| Linux, Steam con Proton (también Steam en Flatpak) | El prefijo Proton del juego, bajo `steamapps/compatdata/359320`, en todas tus bibliotecas de Steam |
| Linux, otros lanzadores (Lutris, Heroic y otros) | No lo encuentra solo: usa **Examinar** |

### Primer arranque

1. Arranca FrameShift Command. Sin ningún comandante cargado, el Panel muestra **BIENVENIDO, COMANDANTE**.
2. Si encontró tu carpeta del diario, dice **Carpeta de diarios detectada en este ordenador.** Pulsa **Importar
   diarios detectados**.
3. Si no la encontró, pulsa **Conectar diarios**. Se abre **Ajustes → Conexión al diario**. Pulsa **Examinar**,
   elige la carpeta y después pulsa **Importar y vigilar**.

FrameShift Command importa primero todo tu historial del diario. Con años de juego puede tardar un poco. Después
sigue vigilando las líneas nuevas mientras juegas. Recuerda la carpeta y vuelve a conectarse solo la próxima vez que
lo arranques.

**Desconectar**, en la misma página de ajustes, deja de vigilar. Lo que ya importó se queda.

![Tarjeta de bienvenida de FrameShift Command](images/fsc-guide-welcome.png)

### Elige tu comandante

El desplegable de la parte superior de la ventana elige de quién son los registros que ves. **Siguiendo al
comandante activo** muestra al que estés jugando ahora mismo. Cada comandante aparece con su modo de juego: **Live**,
**Live Odyssey** o **Legacy**. Legacy tiene sus propios registros; Live y Live Odyssey comparten uno.

Al lado ves tus créditos, tu nave y tu sistema. Los créditos entre dos cargas de partida son una estimación: se
ajustan cada vez que cargas el juego.

### ¿Está conectado?

La barra de la parte superior de cada página muestra el estado de la conexión con el diario, la **Última
sincronización** y las **Fuentes de datos** que tienes activadas.

| Estado | Significado |
|---|---|
| **Supervisión activa** | Conectado. Los eventos nuevos aparecen mientras juegas. |
| **Importando** | Leyendo tu historial del diario. |
| **Desconectado** | No hay ninguna carpeta del diario conectada. |
| **Simulado** | Estás viendo la repetición simulada, no tus propios registros. |
| **Error** | Algo ha fallado. Revisa la carpeta en **Ajustes → Conexión al diario**. |

### Pruébalo sin el juego

**Probar la repetición simulada**, en la tarjeta de bienvenida, carga un comandante inventado para que puedas
echar un vistazo. Un aviso dice **REPETICIÓN SIMULADA · Todos los registros de comandantes mostrados aquí son
simulados.** y **Avanzar la repetición** la hace avanzar. La repetición nunca toca tus registros reales y no hace
consultas en línea.

Para salir, vuelve a conectar tu carpeta del diario: **Ajustes → Conexión al diario → Importar y vigilar**.

---

## El menú principal

El menú de la izquierda tiene el Panel arriba y después tres grupos. En **Ajustes → Pantalla y repetición →
Interfaz**, **Diseño de la navegación** cambia entre **Barra lateral completa**, **Barra de iconos** y
**Automático**.

| Página | Para qué sirve | Guía |
|---|---|---|
| **Panel** | Tu nave, tu sistema y tu estación de un vistazo, y los descubrimientos de esta visita. | [Panel](FrameShift-Guide-Dashboard) |
| **Inteligencia galáctica** | | |
| **Búsqueda de sistemas** | Busca sistemas, estaciones y servicios a tu alrededor. | [Búsqueda de sistemas](FrameShift-Guide-System-Search) |
| **Buscador de HGE** | Dónde encontrar emisiones de alto grado para un material. | [Búsqueda de sistemas](FrameShift-Guide-System-Search#buscador-de-hge) |
| **Misiones** | Tus misiones aceptadas, su progreso y un orden de paradas sugerido. | [Comercio](FrameShift-Guide-Trade#misiones) |
| **Materiales** | Tus materiales y dónde conseguir más. | [Materiales e ingeniería](FrameShift-Guide-Materials-Engineering#materiales) |
| **Mercancías** | Dónde comprar y vender, rutas comerciales y tu carga. | [Comercio](FrameShift-Guide-Trade#mercancías) |
| **Operaciones** | | |
| **Ingeniería** | Ingenieros, planos y planes de ingeniería. | [Materiales e ingeniería](FrameShift-Guide-Materials-Engineering#ingeniería) |
| **Naves y configuraciones** | Tu flota, los módulos almacenados y las configuraciones guardadas. | [Naves y configuraciones](FrameShift-Guide-Ships-Builds) |
| **Minería** | Una cabina de minería en directo y una búsqueda de puntos calientes. | [Minería y combate](FrameShift-Guide-Mining-Combat#minería) |
| **Operaciones de combate** | Una cabina de combate en directo: tu nave, tu objetivo, recompensas y bonos. | [Minería y combate](FrameShift-Guide-Mining-Combat#operaciones-de-combate) |
| **Navegación** | El planificador de rutas: importa y sigue rutas de Spansh. | [Navegación y transportador](FrameShift-Guide-Navigation-Carrier#planificador-de-rutas) |
| **Exploración** | Cuerpos, escaneos, tu ruta trazada, exobiología y ganancias sin vender. | [Exploración](FrameShift-Guide-Exploration) |
| **Powerplay** | Tu juramento, tu rango y tus méritos, y los sistemas objetivo. | [Powerplay](FrameShift-Guide-Powerplay) |
| **Transportador de flota** | Tu transportador, sus servicios y sus saltos. | [Navegación y transportador](FrameShift-Guide-Navigation-Carrier#transportador-de-flota) |
| **Utilidades** | | |
| **Búsqueda con IA** | Haz preguntas sobre tus registros, con tu propia clave de OpenAI. | [Ajustes](FrameShift-Guide-Settings#búsqueda-con-ia) |
| **Alertas del mercado** | Búsquedas de mercado guardadas, que se vuelven a comprobar mientras FrameShift Command está abierto. | [Comercio](FrameShift-Guide-Trade#alertas-de-mercado) |
| **Mapa galáctico** | Una lista de los sistemas que has visitado. | [Búsqueda de sistemas](FrameShift-Guide-System-Search#mapa-galáctico) |
| **Ajustes** | Diario, pantalla, notificaciones, voz, privacidad y datos. | [Ajustes](FrameShift-Guide-Settings) |

---

## Actualizaciones

**Windows.** FrameShift Command busca una versión nueva al arrancar y cada seis horas. Cuando la hay, un aviso la
nombra. No se descarga nada hasta que pulsas **Actualizar ahora**. Entonces la app se cierra, se instala y se vuelve
a abrir. Tus ajustes y los datos del diario se conservan. **Recordármelo más tarde** oculta el aviso. Puedes buscar
a mano, o desactivar la búsqueda automática, en **Ajustes → Datos y actualizaciones → Actualizaciones de la
aplicación**.

**Linux.** En Linux las actualizaciones son manuales. Descarga el paquete más reciente de la página de versiones e
instálalo encima del antiguo, igual que lo instalaste. Tus datos se quedan.

---

## Tus datos

Todo lo que sabe FrameShift Command está en una sola base de datos en tu ordenador, `frameshift.sqlite`:

- **Windows:** `%APPDATA%\com.frameshift.command\`
- **Linux:** `~/.local/share/com.frameshift.command/`

**Ajustes → Datos y actualizaciones → Base de datos y diagnóstico → Leer los diagnósticos** muestra la ruta exacta.
Las claves de API (OpenAI, EliteHub) no están en la base de datos: van al almacén de credenciales de tu sistema
(el Administrador de credenciales de Windows, o GNOME Keyring o KWallet en Linux).

### Copia de seguridad

Pulsa **Ajustes → Datos y actualizaciones → Base de datos y diagnóstico → Exportar copia de seguridad de SQLite** y
guarda el archivo `frameshift-backup.sqlite`. Contiene los registros privados de tu diario, así que guárdalo en
privado. Los diseños de página que guardaste no están en él.

### Restaurar

No hay botón de restaurar. Para restaurar a mano:

1. Cierra FrameShift Command.
2. Mueve a un lugar seguro el `frameshift.sqlite` actual y los archivos de al lado que terminan en `-wal` y `-shm`.
3. Copia tu copia de seguridad en la carpeta y cámbiale el nombre a `frameshift.sqlite`.
4. Arranca FrameShift Command.

Tus diarios son el registro de verdad. Si alguna vez se pierde la base de datos, apartarla e importar de nuevo tus
diarios reconstruye tu comandante. Lo que solo existe en FrameShift Command, como las configuraciones y las rutas
guardadas, necesita la copia de seguridad.

---

## Idioma

**Ajustes → Idioma y voz** tiene dos opciones separadas.

- **Idioma de la aplicación:** **Seguir a Elite Dangerous**, **Seguir al sistema operativo** o **Elegir
  manualmente**. FrameShift Command está en inglés, alemán, francés, español, ruso y portugués de Brasil. Una
  instalación nueva sigue a tu sistema operativo. Las traducciones son nuevas y todavía las están revisando
  hablantes nativos. Algunas etiquetas siguen en inglés.
- **Idioma de los avisos:** **Usar el idioma de la aplicación**, o cualquiera de los seis. Puedes leer en alemán y
  oír inglés, por ejemplo. Los avisos hablados necesitan el motor de voz: consulta
  [Ajustes, voz y privacidad](FrameShift-Guide-Settings#avisos-de-voz).

---

## Con Elite Intel

Usa Elite Intel junto con FrameShift Command y Vega puede abrir sus páginas por voz, decir sus avisos con la voz de
tu nave y volar los planes que hagas en él. Consulta [FrameShift Command con Elite Intel](FrameShift-Elite-Intel)
para conectar las dos apps.
