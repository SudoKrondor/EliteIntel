# FrameShift Command: ajustes, voz y privacidad

FrameShift Command funciona a partir del diario del juego, en tu ordenador. Todo lo que sale a internet, y todo lo
que dice en voz alta, es algo que activas aquí. Esta página repasa **Ajustes**, los avisos de voz, la página Búsqueda
con IA y lo que sale de tu ordenador y cuándo.

---

## Las secciones de ajustes

| Sección | Qué contiene |
|---|---|
| **Conexión al diario** | La carpeta del diario: **Examinar**, **Importar y vigilar**, **Desconectar**. Consulta [Primeros pasos](FrameShift-Guide-Getting-Started#conecta-el-diario-del-juego). |
| **Pantalla y repetición** | **Tamaño de texto**, **Diseño de la navegación**, **Interfaz compacta**, **Siempre visible (esta sesión)** y la repetición simulada. |
| **Notificaciones y superposición** | Dónde aparecen las ventanas emergentes de descubrimientos, durante cuánto tiempo y de qué tipos. Más abajo. |
| **HUD táctico — experimental** | El HUD dibujado sobre tu cabina. Consulta [HUD táctico](FrameShift-Guide-Tactical-HUD). |
| **Idioma y voz** | El idioma de la aplicación y el de los avisos. Consulta [Primeros pasos](FrameShift-Guide-Getting-Started#idioma). |
| **Avisos de voz** | El motor de voz, las voces y lo que se dice en voz alta. Más abajo. |
| **Proveedores y privacidad** | Cada servicio en línea, con su propio interruptor. Más abajo. |
| **Integraciones** | La conexión con Elite Intel. Al final de esta página. |
| **Datos y actualizaciones** | **Exportar copia de seguridad de SQLite**, **Leer los diagnósticos** y las actualizaciones. Consulta [Primeros pasos](FrameShift-Guide-Getting-Started#tus-datos). |

**Siempre visible (esta sesión)** mantiene FrameShift Command encima de las demás ventanas hasta que lo cierras; no se
guarda.

---

## Notificaciones y superposición

Estos ajustes deciden cómo aparecen los avisos de descubrimiento y de llegada. Con las ventanas emergentes
desactivadas, los avisos siguen yendo a Descubrimientos del sistema actual del
[Panel](FrameShift-Guide-Dashboard#descubrimientos-del-sistema-actual).

**Ventanas emergentes**
- **Destino de las notificaciones:** **Solo FrameShift Command** (predeterminado), **Solo superposición en Elite
  Dangerous**, **Aplicación y superposición en el juego** o **Ventanas emergentes desactivadas**.
- **Duración de la ventana emergente:** 3, 5 o 10 segundos. **Reproducir un sonido de notificación:** desactivado
  por defecto.

**Alertas de descubrimiento**
- **Categorías de notificaciones:** **Exobiología**, **Minería**, **HGE**, **Powerplay**, **Combate**, **Navegación**.
  Desactivar una detiene los avisos nuevos de ese tipo, tanto las ventanas emergentes como el historial.
- **Mostrar tarjetas de recogida de muestras:** una tarjeta por cada muestra genética, con el progreso y el valor
  estimado.

**Superposición en el juego** (solo Windows)
- Muestra las tarjetas sobre el juego. Elige primero un destino que incluya la superposición en el juego; después
  ajusta **Monitor** (**Automático — cliente del juego** encuentra la pantalla en la que está el juego),
  **Posición**, **Tamaño de la ventana emergente** y **Opacidad**.
- La línea de estado te dice si FrameShift Command ve el juego. Las tarjetas solo aparecen mientras el juego está en
  primer plano. **Probar superposición** envía una tarjeta de prueba: vuelve al juego en menos de 30 segundos para
  verla.
- Juega en modo sin bordes o en ventana. La pantalla completa exclusiva puede ocultar las tarjetas.

En Linux las opciones de superposición en el juego aparecen en gris, y los avisos solo se muestran en FrameShift
Command.

---

## Avisos de voz

FrameShift Command puede decir en voz alta sus avisos: HGE, exobiología, puntos calientes de minería y más. Usa
Supertonic, las mismas 45 voces que Elite Intel, generadas en tu propio ordenador. No se envía nada a internet para
hablar.

### Instala el motor de voz

El motor de voz no viene en el instalador. Instálalo una vez, en **Ajustes → Avisos de voz**:

1. En Linux la página solo muestra **Instalar el motor de voz** hasta que lo instalas; los ajustes de voz aparecen
   después. En Windows, abre la pestaña **Biblioteca de voces**.
2. Pulsa **Descargar e instalar Supertonic** (unos 155 MB). Descarga, comprueba y descomprime los archivos.
3. Cuando el cuadro dice **Verificado y instalado**, ya está. A partir de entonces funciona sin conexión.

¿El PC de juego no tiene internet? **Importar archivos originales** acepta en su lugar los dos archivos de descarga
originales.

### Las pestañas

- **General:** **Activar los avisos de voz** (desactivado hasta que lo actives). **Nivel de avisos** elige
  **Descubrimientos y muestras importantes** (predeterminado) o **Todas las categorías activadas**. Además **Volumen
  general de voz**, **Velocidad general de voz**, **No repetir avisos durante esta visita al sistema** y **Probar
  aviso**.
- **Asignación de voces:** cuatro categorías, cada una con su propia voz, volumen, velocidad e interruptores:
  - **HGE:** **HGE confirmados**, **Oportunidades de HGE previstas**, **Señales confirmadas a punto de caducar**.
  - **Exobiología:** **Señales biológicas**, **Muestras genéticas**, **Análisis completado**, **Hallazgos de alto
    valor**.
  - **Minería:** **Puntos calientes confirmados**, **Reservas prístinas confirmadas**, **Yacimientos notificados por
    la comunidad**.
  - **Otros:** eventos de Powerplay, alertas de la cabina de combate e indicaciones de navegación. Desactivado por
    defecto.
- **Biblioteca de voces:** explora las 45 voces, **Reproducir muestra** para oír una y asígnala a una categoría.
- **Avanzado:** los hilos de CPU, la caché de audio y **Elegir la carpeta de almacenamiento del modelo** para guardar
  las voces en otro sitio.

**Detener reproducción**, arriba, la silencia al instante. Las **Categorías de notificaciones** de más arriba siguen
aplicándose: un tipo que desactivaste allí tampoco se dice en voz alta.

### Adónde va el sonido

- **Windows:** **Dispositivo de salida de voz** elige la salida, o **Salida predeterminada de Windows**. Si el
  dispositivo que elegiste desaparece, la voz se detiene hasta que elijas otro.
- **Linux:** la voz suena por la salida predeterminada de tu sistema, a través de PipeWire o PulseAudio (o ALSA, donde
  el control de volumen no tiene efecto). Dirígela en los ajustes de sonido.

Con Elite Intel conectado, Vega puede decir estas frases en su lugar: consulta [Con Elite Intel](#con-elite-intel).

---

## Proveedores y privacidad

Cada servicio en línea tiene su propio interruptor en **Ajustes → Proveedores y privacidad**, y todos empiezan
desactivados. Ninguno funciona durante la repetición simulada. Los datos de la comunidad pueden estar desfasados:
FrameShift Command muestra cuándo se hizo cada informe.

- **EDSM:** **Permitir consultas de sistemas a EDSM**. Detalles de estaciones y sistemas de EDSM, que usan Búsqueda de
  sistemas, Buscador de HGE, Misiones, Exploración y el Panel.
- **Spansh:** **Permitir búsquedas cercanas en Spansh**. Búsquedas alrededor de un sistema: estaciones, servicios,
  mercados, candidatos de HGE y puntos calientes de minería.
- **Inteligencia de Powerplay:** **Activar datos de la comunidad de EliteHub** añade los datos de Powerplay de
  EliteHub a la página Powerplay. La clave de EliteHub es opcional.
- **Inteligencia de exobiología:** **Permitir consultas de sistemas a Canonn (solo lectura)** añade los avistamientos
  de vida de la comunidad de Canonn.
- **Asistente de OpenAI:** para la Búsqueda con IA, más abajo.
- **EDData** no está aquí: su interruptor, **Permitir consultas a EDData (sistema y filtros)**, está en la página
  [Mercancías](FrameShift-Guide-Trade).

---

## Búsqueda con IA

Búsqueda con IA responde a preguntas sobre tus propios registros: tus naves, materiales, ingenieros, misiones y
configuraciones guardadas. También puede preparar un borrador de configuración de nave para ti. Usa OpenAI con tu
propia clave, y le pagas a OpenAI lo que uses. Todo lo demás de FrameShift Command funciona sin ella.

### Configúrala

1. Consigue una clave de API de OpenAI.
2. Abre **Ajustes → Proveedores y privacidad → Asistente de OpenAI**.
3. Activa **Permitir compartir con la IA el contexto del comandante bajo demanda**.
4. Pega la clave en **Clave de API** y pulsa **Guardar la clave de forma segura**. El estado cambia a **Clave
   configurada**.
5. Elige un **Modelo**. **Eliminar la clave** vuelve a borrar la clave.

### Pregunta

Abre **Búsqueda con IA** desde el menú, o escribe en el cuadro del Panel. Escribe una pregunta y pulsa la flecha. Las
respuestas se construyen con lo que registró tu diario, más los informes de la comunidad ya guardados de los servicios
que activaste. Búsqueda con IA no consulta nada en directo, así que comprueba los precios y las existencias en el
juego. La conversación no se guarda: se borra cuando cambias de comandante.

### Prepara un borrador de configuración

Pide una nave para un trabajo, como exploración o minería de núcleo. Una respuesta puede contener hasta tres tarjetas
de **Borrador inicial**, con coste, alcance de salto, carga y energía. **Aplicar borrador al planificador** abre el
borrador en [Naves y configuraciones](FrameShift-Guide-Ships-Builds), donde el planificador calcula las cifras
reales. No se guarda nada hasta que lo guardes tú. Comprueba los ingenieros y las existencias antes de comprar.

### Qué se envía

Solo cuando pulsas enviar: tu pregunta y los registros que la IA le pide a FrameShift Command, como tu sistema actual,
materiales, naves, ingenieros, misiones y configuraciones guardadas recientes. Tu nombre de usuario se quita de las
rutas de archivo. Se le indica a OpenAI que no guarde la solicitud. Nunca se envía una solicitud por algo que haya
pasado en el juego.

---

## Qué sale de tu ordenador

No se sube nada de tu diario: ni el diario, ni el nombre de tu comandante, ni tu historial. No hay subida a Inara ni a
EDDN.

| Interruptor | Qué se envía | Cuándo |
|---|---|---|
| **Buscar actualizaciones automáticamente** (activado desde el principio) | Una solicitud a la página de versiones de GitHub; ningún dato del comandante | Al arrancar y cada seis horas; la descarga solo cuando pulsas **Actualizar ahora** |
| **Permitir consultas de sistemas a EDSM** | Los nombres de los sistemas que consultas | Cuando buscas; cuando llegas a un sistema; en segundo plano para los sistemas de una ruta trazada |
| **Permitir búsquedas cercanas en Spansh** | El sistema alrededor del que buscas, el alcance y tus filtros | Cuando buscas; también después de cada salto, para candidatos de HGE y puntos calientes de minería cerca de ti |
| **Activar datos de la comunidad de EliteHub** | Nombres de sistemas, el poder y el estado que elegiste | Cuando buscas, y con **Actualización automática de Powerplay**, que reutiliza los resultados durante diez minutos |
| **Permitir consultas de sistemas a Canonn (solo lectura)** | El nombre del sistema en el que estás | Al llegar, o cuando pulsas **Actualizar los datos de la comunidad** |
| **Permitir consultas a EDData** (página Mercancías) | Un nombre de sistema, la mercancía y el alcance | Cuando buscas mercados con EDData |
| **Permitir compartir con la IA el contexto del comandante bajo demanda** | Tu pregunta y los registros que pide la IA | Solo cuando envías una pregunta |
| **Descargar e instalar Supertonic** | Una descarga normal desde GitHub | Solo cuando lo pulsas |
| **Activar la conexión con Elite Intel** | Órdenes de página y frases habladas, solo dentro de tu propio ordenador | Mientras está conectado |

---

## Con Elite Intel

**Ajustes → Integraciones → Elite Intel** conecta FrameShift Command con Elite Intel en el mismo ordenador. Activa
**Activar la conexión con Elite Intel** y Vega podrá abrir las páginas de FrameShift Command, activar y desactivar su
HUD táctico y usar tus configuraciones, rutas y objetivos de Powerplay guardados. Con los avisos de voz activados y
**Hablar a través de Elite Intel** activado, Vega dice los avisos de FrameShift Command con la voz de tu nave, así que
las dos apps nunca hablan a la vez. Consulta [FrameShift Command con Elite Intel](FrameShift-Elite-Intel) y
[Control por voz](FrameShift-Voice-Control).
