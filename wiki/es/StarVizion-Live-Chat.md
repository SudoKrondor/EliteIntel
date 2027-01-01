# StarVizion: chat y alertas

Muestra tu chat de YouTube y de Twitch con tu propio estilo, y deja que un nuevo seguidor, una raid o un Super Chat
active algo. Puedes construirlo y probarlo todo **sin estar en directo**.

![Un Vizlet de chat con un Super Chat encima](images/sv-chat-super-chat.png "narrow")

---

## La forma más rápida

1. En **EDITOR**, pulsa **+ New Vizlet from template** (nuevo Vizlet desde plantilla) y elige **YouTube Chat**,
   **Twitch Chat**, **Streaming Chat** o **Super Chat on Top**.
2. A la izquierda, en **PLUGINS**, haz clic en el icono de YouTube, Twitch o Streaming.
3. En **TRY WITHOUT A STREAM** (probar sin directo), pulsa **Try chat line** (probar línea de chat) unas cuantas veces.
   En tu Vizlet aparecen líneas inventadas. No se envía nada a ningún sitio.
4. Cambia la fuente, el tamaño y los colores en el nodo **Chat Text**.

![TRY WITHOUT A STREAM debajo del icono de YouTube](images/sv-try-without-stream.png)

**Type your own** (escribe el tuyo) envía exactamente lo que escribas, por ejemplo un mensaje muy largo para ver cómo se
parte en líneas.

Cuando quede bien, conéctalo a tu directo.

---

## YouTube

YouTube pide una **clave de API** (API key), una especie de contraseña que permite a un programa leer datos públicos. Es
gratis.

### Conseguir una clave

