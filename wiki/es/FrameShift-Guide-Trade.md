# FrameShift Command: comercio, alertas de mercado y misiones

[FrameShift Command](FrameShift-Command) encuentra dónde comprar y vender una mercancía, planifica rutas comerciales
de una sola mercancía, valora tu carga, vigila los mercados en busca del precio que quieres y sigue tus misiones
aceptadas.

---

## Mercancías

La página **Mercancías** tiene cuatro pestañas: **Comprar**, **Vender**, **Rutas comerciales** y **Mi carga**. La
barra de búsqueda de arriba es común a todas.

![Página Mercancías con resultados de una búsqueda de venta](images/fsc-guide-commodities-search.png)

### Busca un comprador o un vendedor

1. Abre la pestaña **Comprar** para saber dónde comprar, o **Vender** para saber dónde vender.
2. Elige la **Mercancía**. **Tipo de mercancías** reduce la lista a **Mercancías raras** o **Mercancías estándar**.
3. Revisa el **Sistema de referencia**. Sigue a tu sistema actual a medida que saltas, hasta que escribas uno tú. El
   botón de la lupa (**Usar el sistema actual del diario**) hace que vuelva a seguirte.
4. Ajusta **Radio de búsqueda** (de 25 a 500 LY), **Antigüedad máx. del mercado** (de 1 a 720 horas) y **Cantidad de
   carga** en toneladas. Solo aparecen los mercados con oferta o demanda suficiente para esa cantidad. En **Vender**
   también puedes ajustar **Demanda mínima**.
5. Al principio **Solo plataformas grandes** está activado y **Puertos planetarios** desactivado. Cámbialos según tu
   nave.
6. Haz clic en **Buscar mercados**.

Los resultados muestran la estación, el precio, la oferta o la demanda, la distancia, las plataformas de aterrizaje y
la **Antigüedad del mercado** (un punto verde significa menos de una hora, cian menos de un día, ámbar más). **Copiar
sistema** copia el nombre del sistema para el mapa galáctico. Las flechas pasan las páginas de filas. **Más
informes** trae del proveedor la siguiente página de informes.

Cuando estás atracado en el sistema de referencia, se incorpora el mercado de la propia estación, tal como lo
registró el juego. Una lectura tuya más reciente sustituye a un informe más antiguo de la comunidad.

### Planifica una ruta comercial

1. Abre **Rutas comerciales**, elige la mercancía y ajusta el radio y la **Cantidad de carga**.
2. Revisa **Presupuesto de compra Cr** (se rellena con tus créditos) y ajusta un **Margen bruto mínimo Cr**.
3. Haz clic en **Buscar rutas**. FrameShift Command busca vendedores, espera un par de segundos, busca compradores y
   los empareja allí donde tu nave puede aterrizar.
4. **Ordenar** la lista por margen, margen por tonelada, distancia, menos saltos o informes más recientes.
5. Haz clic en una ruta para cargarla en la tarjeta **Planificador de rutas comerciales**. **Añadir al planificador
   de rutas** la guarda (hasta 20), **Ver detalles del mercado** muestra los dos mercados y **Copiar sistemas** copia
   los dos nombres. **Rutas guardadas** enumera las que guardaste: haz clic en una para cargarla, o **Eliminar**.

FrameShift Command necesita tu espacio de carga, que lee del diario del juego: si dice que el espacio es desconocido,
carga la partida en esa nave mientras FrameShift Command está en marcha. Las distancias son en línea recta, y
**Saltos (mínimo)** es el menor número de saltos que permite tu alcance sin impulso, no una ruta trazada. El margen
bruto no incluye los costes de operación ni la bajada de precio cuando vendes mucho de una vez.

### Mi carga

**Mi carga** enumera lo que hay en tu bodega, con **Coste de adquisición**, **Ingresos de venta estimados** y
**Margen bruto**. **Buscar los mejores compradores** cambia a **Vender** y busca esa mercancía. La carga de misiones y
la carga robada están marcadas y no se pueden buscar así. El coste solo se muestra cuando FrameShift Command te vio
comprarla toda, así que la carga minada no tiene. Los ingresos se rellenan en cuanto una búsqueda en **Vender** ha
encontrado un comprador con demanda suficiente.

### La estación de atraque

Debajo de las pestañas, **Mercancías de la estación de atraque** muestra la estación en la que estás atracado y su
mercado. Elige allí una mercancía y haz clic en **Buscar compradores**, **Buscar el origen más barato** o **Buscar
ruta comercial** para buscarla. Si la estación todavía no tiene mercado, abre una vez la pantalla de mercancías de la
estación en el juego.

### De dónde salen los datos de mercado

Los precios de mercado vienen de dos servicios de la comunidad. Despliega el panel **Fuente del mercado,
consentimiento y ajustes sin conexión** debajo de los resultados para elegir:

| **Proveedor** | Qué hace |
|---|---|
| **Automático con alternativa** | Prueba Spansh y después EDData, usando solo los que hayas permitido. |
| **Spansh** o **EDData** | Usa solo ese servicio. |
| **Solo diario local (sin conexión)** | Muestra solo el mercado de la estación en la que estás atracado. |

- Spansh se activa en **Ajustes → Proveedores y privacidad → Spansh** con **Permitir búsquedas cercanas en Spansh**.
- EDData se activa aquí, en la página Mercancías, con **Permitir consultas a EDData (sistema y filtros)**. No está en
  Ajustes.
- Solo se envía la búsqueda en sí: sistema, mercancía, radio y filtros. Tu diario y tu nombre de comandante, no.
- **Actualizar** repite la búsqueda sin los resultados guardados.

