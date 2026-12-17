# FrameShift Command: búsqueda de sistemas, buscador de HGE y mapa galáctico

Estas tres páginas están en **Inteligencia galáctica** y **Utilidades** del menú de
[FrameShift Command](FrameShift-Command). **Búsqueda de sistemas** encuentra sistemas, estaciones, servicios y
vendedores de módulos alrededor del sistema que elijas. **Buscador de HGE** muestra las emisiones de alto grado de tu
sistema actual y predice dónde buscar un material concreto. **Mapa galáctico** es una lista de los sistemas que has
visitado.

---

## Consultas en línea

Las dos páginas de búsqueda usan datos de la comunidad. Cada servicio tiene su propio interruptor, y los dos están
desactivados hasta que los actives:

- **Ajustes → Proveedores y privacidad → EDSM → Permitir consultas de sistemas a EDSM**: nombres exactos de sistemas
  y los detalles de un sistema seleccionado (resumen, estaciones, facciones, cuerpos).
- **Ajustes → Proveedores y privacidad → Spansh → Permitir búsquedas cercanas en Spansh**: búsquedas de sistemas y
  estaciones cercanos con todos los filtros, vendedores de módulos y la búsqueda de candidatos de HGE.

Solo se envían los nombres de sistemas, el radio y los filtros con los que buscas. Tu diario y tu nombre de
comandante, nunca. Con los dos interruptores desactivados, Búsqueda de sistemas sigue funcionando con los sistemas
que has visitado y los lugares que has guardado. Los datos de la comunidad pueden tener días: cada resultado muestra
de dónde salió y qué antigüedad tiene.

> Activar Spansh también pone en marcha una búsqueda automática de HGE después de cada salto, con el alcance del
> Buscador de HGE.

---

## Búsqueda de sistemas

Elige lo que buscas en el desplegable **Modo de búsqueda**: **Sistemas**, **Estaciones y servicios**,
**Equipamiento** o **Destinos guardados**.

![FrameShift Command, Búsqueda de sistemas, un sistema seleccionado](images/fsc-guide-system-search.png)

### Busca sistemas o estaciones

1. Deja **Sistema de referencia** en blanco para buscar alrededor de tu sistema actual, o escribe otro.
2. Elige un **Radio de búsqueda**: 10, 25, 50 o 100 LY.
3. Acota la búsqueda con **Lealtad**, **Economía**, **Plataforma de aterrizaje** y el menú de servicios. En ese menú,
   **Coincidencia** decide si una sola estación debe tener **TODOS los servicios en una estación** o si basta con
   cualquiera de ellos.
4. Para más, abre **Filtros avanzados**: **Presencia de poder en el sistema**, **Gobierno**, **Seguridad**,
   población, **Requisito de permiso**, **Estado de la facción** y **Excluir puertos planetarios (solo registros
   conocidos)**. Cierra con **Aplicar filtros**.
5. Pulsa **Buscar sistemas** (o **Buscar estaciones** en el modo **Estaciones y servicios**).

Para encontrar un sistema por su nombre, escribe el nombre exacto en **Buscar sistemas (nombre exacto con EDSM)**. No
es una búsqueda por nombre parcial. **Solo registros locales / guardados** busca sin conectarse. **Actualizar**
repite la última búsqueda; **Borrar filtros** empieza de cero.

**Resultados de búsqueda** muestra 20 filas a la vez; **Ordenar por** las ordena por distancia, nombre o población.
Spansh responde en páginas de hasta 50 informes: **Siguiente 50** y **Anterior 50** cargan más. Los filtros y el orden
se aplican dentro de la página que has cargado, no a toda la galaxia, y un sistema con un valor desconocido nunca
cumple un filtro. Solo con EDSM, **Estaciones y servicios** abarca únicamente las estaciones del sistema de
referencia.

### Lee un sistema

Haz clic en un resultado. La parte derecha se llena con **Resumen del sistema**, **Estaciones y servicios**,
**Facciones locales (BGS)** y **Cuerpos y exploración** del sistema, y después **Enlaces rápidos / Asistencia
cercana**: el **Ingeniero conocido más cercano** y casillas para un comerciante de materiales, un intermediario
tecnológico y equipamiento, que abren una estación conocida o buscan una. Haz clic en cualquier elemento de un panel
para ver sus detalles:

- Una estación: **Abrir Mercancías aquí**, **Abrir búsqueda de equipamiento**, **Añadir destino / ruta**.
- Una facción: **Comprobar potencial de HGE** abre el Buscador de HGE con el material que dan el estado y la lealtad
  de esa facción.
- Un cuerpo: **Abrir en Minería**, o **Materiales de ingeniería** para ver un material en la página
  [Materiales](FrameShift-Guide-Materials-Engineering).

La barra inferior tiene **Copiar para el mapa galáctico** (pega el nombre en la búsqueda del mapa galáctico del
juego), **Abrir Mercancías**, **Añadir a la ruta** y **Añadir sistema a marcadores**.

