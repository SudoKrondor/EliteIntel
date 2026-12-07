# Política de privacidad de Elite Intel HUD

Esta política cubre **Elite Intel HUD**, la app de Android que muestra el HUD de Elite Intel en un teléfono o una
tableta. La aplicación de escritorio tiene [su propia política](Privacy).

*Última actualización: 6 de diciembre de 2026*

## En resumen

La app no envía nada ni a nosotros ni a nadie. Solo habla con Elite Intel en tu propio PC, en tu propia red. Le
cuenta a tu PC algunos datos sobre el teléfono y su conexión, para que el informe de soporte de Elite Intel pueda
explicar por qué un teléfono no se conectó. Ese informe solo sale de tu PC si nos lo envías.

## Con qué habla la app

Solo con el PC con el que la vinculaste, por tu red local, cifrado con TLS. Compara el certificado del PC con el que
vio al vincularse, así que no habla con ningún otro ordenador. No tiene cuenta, ni servicio de analíticas o
publicidad, ni informes de errores, y no usa ningún servicio de internet.

Para volver a encontrar tu PC cuando cambia su dirección, pregunta a la red local por el PC de Elite Intel según su
certificado (mDNS). Esa pregunta nunca sale de tu red.

## Qué guarda la app en el teléfono

- **La vinculación**: las direcciones de red de tu PC, su puerto, su nombre y la huella de su certificado, y el
  token que el PC dio a este teléfono.
- **Cómo se veía el PC la última vez**: el idioma de Elite Intel y los colores del overlay, para que la app se vea
  bien antes de que responda el PC.
- **Tu ajuste de brillo.**

Todo esto queda en el almacenamiento privado de la app en el teléfono. Se excluye de las copias de seguridad del
teléfono y de la transferencia a otro dispositivo. **Olvidar este PC** en el menú de la app borra la vinculación,
el idioma y los colores; desinstalar la app lo borra todo.

## Qué recibe el PC

Al vincularse, el teléfono le dice a tu PC el nombre que tiene en sus propios ajustes, o su modelo si no tiene ninguno (por ejemplo «Pixel 7»), para que distingas tus teléfonos en
la lista de Elite Intel. Elite Intel guarda ese nombre, un hash del token del teléfono y cuándo se vinculó y se conectó por
última vez, solo en tu PC. **Olvidar** en la sección App móvil de Elite Intel los borra.

Cada vez que se conecta, el teléfono también le dice a tu PC su modelo, su versión de Android y nivel de API, el
tamaño de su pantalla, cómo dibuja el HUD, en qué tipo de red está (Wi-Fi, datos móviles, VPN), si tiene el permiso
de red local, qué dirección del PC respondió y cómo la encontró, y cuántos intentos de conexión fallaron desde el
último que funcionó, y por qué. Elite Intel guarda los más recientes de cada teléfono, en tu PC, y los incluye en su
informe de soporte, con el teléfono numerado en lugar de nombrado. El informe solo sale de tu PC cuando nos lo
envías (**Send Report** en Elite Intel); solo lo usamos para arreglar lo que falló, y después lo borramos. **Olvidar** también los borra.

<a id="delete"></a>
## Borrar tus datos

- **En el teléfono:** **Olvidar este PC** en el menú de la app borra la vinculación, el idioma y los colores. Desinstalar la app borra todo lo que guardaba.
- **En tu PC:** **Olvidar**, junto al teléfono en la sección App móvil de Elite Intel, borra todo lo que el PC guardaba sobre él: su nombre, el hash de su token, cuándo se vinculó y se conectó por última vez, y sus datos de diagnóstico.
- **Un informe de soporte que nos enviaste:** lo guardamos solo hasta que se resuelve el problema que informa, y luego lo borramos junto con los mensajes sobre él. Para que se borre antes, pídelo en el [chat de Matrix](https://app.element.io/#/room/#krondor:matrix.org) o abre una incidencia en [GitHub](https://github.com/SudoKrondor/EliteIntel/issues), con el día en que lo enviaste. No guardamos nada más sobre ti.

## Permisos

- **Cámara**: solo para leer el código QR de vinculación. La imagen se lee en el teléfono y nunca se guarda ni se
  envía.
- **Red local** (Android 17 y posterior), **acceso a la red** y **estado de la red**: para llegar a tu PC en tu
  propia red y avisarte cuando el teléfono no está en Wi-Fi.

## Menores

La app no nos envía nada de nadie, menores incluidos. Solo nos llega un informe de soporte que tú decidas enviar.

## Cambios en esta política

Los cambios se indican aquí con una nueva fecha, y en el repositorio de GitHub:
[github.com/SudoKrondor/EliteIntel](https://github.com/SudoKrondor/EliteIntel).

## Preguntas

Abre una incidencia en GitHub, o pregunta en el [chat de Matrix](https://app.element.io/#/room/#krondor:matrix.org).