Los informes de la comunidad están incompletos y pueden tener horas o días: revisa la **Antigüedad del mercado** y el
precio en el juego. Los mercados de los transportadores de flota no están incluidos. Puedes hacer una búsqueda cada
dos segundos. **Mi carga** y **Mercancías de la estación de atraque** funcionan sin ningún servicio en línea.

### El cuadro de preguntas

El panel **Búsqueda con IA / Asistente** tiene un cuadro de preguntas, como «¿Dónde puedo vender 120 t de platino a
menos de 100 LY?». Este cuadro no es IA. FrameShift Command extrae la mercancía, si es compra o venta, el alcance y
las toneladas, hace una búsqueda de mercado normal y enumera hasta tres estaciones. Sus respuestas solo están en
inglés.

**Preguntar a la IA configurada** es la parte de IA: envía tu pregunta a OpenAI. Solo funciona cuando has configurado
el asistente de OpenAI con tu propia clave en **Ajustes → Proveedores y privacidad** (consulta
[Ajustes, voz y privacidad](FrameShift-Guide-Settings)) y una búsqueda ha devuelto resultados.

---

## Alertas de mercado

Una alerta de mercado es una búsqueda de Mercancías guardada que FrameShift Command repite cada cierto tiempo y que te
avisa cuando un mercado llega a tu precio.

![Página Alertas de mercado con una alerta](images/fsc-guide-market-alerts.png)

### Crea una alerta

1. En **Mercancías**, prepara una búsqueda en **Comprar** o **Vender**: mercancía, sistema de referencia, radio,
   filtros y **Cantidad de carga**. En **Alertas de mercado**, **Crear desde la búsqueda de mercancías** te lleva
   allí.
2. Despliega **Fuente del mercado, consentimiento y ajustes sin conexión** y haz clic en **Guardar alerta de
   búsqueda**.
3. Abre **Alertas de mercado**. La alerta nueva está ahí, desactivada.
4. Ajusta **Precio Cr/t**. Una alerta de compra coincide con **Comprar a este precio o menos**, una de venta con
   **Vender a este precio o más**. El precio empieza en 0, así que ajústalo primero: una alerta de venta en 0 coincide
   con cualquier comprador.
5. Revisa **Mínimo oferta t** (compra) o **Mínimo demanda t** (venta). Empieza con tu cantidad de carga.
6. Elige un **Intervalo de comprobación**: 5, 15, 30 o 60 minutos.
7. Marca **Comprobaciones programadas** para activar la alerta. Desmárcala para detenerla.

Puedes cambiar el nombre de una alerta y tener hasta 30 por comandante. **Comprobar ahora** la ejecuta al momento,
**Abrir búsqueda** abre la búsqueda en Mercancías y **Eliminar** la borra. Cada alerta muestra cuándo se comprobó por
última vez y cuántos mercados coincidieron.

### Cómo se hacen las comprobaciones

Las comprobaciones solo se hacen mientras FrameShift Command está abierto: ciérralo y no se comprueba nada. Ejecuta
como mucho una alerta cada 30 segundos, así que con muchas alertas las comprobaciones pueden llegar más tarde que los
intervalos que elegiste. Una alerta usa las mismas fuentes de mercado que Mercancías, así que necesita Spansh o EDData
activados. Una alerta guardada con **Solo diario local (sin conexión)** nunca encuentra nada.

### La ventana emergente

Cuando cambia la lista de mercados que coinciden, aparece en FrameShift Command durante unos segundos una ventana
emergente **Nuevo informe de mercado**. Nombra la alerta, la estación y el sistema, y el precio notificado. **Ver
alertas guardadas** abre la página. Las ventanas emergentes aparecen mientras la alerta está activada. **Comprobar
ahora** actualiza la alerta sin ventana emergente.

Un informe puede llegar con retraso, así que una coincidencia no garantiza el precio actual. Compruébalo en el juego
antes de volar.

---

## Misiones

La página **Misiones** enumera las misiones que has aceptado, a partir del diario del juego. Las misiones que se
ofrecen en un tablón de misiones no están en el diario, así que no aparecen.

### Registro de misiones

- **Buscar misiones…** busca en todos los campos. **Destino** o **Tipo** agrupan la lista.
- **Incluir historial** añade las misiones completadas, fallidas y abandonadas.
- Cada misión muestra su facción, destino, recompensa, caducidad y estado. Una misión que ha pasado su plazo sigue
  **Activa** y se marca como **Caducada; esperando el estado del juego** hasta que el juego notifica cómo terminó.

### Planificador de destinos

Despliega **Planificador de destinos** para ordenar las paradas de tus misiones.

1. Cada destino de una misión activa tiene una casilla. Desmarca los que quieras dejar fuera.
2. Si la posición de un destino es desconocida, haz clic en **Resolver las coordenadas que faltan a través de EDSM**.
   Necesita **Permitir consultas de sistemas a EDSM** en **Ajustes → Proveedores y privacidad → EDSM**.
3. El planificador enumera las paradas en orden, con la distancia desde la anterior.

Ordena hasta 20 destinos por distancia en línea recta. No traza saltos ni comprueba combustible, permisos, espacio de
carga ni plazos: compruébalos en el juego.

---

## Con Elite Intel

Elite Intel puede abrir Mercancías, sus pestañas, Misiones y Alertas de mercado por voz: consulta
[Control por voz](FrameShift-Voice-Control). Cuando la ventana emergente de una alerta nombra una estación de otro
sistema, di *«Llévame allí»* y Vega traza la ruta: consulta
[Llévame allí, tras una alerta de mercado](FrameShift-Saved-Places#llévame-allí-tras-una-alerta-de-mercado).
