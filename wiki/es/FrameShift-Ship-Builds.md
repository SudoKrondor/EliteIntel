# FrameShift Command: configuraciones de nave

Planificas una nave en **Naves y configuraciones** de [FrameShift Command](FrameShift-Command) y la guardas. Después
necesitas las piezas. Vega pregunta a FrameShift Command qué falta todavía, encuentra dónde comprarlo, traza la ruta
y mantiene una lista de compra en el overlay, tachando piezas a medida que las compras.

![FrameShift Command, Naves y configuraciones, Configuraciones guardadas](images/fsc-ship-builds.png)

---

## Elegir una configuración

| Di | Qué pasa |
|---|---|
| *«Muestra mis configuraciones de nave»* | Tus configuraciones guardadas en el overlay, numeradas. Las hechas a partir de la nave que pilotas van primero. |
| *«Piezas para la configuración 2»*, *«compra piezas para la configuración 2»* | Busca tiendas para la configuración 2. |
| *«Piezas para esta nave»*, *«busca piezas para esta nave en FrameShift»* | Busca tiendas para la configuración que hiciste a partir de la nave que pilotas. Si hay varias para este casco, van a la tarjeta numerada para que elijas. |
| *«Siguiente página»*, *«página anterior»* | Pasa la página de la tarjeta. |
| *«Cierra la lista de configuraciones»* | Guarda la tarjeta. Los números siguen funcionando. |

Las configuraciones se eligen por número, no por nombre. Tener dos para un mismo casco es normal («Anaconda minería
de núcleo», «Anaconda minería láser»), y un número nunca se entiende mal.

![Configuraciones de nave en el overlay](images/ei-overlay-ship-builds.png)

Solo cuentan las configuraciones que has **guardado**. Un borrador sin guardar en el Planificador de
configuraciones no se toca.

---

## Lo que calcula Vega

FrameShift Command compara la configuración con la nave a partir de la que se hizo, o con la nave que pilotas, y
clasifica cada pieza en uno de tres grupos:

- **Por comprar:** no está instalada ni almacenada.
- **Almacenada:** ya la tienes. Vega te lo dice, y no te manda a comprarla.
- **Solo ingeniería:** instalada, pero aún sin la ingeniería que pide la configuración. Consulta
  [Ingeniería](FrameShift-Engineering).

Después Vega encuentra las tiendas para la nave que pilotas ahora: su plataforma de aterrizaje y su alcance de
salto. No tienes que pilotar la nave para la que son las piezas. Compra y almacena un módulo donde se vende, y luego
transfiérelo a tu nave o a tu portanaves.

Planifica hasta tres paradas, en este orden:

1. **¿Has jurado lealtad a un poder?** El Stronghold Carrier más cercano de ese poder, si está a seis saltos o menos.
2. **¿Rango Élite en alguna categoría?** Jameson Memorial en Shinrarta Dezhra, si está a seis saltos o menos.
3. **Después**, las estaciones con más piezas de las que quedan, a menos de 500 años luz, primero las más
   cercanas. Solo cuentan las estaciones con datos de equipamiento de los últimos siete días.

---

## Lo que oyes y ves

Un resumen: cuántas piezas, cuánto cuestan en total (y tu saldo, si no llega), la primera parada y cuántas piezas
tiene, cuántas paradas más, y lo que no vende ninguna parada. Después las piezas que ya están almacenadas, los
módulos que solo necesitan ingeniería, y que primero necesitas el casco si no tienes ninguno.

Vega traza la ruta a la primera parada y fija allí un recordatorio para el equipamiento.

La lista de compra va al overlay: cada parada, las piezas que comprar allí, y después las piezas que no vende
ninguna parada. Se muestra mientras vas hacia una parada, o estás en el sistema de una parada, así que no tapa tus
otras tarjetas el resto del tiempo.

![Lista de compra en el overlay](images/ei-overlay-build-parts.png)

**Compra una pieza y sale de la lista**, tanto si la instalas como si la almacenas, aunque la tarjeta esté oculta.
No hay que decir nada.

Para ver lo que queda, vuelve a pedir las piezas de la configuración: eso también crea una lista nueva. *«Vacía la
lista de compra»* la descarta.

Después, aplícale ingeniería: *«modifica la configuración 2»*. Consulta [Ingeniería](FrameShift-Engineering).

---

## Módulos Guardian y de Powerplay

- Los módulos **Guardian** hay que desbloquearlos antes, en un Intermediario de Tecnología Guardian. Una vez
  desbloqueados, se venden en los Stronghold Carriers, en Jameson Memorial y en las estaciones con intermediario
  Guardian. Elite Intel no puede saber si desbloqueaste uno, así que Vega te lo recuerda.
- Los módulos de **Powerplay** solo se venden en los Stronghold Carriers de ese poder, a comandantes que le han
  jurado lealtad y tienen méritos suficientes. Vega dice que la compra depende de tu rango de Powerplay.

---

## Cuando no funciona

| Oyes | Qué hacer |
|---|---|
| FrameShift sigue a un comandante distinto del que está en el juego | Carga el mismo comandante en las dos apps. |
| No hay configuraciones de nave guardadas en FrameShift | Crea una en **Naves y configuraciones** y guárdala. |
| FrameShift no tiene ninguna configuración para esta nave | FrameShift Command abre su Planificador de configuraciones, listo para empezar una. |
| FrameShift aún no tiene registrado el equipamiento de esta nave | Sube a la nave, o abre su equipamiento, para que el diario lo registre. |
| FrameShift no puede leer esa configuración | Ábrela en **Naves y configuraciones**: algo en ella ya no encaja con el catálogo. |
| FrameShift aún no ha cargado el diario | Espera a que FrameShift Command termine de leer tus diarios. |
| FrameShift está mostrando datos simulados | FrameShift Command está en su repetición simulada. Vuelve a conectar allí tu carpeta de diarios. |
| No queda nada que comprar | Tienes todas las piezas. Vega te sigue diciendo qué está almacenado y qué necesita ingeniería. |
| Aún no tiene este casco | Compra primero la nave en un astillero. Las piezas pueden esperar almacenadas. |
| FrameShift no ha respondido, o no está conectado | Consulta [Con Elite Intel](FrameShift-Elite-Intel#cuando-no-funciona). |
