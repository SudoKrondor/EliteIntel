# FrameShift Command: ingeniería

[FrameShift Command](FrameShift-Command) conoce los planos, los ingenieros, dónde trabajan, cuáles tienes
desbloqueados y los materiales que tienes. Pregunta por voz, y Vega lo convierte en un viaje: qué ingeniero
primero, qué fabricar allí y qué materiales te faltan todavía.

---

## Modificar una configuración guardada

El paso siguiente a [comprar las piezas](FrameShift-Ship-Builds): tu configuración pide una ingeniería que tus
módulos aún no tienen.

| Di | Qué pasa |
|---|---|
| *«Modifica la configuración 2»*, *«ingenieros para la configuración 2»* | El plan de ingeniería de la configuración 2 de tu [lista de configuraciones](FrameShift-Ship-Builds#elegir-una-configuración). |
| *«¿Qué ingeniería le falta a esta nave?»*, *«modifica esta nave con FrameShift»* | El plan para la configuración hecha a partir de la nave que pilotas. Si hay varias para este casco, van a la tarjeta numerada para que elijas. |
| *«Busca un comerciante para mis materiales de ingeniería»* | Traza la ruta al comerciante de materiales más cercano para los intercambios que sugiere el plan. |
| *«Borra el plan de ingeniería»* | Descarta el plan. |

FrameShift Command abre su **Planificador de ingeniería** mientras responde. Solo lee: no fija ningún plano ni
cambia nada.

### Lo que calcula FrameShift Command

Compara la configuración con la nave a partir de la que se hizo, o con la nave que pilotas. Un módulo queda fuera
cuando el mismo módulo en esa ranura ya tiene el plano, en ese grado o superior, con el efecto experimental si la
configuración pide uno. Para cada módulo que queda, elige el ingeniero: uno que ofrezca ese módulo en ese grado,
primero los que tienes desbloqueados y luego el más cercano.

### Lo que oyes y ves

Vega dice cuántos módulos necesitan trabajo, en cuántos ingenieros, y la primera parada: el ingeniero desbloqueado
más cercano que tiene trabajo para ti, con cuántos módulos allí. Después, cuando corresponde:

- que hay ingenieros que el plan necesita y siguen bloqueados, y que **Ingeniería → Árbol de desbloqueo** en
  FrameShift Command muestra cómo desbloquearlos (*«abre el árbol de desbloqueo en FrameShift»*);
- un módulo que ningún ingeniero puede llevar al grado que pide la configuración;
- cuántos materiales te faltan, y cuántos de ellos cubre un intercambio.

Traza la ruta a la primera parada y fija allí un recordatorio con los planos y grados que fabricar.

El plan va al overlay como **INGENIERÍA**: un encabezado por ingeniero con su sistema, los módulos que fabricar
allí con plano y grado, y después los módulos que ningún ingeniero puede hacer, los materiales que te faltan con
cuántos tienes, y los intercambios. Igual que la lista de compra, se muestra mientras vas hacia uno de sus
ingenieros, o estás en ese sistema, así que no tapa tus otras tarjetas el resto del tiempo.

![Plan de ingeniería en el overlay](images/ei-overlay-build-engineering.png)

**Fabrica un módulo hasta su grado y sale del plan.** No hay que decir nada.

### Si te faltan materiales

FrameShift Command sugiere intercambios con materiales que te sobran y que el plan no necesita, como mucho uno por
cada material que te falta. Di *«busca un comerciante para mis materiales de ingeniería»*, y Vega traza la ruta al
comerciante de materiales más cercano del tipo adecuado (en bruto, fabricados o codificados), con los intercambios
en el recordatorio de llegada.

---

## Buscar un ingeniero para un módulo

- *«¿Quién puede modificar mi motor de distorsión a grado 5?»*
- *«Ingeniero más cercano para mis escudos.»*
- *«Busca un ingeniero para mis propulsores.»*
- *«¿Qué ingenieros trabajan los distribuidores de energía?»*

Vega sabe a qué módulo te refieres por lo que tiene instalado tu nave. Valen los nombres cortos: FSD, AFMU, SCB,
HRP, MRP, DSS. *«Escudos»* es el generador de escudos, no el banco de células de escudo. Si no nombras un grado,
obtienes todos los ingenieros que lo trabajan.

FrameShift Command responde con los ingenieros que lo ofrecen, primero los que tienes desbloqueados y luego los más
cercanos, hasta doce. Vega dice cuántos hay y cuál desbloqueado está más cerca, y los pone en el overlay como
**INGENIEROS**, numerados: cada uno con el grado que ofrece, su sistema y distancia, y **BLOQUEADO** en los que aún
no has desbloqueado.

| Di | Qué pasa |
|---|---|
| *«Navegar al ingeniero 2»*, o *«navega al número 2»* | Traza la ruta y fija un recordatorio en la base del ingeniero, con el módulo y el grado. |
| *«Siguiente página»*, *«página anterior»* | Pasa la página de la tarjeta. |
| *«Cierra la lista de ingenieros»* | Guarda la tarjeta. Los números siguen funcionando. |

Si solo un ingeniero puede hacerlo, Vega traza la ruta enseguida. Si el ingeniero está bloqueado, lo dice al trazar.

Para un módulo que no tienes instalado, búscalo en la página **Ingeniería** de FrameShift Command.

---

## Cuando no funciona

| Oyes | Qué hacer |
|---|---|
| No queda nada que modificar | Todos los módulos tienen la ingeniería que pide la configuración. |
| Ningún ingeniero ofrece el módulo en ese grado | Pide un grado menor, o revisa el plano en FrameShift Command. |
| Ningún ingeniero trabaja el módulo | Ese módulo no admite ingeniería. |
| No hay ningún [módulo] instalado en esta nave | Nombra un módulo que tengas instalado. |
| Aún no conozco los módulos de esta nave | Abre el equipamiento, o vuelve a cargar el juego, para que el diario registre lo que lleva instalado. |
| FrameShift sigue a un comandante distinto del que está en el juego | Carga el mismo comandante en las dos apps. |
| FrameShift no ha respondido, o no está conectado | Consulta [Con Elite Intel](FrameShift-Elite-Intel#cuando-no-funciona). |

Los efectos experimentales se nombran en inglés, sea cual sea tu idioma: todavía no tienen traducción.