### Busca el vendedor más cercano de un módulo

1. Elige el modo **Equipamiento**.
2. Busca en el catálogo (**Buscar módulos…**) o filtra por **Categoría**, **Tamaño** y **Clasificación**. Marca
   **Solo plataforma de aterrizaje grande** si pilotas una nave grande.
3. En el módulo, pulsa **Buscar el más cercano**. Encuentra la estación más cercana que, según los informes, lo vende,
   dentro del radio de la barra de herramientas. **Buscar los próximos 50 informes** sigue buscando más abajo en la
   lista.
4. **Copiar sistema** copia el nombre del sistema; **Detalles de la estación** muestra la estación.

Necesita **Permitir búsquedas cercanas en Spansh**. **Restablecer alcance de búsqueda** borra los filtros. El
[Planificador de configuraciones](FrameShift-Guide-Ships-Builds) te envía aquí con el módulo ya elegido.

### Destinos guardados y el itinerario

La estrella de un sistema o una estación lo añade a tus marcadores. El modo **Destinos guardados** enumera tus
marcadores, con **Filtrar destinos guardados** para encontrar uno. Cada uno tiene una **Nota local** (hasta 500
caracteres, se guarda mientras escribes), **Añadir a la ruta** y **Eliminar**.

**Añadir a la ruta** pone un lugar en el **Itinerario de destinos locales**, una lista de hasta 20 paradas.
**Ordenar por distancia de viaje** las pone en un orden sensato. Es un plan para que lo leas tú: no fija ninguna ruta
en el juego.

Los marcadores, las notas, el itinerario y tus últimos filtros se guardan para cada comandante.

---

## Buscador de HGE

### Confirmado en el sistema actual

Cuando el diario del juego registra una emisión de alto grado en el sistema en el que estás, una tarjeta la muestra en
**Confirmado en el sistema actual**: su amenaza, la facción que la generó y cuánto tiempo le queda. El material es
desconocido hasta que entras. Haz clic en la tarjeta para ver los detalles. Marca **Incluir observaciones caducadas**
para ver las que ya se han agotado. Esta parte funciona sin conexión. Un salto la vacía.

### Busca sistemas candidatos

1. Activa **Permitir búsquedas cercanas en Spansh**. Sin eso, **Buscar** sigue en gris.
2. Elige el **Material deseado**: uno de los ocho materiales de emisiones de alto grado.
3. Deja **Sistema de referencia** en blanco para seguir tu sistema actual, o escribe uno. El botón de la mira
   (**Seguir el sistema actual del diario**) vuelve a tu sistema actual.
4. Elige el **Radio**: 100, 250, 500, 1000 o 5000 LY.
5. Elige el **Estado sugerido**. Solo enumera los estados de facción que dan ese material, y la lealtad la fija el
   material.
6. En **Filtros adicionales**, **Excluir sistemas con permiso** está activado desde el principio.
7. Pulsa **Buscar**.

![FrameShift Command, Buscador de HGE, sistemas candidatos previstos](images/fsc-guide-hge-candidates.png)

**Sistemas candidatos previstos** muestra cuatro tarjetas a la vez: el sistema, su distancia, la facción que encaja
y la antigüedad del informe. **Ordenar por** ofrece **Cercanía y actualidad** (la opción predeterminada: cerca y con
informes recientes), **Distancia** o **Antigüedad de la observación**. **Siguiente página del proveedor** carga los
50 informes siguientes. Si cambias un filtro, vuelve a pulsar **Buscar**.

En una tarjeta, **Copiar sistema** copia el nombre para el mapa galáctico del juego. **Ver detalles** muestra las
facciones que encajan con su influencia, la población y si hace falta un permiso, con **Abrir búsqueda de sistemas**
para leer el sistema.

Vuela hasta allí y busca las fuentes de señal. Un candidato es una coincidencia de facción, no un avistamiento: **Las
condiciones de facción sugieren candidatos; no se garantiza ninguna HGE ni la obtención de materiales.** Los estados
pueden cambiar en el siguiente tick. El panel **Reglas y fuentes de predicción**, abajo del todo, indica qué estado y
qué lealtad dan cada material.

---

## Mapa galáctico

Pese a su nombre, esta página no es un mapa. Es una lista de los sistemas que, según tu diario del juego, has
visitado, cada uno con sus coordenadas x / y / z, un botón **Copiar sistema** y **Buscar mercados aquí**, que abre
[Mercancías](FrameShift-Guide-Trade) con ese sistema como referencia. No hay búsqueda, filtros ni orden. Funciona sin
conexión.

---

## Con Elite Intel

Pídele a Vega un material de emisiones de alto grado y FrameShift Command hace la búsqueda en su Buscador de HGE
mientras los sistemas aparecen en el overlay de Elite Intel, numerados y listos para volar hasta ellos. Consulta
[Búsqueda de HGE](FrameShift-HGE-Search). Puedes abrir cualquiera de estas páginas por voz: consulta
[Control por voz](FrameShift-Voice-Control).
