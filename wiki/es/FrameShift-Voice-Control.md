# FrameShift Command: control por voz

Con [FrameShift Command conectado](FrameShift-Elite-Intel), puedes abrir sus páginas sin soltar el mando, y encender
y apagar su HUD táctico.

---

## Abrir una página o una pestaña

Nombra la página y di FrameShift, para que Vega sepa a qué app te refieres:

- *«Abre materiales en FrameShift.»*
- *«Muestra la pestaña fabricados en FrameShift.»*
- *«Cambia FrameShift al planificador de ingeniería.»*
- *«Abre el buscador de HGE en FrameShift.»*

FrameShift Command va a esa página, y Vega dice cuál abrió. Nombra una pestaña y se abre en esa pestaña. Nombra solo
la página y se abre en la última pestaña en la que estuvo.

![FrameShift Command, Materiales, Fabricados](images/fsc-materials-tab.png)

Las páginas que puedes abrir:

| Página | Pestañas que puedes nombrar |
|---|---|
| Panel | |
| Búsqueda de sistemas | |
| Buscador de HGE | |
| Misiones | |
| Materiales | En bruto, Fabricados, Codificados, Planificador de intercambios |
| Mercancías | Comprar, Vender, Rutas comerciales, Mi carga |
| Ingeniería | Resumen, Planificador de ingeniería, Árbol de desbloqueo, Planos fijados |
| Naves y configuraciones | Mi flota, Módulos almacenados, Planificador de configuraciones, Configuraciones guardadas |
| Minería | |
| Operaciones de combate | |
| Planificador de rutas | |
| Exploración | Resumen, Ruta activa, Sistema y cuerpos, Exobiología |
| Powerplay | |
| Transportador de flota | Resumen, Servicios, Historial de saltos |
| Búsqueda con IA | |
| Alertas del mercado | |
| Mapa galáctico | |
| Ajustes | HUD táctico |

Llama a una página por el nombre con que la muestra FrameShift Command, en su propio idioma. FrameShift Command
le pasa sus páginas a Elite Intel cada vez que se conecta, y otra vez cuando cambias su idioma, así que una página
añadida en una versión nueva de FrameShift Command se puede abrir sin actualizar Elite Intel.

---

## Encender o apagar el HUD táctico

FrameShift Command tiene su propio overlay dentro del juego, el [HUD táctico](FrameShift-Guide-Tactical-HUD).
Puedes apagarlo, o traerlo de vuelta:

- *«Apaga el HUD de FrameShift.»* / *«Oculta el HUD táctico.»* / *«Quita el HUD de FrameShift.»*
- *«Enciende el HUD de FrameShift.»* / *«Muestra el HUD táctico.»* / *«Vuelve a mostrar el HUD de FrameShift.»*

Es lo mismo que el interruptor **Activar HUD táctico** de la página HUD táctico de FrameShift Command, y ese
interruptor sigue lo que dijiste. Es el HUD entero: qué tarjetas muestra, y dónde, lo configuras en FrameShift
Command. El [overlay HUD](UI-HUD-Overlay) propio de Elite Intel es aparte, y *«muestra el overlay»* y *«cierra el
overlay»* siguen funcionando solo con él.

| Oyes | Qué significa |
|---|---|
| HUD de FrameShift encendido | Está encendido, y dibujándose. |
| HUD de FrameShift encendido. Aparecerá cuando esta pantalla lo permita | Está encendido, pero se oculta en esta pantalla, por ejemplo el mapa galáctico. Vuelve cuando sales de ella. |
| La ocultación de emergencia aún lo mantiene fuera de pantalla | Encender el HUD también quita la ocultación de emergencia de FrameShift Command, pero esta vez no pudo. Pulsa **Reanudar cuando sea posible** en **Visibilidad**, en los ajustes de su HUD táctico. |
| El HUD de FrameShift aún no está listo | FrameShift Command aún se está iniciando. Inténtalo de nuevo en un momento. |

![HUD táctico de FrameShift Command](images/fsc-tactical-hud.png)

---

## Cuando no funciona

| Oyes | Qué hacer |
|---|---|
| FrameShift no está conectado | Inicia FrameShift Command y revisa **Ajustes → Integraciones → Elite Intel**. |
| FrameShift no ha respondido | FrameShift Command está ocupado o bloqueado. Inténtalo de nuevo. Reinícialo si sigue pasando. |
| FrameShift no tiene esa página | La página o la pestaña no está en tu versión de FrameShift Command. Mira en la tabla de arriba, o en la app. |
| FrameShift no pudo abrir [la página] | FrameShift Command se negó. Dice por qué en su propia pantalla. |

Para que Vega diga las alertas de FrameShift Command, consulta
[Una voz para las dos apps](FrameShift-Elite-Intel#una-voz-para-las-dos-apps).
