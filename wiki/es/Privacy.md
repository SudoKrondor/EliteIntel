# Política de privacidad de EliteIntel

Esta política explica qué datos se manejan, cómo se utilizan y qué opciones están disponibles.

*Última actualización: 1 de enero de 2027*

La app para teléfono Elite Intel HUD tiene [su propia política de privacidad](Mobile-HUD-Privacy).

StarVizion es una aplicación aparte. Lo que envía está en «Lo que sale de tu ordenador», en [esta página](StarVizion-Sharing-Backups).

## Resumen

EliteIntel es una aplicación de código abierto disponible en [GitHub](https://github.com/SudoKrondor/EliteIntel). Utiliza reconocimiento de voz (STT), síntesis de voz (TTS) y modelos de lenguaje a gran escala (LLM) para procesar datos del juego.

La app puede ejecutarse completamente sin conexión usando STT local (NVIDIA Parakeet), LLM local (LM Studio) y TTS local (Supertonic TTS). En esta configuración nada sale de la máquina salvo el recuento diario de instalaciones que se describe más abajo. Cuando se utilizan servicios en la nube, los datos se transmiten tal como se describe a continuación. Un informe de soporte solo sale de la máquina si lo envías.

## ¿Qué datos se manejan?

En el uso normal no se recopila información personal, incluyendo nombres, direcciones o datos de ubicación. La única excepción es un informe de soporte, que solo sale de tu ordenador si lo envías (ver más abajo). Los siguientes tipos de datos son manejados:

- **Claves API**: Se utilizan para autenticar solicitudes a los servicios de TTS y LLM en la nube. Se almacenan cifradas en una base de datos SQLite local. Se transmiten únicamente en los encabezados de las solicitudes a los servicios correspondientes (Google para TTS; xAI, OpenAI o Anthropic para LLM).

- **Datos de texto (TTS)**: Al usar Google TTS, el texto de respuesta se envía a Google. Al usar Supertonic TTS, ningún dato abandona la máquina.

- **Datos del juego (LLM)**: Los datos relevantes del juego (detalles de misiones, datos de mercado, resultados de escaneos, etc.) se envían al LLM configurado. El nombre del Comandante nunca se transmite. La IA te dirige por el título, tratamiento o apodo que hayas configurado.

- **Estadísticas de instalación**: Una vez al día la app envía su número de versión y su sistema operativo (Windows o Linux) a Google Firebase, con un identificador anónimo aleatorio creado para esta instalación. No se envía nada más: ni nombre de Comandante, ni datos del juego, ni ajustes. Solo sirve para contar cuántas instalaciones están activas, y con qué versión y sistema operativo.

- **Conjuntos de masacre (con tu consentimiento)**: Solo mientras el uso compartido está activado (pestaña Comandante, página Conjuntos de masacre, desactivado por defecto), la app envía los conjuntos de misiones de masacre de piratas que ha aprendido de los diarios: nombres de sistemas estelares, facciones y estaciones, el número de zonas de extracción de recursos y el día en que se vio un conjunto por última vez. No se envía ningún nombre de Comandante, ID de misión, recompensa ni nada que identifique a un jugador. Los conjuntos de todas las instalaciones se comprueban y se publican en [elite-intel.org/data/massacre-sets.json](https://www.elite-intel.org/data/massacre-sets.json), sin indicar quién los informó.

- **Informes de soporte (solo si envías uno)**: La ventana **Informar de un error** envía lo que escribes, tu dirección de correo si la das, tu sistema operativo y la versión de la app, y un paquete de soporte. El paquete contiene los registros de la app, tu diario de juego más reciente, los archivos de estado del juego (carga, mercado, ruta y similares), tus asignaciones de teclas, tus comandos personalizados e informes sobre tu configuración: micrófono, mandos, LM Studio, ajustes de IA (las claves API y las contraseñas nunca se incluyen), la memoria de VEGA, tu lista de pronunciación y tus teléfonos vinculados. El diario contiene tu nombre de comandante y tu ID, los nombres de tus naves, dónde has estado y el chat que recibiste en el juego, incluidos los mensajes de otros jugadores. Los registros pueden contener la carpeta de usuario de tu ordenador, que a menudo es tu nombre. **Guardar en un archivo** escribe el paquete en tu propio disco y no envía nada.

## ¿Cómo se usan estos datos?

- **Claves API**: Se conservan en la base de datos local y se usan únicamente para autenticar solicitudes a servicios de terceros.

- **Audio y texto**: Se envían a Google solo para el procesamiento de TTS. Google procesa los datos según su propia política de privacidad. La retención de datos para mejoras del servicio está desactivada por defecto en el uso estándar de la API.

- **Datos del juego**: La app no transmite todos los eventos del juego al LLM. Recopila y almacena los datos relevantes localmente y luego envía extractos específicos cuando se emite un comando o consulta. El LLM no tiene acceso persistente a los datos del juego.

## ¿Adónde van los datos?

- **Google (TTS)**: El texto se envía a los servicios en la nube de Google. Está regido por la [Política de privacidad de Google](https://policies.google.com/privacy).

- **xAI / OpenAI / Anthropic (LLM)**: Los extractos de datos del juego se envían al LLM en la nube que esté configurado. Están regidos por sus respectivas políticas de privacidad.

- **Google Firebase (estadísticas de instalación y conjuntos de masacre)**: Se guardan en Google Cloud Firestore con el identificador anónimo de la instalación. Cada instalación solo puede escribir sus propios registros, y nada puede leerse de vuelta a través de la app. Una tarea nocturna de los mantenedores de EliteIntel los lee para publicar los recuentos combinados y los conjuntos comprobados. Como en cualquier petición por internet, Google ve la dirección IP de la conexión, regida por la [Política de privacidad de Google](https://policies.google.com/privacy). EliteIntel no la guarda.

- **Informes de soporte (Cloudflare y matrix.org)**: Se envían por una conexión cifrada a un relé alojado en Cloudflare, que publica el informe en una sala privada de matrix.org que solo pueden abrir los mantenedores de EliteIntel. El paquete se bloquea antes de salir de tu ordenador, y solo la clave de los mantenedores lo abre, así que ni Cloudflare ni matrix.org pueden leerlo. Tu descripción, dirección de correo, sistema operativo y versión no se bloquean y se guardan legibles en esa sala. Los mantenedores usan un informe solo para encontrar y arreglar el problema, y pueden ayudarse de un asistente de IA para leerlo.

- **FrameShift Command (app asociada opcional)**: Si usas [FrameShift Command](FrameShift-Elite-Intel) y activas su conexión con Elite Intel, las dos apps se comunican por una conexión dentro de tu propio ordenador (`127.0.0.1`). Nada de ella sale a internet. Elite Intel envía a FrameShift Command solo lo que necesita una petición de voz, como tu nave actual y el idioma del cliente del juego, y recibe la respuesta, como una lista de configuraciones guardadas, para mostrarla en tu overlay. Los servicios en línea propios de FrameShift Command se rigen por los ajustes y el consentimiento de FrameShift Command, no por esta política.

- **A ningún otro lugar**: Ningún dato se vende ni se comparte con terceros. El código fuente completo está disponible en [github.com/SudoKrondor/EliteIntel](https://github.com/SudoKrondor/EliteIntel).

## Derechos y opciones

- **Inspeccionar el código**: El código fuente completo está disponible en GitHub.
- **Modo completamente sin conexión**: Usa Parakeet, LM Studio y Supertonic. Salvo el recuento diario de instalaciones, en esta configuración no se transmite ningún dato. Un informe de soporte solo se envía si envías uno.
- **Configurar proveedores**: Selecciona qué LLM en la nube usar, si lo hay. Las claves API se gestionan en la base de datos local.
- **Eliminar tus datos**: Desactivar el uso compartido de conjuntos de masacre borra de Firebase los conjuntos de esta instalación. Las estadísticas de instalación no contienen datos personales. Para los datos en poder de Google, xAI, OpenAI o Anthropic, consulta sus respectivas políticas. Para que se borre un informe de soporte que enviaste, pídelo en Matrix o GitHub.

## Seguridad

Las claves API se almacenan cifradas en una base de datos local y se transmiten únicamente en los encabezados de las solicitudes. La app cumple con los Términos de servicio de Elite Dangerous. No lee la memoria del juego ni inyecta nada en él: su superposición HUD es una ventana aparte que se muestra encima del juego, no un enganche dentro de él. El código fuente abierto permite la revisión por parte de la comunidad.

## Cambios en esta política

Las actualizaciones de la política se indican en el repositorio de GitHub y pueden aparecer en la aplicación. Consulta [github.com/SudoKrondor/EliteIntel](https://github.com/SudoKrondor/EliteIntel) para ver los cambios.

## Preguntas

Abre un issue en GitHub o contacta a través de Matrix.

----
Comunidad 👉[**Matrix**](https://app.element.io/#/room/#krondor:matrix.org)👈
