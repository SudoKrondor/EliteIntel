# App de HUD para el teléfono

**Elite Intel HUD** muestra las tarjetas del overlay del HUD en tu teléfono o tableta, para que la pantalla del
juego quede limpia. Ponlo junto a tu monitor y se convierte en una pantalla de cabina: tu misión, tu ruta y tus
marcadores, y lo que tú y Vega acabáis de decir, en directo.

![El HUD en el teléfono con una tarjeta de misión de masacre](images/mobile-hud-cockpit.png)

Es **una pantalla con un botón**: el botón de voz, que duerme y despierta a Vega, o sirve para pulsar y hablar.
Nunca envía órdenes ni controla tu PC o el juego. Solo habla con Elite Intel en tu propio PC, por tu red doméstica,
cifrado.

## Qué necesitas

- Elite Intel 2.0 o posterior en tu PC con Windows o Linux.
- Un teléfono o tableta Android, Android 9 o posterior, en la misma red que el PC.
- La app **Elite Intel HUD** de Google Play. Está en pruebas: mira **Conseguir la app** más abajo.

## Conseguir la app

Elite Intel HUD todavía no es una simple descarga de la tienda. Google Play obliga a toda app nueva de un
desarrollador nuevo a pasar antes por una prueba cerrada: al menos 12 testers deben tenerla instalada 14 días
seguidos antes de que Google acepte siquiera revisarla para la tienda pública. Hasta entonces la app solo aparece
para los testers, y se entra por el grupo de testers, [elite-intel-mobile-testers](https://groups.google.com/g/elite-intel-mobile-testers). Cualquiera puede
unirse, y cada tester acerca el lanzamiento público.

1. Desde el teléfono o el PC, únete al grupo de Google [Elite Intel mobile testers](https://groups.google.com/g/elite-intel-mobile-testers) con la cuenta de
   Google que usa tu teléfono en Google Play.
2. En el grupo, abre la publicación sobre la prueba y sigue su enlace para hacerte tester.
3. Instala **Elite Intel HUD** desde Google Play en el teléfono. Puede tardar unos minutos en aparecer después
   de unirte.

Si Google Play dice que la app **no está disponible**, o aún no te has unido al grupo, o el teléfono usa otra
cuenta de Google distinta de la que se unió. ¿Atascado? Pregunta en el [chat de Matrix](https://app.element.io/#/room/#krondor:matrix.org).

## Vincular

1. En el PC, abre la [pestaña Vega](UI-Vega-Tab) y luego **AJUSTES DE OVERLAY**. El overlay puede seguir apagado.
2. En **APP MÓVIL**, activa **Mostrar el HUD en mi teléfono**. En Windows, el firewall pregunta si Elite Intel
   puede aceptar conexiones de tu red: elige **Permitir**, o tu teléfono no podrá conectarse.
3. Pulsa **Vincular un teléfono**. Aparece un código QR.
4. Abre la app en el teléfono y apúntala al código. La cámara del propio teléfono también sirve.

A partir de ahí, el teléfono se conecta solo cada vez que Elite Intel está abierto con la opción activada. Se
pueden vincular varios teléfonos y tabletas, y cada uno se puede olvidar por separado con **Olvidar** en la misma
sección.

## Uso

- **Desliza** entre tarjetas. La tarjeta activa, la que mostraría el overlay, tiene una baliza **EN VIVO** que
  late, y en cualquier otra tarjeta late el borde de la pantalla que apunta hacia ella.
- **Toca dos veces** en cualquier sitio para volver a la tarjeta activa. Si no tocas el teléfono en 20 segundos,
  vuelve solo.
- **Mantén pulsado** en cualquier sitio para abrir el menú: volver a vincular, olvidar este PC, brillo y acerca de.
- Cuando el juego no está abierto, el teléfono muestra **EN ESPERA**.
- Gira el teléfono en horizontal para ver las tarjetas y la conversación lado a lado.

![El HUD en el teléfono en horizontal](images/mobile-hud-landscape.png)

La app habla el idioma de Elite Intel, no el del teléfono, y usa los colores del overlay. Cambia cualquiera de los
dos en el PC y el teléfono lo sigue.

## El botón de voz

Entre las tarjetas y la conversación (encima de la conversación con el teléfono en horizontal) hay un botón para
Vega. Lo que hace depende de tu ajuste en el PC:

- **Con manos libres:** toca **DORMIR** para dormir a Vega, y **DESPERTAR** para despertar a Vega, como con el
  botón de la [pestaña Vega](UI-Vega-Tab) o diciendo «a dormir». Vega responde en voz alta, y el botón muestra
  **ESCUCHANDO** o **EN PAUSA**.
- **Con pulsar para hablar:** mantén **HABLAR** mientras hablas, y suéltalo al terminar, como tu propio botón de
  pulsar para hablar. Hablas al micrófono de tu PC como siempre: el teléfono nunca escucha.

Si el teléfono pierde el Wi-Fi mientras mantienes **HABLAR**, Elite Intel cierra el micrófono por sí solo en unos
segundos. El botón necesita una versión de Elite Intel 2.0 del 9 de diciembre de 2026 o posterior; con una anterior
no aparece.

## Cuando no puede conectarse

La pantalla «Sin señal» dice por qué, con palabras claras: el teléfono no está en Wi-Fi, está en otra red que el
PC, Elite Intel no está abierto o la opción está apagada, o algo en el PC bloquea la conexión. Sigue intentándolo
solo; toca para intentarlo ya.

![La pantalla «Sin señal» con el motivo](images/mobile-hud-signal-lost.png)

- Un corte breve deja las tarjetas en pantalla, atenuadas bajo **RECONECTANDO**, hasta que vuelve el enlace.
- Si cambia la dirección del PC, por ejemplo tras reiniciar el router, el teléfono lo vuelve a encontrar solo.
- **Windows:** si la red está marcada como **Pública**, la sección App móvil lo dice. El firewall de Windows suele
  bloquear ahí los teléfonos. En Configuración de Windows, Red e Internet, abre esa red y elige **Red privada**.
- Si el PC se reinstaló o se cambió, vuelve a vincular desde el menú.

## Privacidad

La app no nos envía nada; le cuenta a tu PC algunos datos para el informe de soporte de Elite Intel. Los detalles están en su [política de privacidad](Mobile-HUD-Privacy).

Elite Intel HUD no tiene relación con Frontier Developments plc ni está respaldada por ella. Elite Dangerous es una
marca de Frontier Developments plc.