1. Abre la [consola de Google Cloud](https://console.cloud.google.com/) e inicia sesión.
2. Crea un **proyecto nuevo**. Vale cualquier nombre.
3. Ve a **APIs y servicios → Biblioteca** (APIs & Services → Library), busca **YouTube Data API v3** y pulsa
   **Habilitar** (Enable).
4. Ve a **APIs y servicios → Credenciales** (Credentials) y elige **Crear credenciales → Clave de API** (Create
   credentials → API key).
5. Copia la clave. Te aconsejamos restringirla a **YouTube Data API v3** en ese mismo sitio.

**Nunca muestres la clave en el directo, y nunca se la des a nadie.** StarVizion la muestra como puntos y la guarda solo
en tu ordenador.

### Conectar

1. Inicia tu emisión en directo en YouTube. Tiene que ser pública u oculta (con enlace), con el chat en directo activado.
2. Haz clic en el icono de YouTube en StarVizion y abre **Go live** (en directo).
3. Pega la **API key** y la **Stream address or video id** (dirección de la emisión o id del vídeo), que encuentras en
   YouTube o en YouTube Studio.
4. Pulsa **Connect** (conectar). El punto del icono se pone verde.

![Go live para YouTube](images/sv-youtube-go-live.png)

StarVizion recuerda la clave. La dirección es nueva en cada directo.

Google da a cada clave una asignación diaria, llamada cuota. StarVizion solo la gasta mientras está conectado.

---

## Twitch

No hay clave, ni nada que rellenar.

1. Haz clic en el icono de Twitch y abre **Go live**.
2. Pulsa **Connect**. La primera vez, Twitch se abre en tu navegador y muestra un código. Comprueba que StarVizion
   muestra el mismo y autorízalo.
3. StarVizion dice **Signed in as** (sesión iniciada como) y tu nombre. A partir de ahora, **Connect** conecta
   directamente.

![Inicio de sesión en Twitch](images/sv-twitch-sign-in.png)

StarVizion solo puede **leer**. No puede escribir en tu chat ni cambiar tu canal, y solo lee tu propio canal. **Sign out**
(cerrar sesión) lo termina, y se lo comunica a Twitch.

---

## Los dos a la vez

El icono **Streaming** mezcla los dos chats en uno, en el orden en que llegaron las líneas. Cada línea dice de dónde
viene: `YT` o `TW`. Conecta antes YouTube y Twitch con sus propios iconos. Solo se mezclan las líneas de chat; los Super
Chats, los cheers, los seguidores y las raids se quedan en su propia plataforma.

---

## Lo que puedes usar

Arrastra el icono al grafo. Su nodo tiene todos los elementos y muestra su valor en vivo.

| Plataforma | Grupos |
|---|---|
| **YouTube** | Chat, Super Chat, Membership (membresía), Connection (conexión) |
| **Twitch** | Chat, Cheer, Subscription (suscripción), Follow (nuevo seguidor), Raid, Connection (conexión) |
| **Streaming** | Chat |

![El nodo de Twitch con sus grupos](images/sv-plugin-node.png)

- **History** (historial) es tu chat como un solo texto. Ajusta cuántas líneas, hasta 50.
- **Author** (autor), **Message** (mensaje), **Amount** (importe), **Bits**, **Viewers** (espectadores) y demás son los
  datos sueltos.
- **Showing** (mostrándose) está activado unos segundos después de que ocurra algo. Es lo que usas para las alertas.
  Ajusta cuánto dura, de 1 a 600 segundos.
- **In Synapse** (en la Synapse), junto a un elemento, permite que lo usen los textos y las fórmulas de una Synapse.

Los Super Chats, las membresías, los cheers, las suscripciones, los seguidores y las raids **se turnan**. Si llegan tres
juntos, cada uno tiene su tiempo completo.

---

## Crear una alerta

Un texto que aparece cuando alguien te sigue en Twitch, con un sonido:

1. Crea un Vizlet. Pulsa **+ Engram** y elige la forma **Text canvas** (lienzo de texto). Pulsa **+ Synapse**, acopla el
   texto a ella y arrastra la pieza de la Synapse al Vizlet.
2. Arrastra el icono de Twitch al grafo. Abre **FOLLOW** y activa **In Synapse** junto a **Author**.
3. Arrastra la pieza del plugin, arriba a la derecha de su nodo, hasta **drop here to attach** (suelta aquí para acoplar)
   en la Synapse.
4. En la Synapse, en la casilla de **Canvas** (lienzo), escribe:

   ```text
   TwitchFollowAuthor + " is on board!"
   ```

5. En el nodo de Twitch, arrastra la pieza pequeña del final de **Showing**, en **FOLLOW**, hasta **WHEN PRESSED** (al
   pulsar). **Appear** (aparecer) se activa solo: el texto está ahí únicamente mientras se muestra el nuevo seguidor.
6. Pulsa **+ Engram**, elige **Audio**, escoge tu sonido y acóplalo a la misma Synapse.
7. Haz clic en el icono de Twitch a la izquierda y pulsa **Try raid** (probar seguidor).

![Una alerta: el Showing del nuevo seguidor en WHEN PRESSED, con un texto y un sonido](images/sv-alert-graph.png)

**Hazla tuya:** pon una [Kinesis](StarVizion-Motion-Effects#transiciones) en la Synapse, y dales un número a **Slide in**
(entrar deslizándose) y **Typewriter** (máquina de escribir).

**Solo para Super Chats grandes:** debajo de **Showing**, en el grupo **SUPER CHAT**, hay siete cuadraditos con los
colores de YouTube. Desactiva los que no deban activarla.

---

## Conviene saber

- StarVizion solo se conecta cuando pulsas **Connect**, nunca por sí solo.
- Lo que ocurre mientras la conexión está caída no se vuelve a enviar.
- En Twitch no se leen los mensajes eliminados, los puntos del canal, los trenes del hype ni las encuestas.
- El chat no se lee en voz alta.
- Para mostrar un Vizlet solo mientras estás en directo, usa
  [When to show](StarVizion-On-Screen#la-ventana-del-vizlet) (cuándo mostrar).
