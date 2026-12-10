# FrameShift Command: naves y configuraciones

**Naves y configuraciones**, en [FrameShift Command](FrameShift-Command), muestra las naves y los módulos almacenados
que ha registrado tu diario del juego, y te permite planificar configuraciones de nave y guardarlas. Todo funciona
sin conexión y no cambia nada en el juego: una configuración es un plan, no tu nave.

La página tiene cuatro pestañas: **Mi flota**, **Módulos almacenados**, **Planificador de configuraciones** y
**Configuraciones guardadas**.

---

## Mi flota

Tus naves tal como las vio el diario por última vez. Elige una para ver su nombre, dónde se registró por última vez,
su recompra, su alcance de salto y lo reciente que es su equipamiento. Una nave que no has pilotado desde hace tiempo
muestra el último equipamiento conocido.

- **Ver configuración** enumera cada ranura: módulo, clase y clasificación, ingeniería y valor.
- **Crear desde la configuración registrada** empieza un borrador en el **Planificador de configuraciones** a partir
  de esa nave tal como está equipada. Es la forma más rápida de planificar cambios en una nave que ya tienes.
- **Crear borrador vacío** empieza un borrador sobre ese casco sin nada instalado.

### Visor del modelo de la nave

**Ver modelo de la nave** muestra la ilustración del casco (**Casco**) o una foto (**Foto**). En **Modelo 3D y
controles del visor** puedes añadir tu propio modelo 3D: **Importar malla 3D** acepta un archivo GLB o STL de menos de
25 MB con menos de 400 000 triángulos (un GLB debe llevar sus texturas dentro). El modelo se guarda para ese casco.
Arrastra para girarlo y usa la rueda para acercarlo; **Rotación automática** y **Restablecer vista** hacen el resto.
**Sustituir malla** y **Quitar malla** lo cambian o lo eliminan.

---

## Módulos almacenados

Todos los módulos que el diario ha registrado en el almacén, con cuántos tienen ingeniería y dónde están. Filtra por
**Tipo de módulo**, **Tamaño**, **Ubicación de almacenamiento** y **Estado de ingeniería**, o busca por nombre.

- **Planificar transferencia** muestra lo que implica una transferencia. La transferencia en sí la organizas en el
  juego.
- **Usar configuración base en el borrador** pone el mismo módulo en una ranura adecuada de tu borrador. Solo se
  copia el módulo base, no su ingeniería.

---

## Planificador de configuraciones

![FrameShift Command, Planificador de configuraciones, Configuración del módulo](images/fsc-guide-build-planner.png)

### Planifica una configuración paso a paso

1. Elige un **Casco** y escribe un **Nombre de la configuración**. Una **Configuración inicial** (por ejemplo
   **Exploración** o **Minería de núcleo**) rellena un equipamiento sensato desde el que empezar; **Personalizada**
   empieza desde cero. Cambiar de casco empieza un borrador nuevo.
2. En **Distribución de la configuración**, abre **Módulos principales**, **Módulos opcionales**, **Armamento** o
   **Soportes de utilidad** y haz clic en una ranura.
3. En **Configuración del módulo**, elige un **Módulo compatible**, o **Reutilizar módulo almacenado registrado (solo
   base, sin ingeniería)**. Ajusta su **Prioridad de energía**.
4. Para la ingeniería, elige el **Plano de ingeniería**, el **Grado objetivo**, las **Tiradas restantes en el grado
   objetivo** y un **Efecto experimental (solo materiales)**. El cuadro de diálogo muestra los **Materiales
   necesarios** y los **Ingenieros disponibles para este plano y grado**, con **Abrir en Ingeniería**.
5. **Buscar dónde comprar** abre la [búsqueda de equipamiento](FrameShift-Guide-System-Search#busca-el-vendedor-más-cercano-de-un-módulo)
   para encontrar el vendedor más cercano (necesita Spansh activado en **Ajustes → Proveedores y privacidad**).
6. Pulsa **Aplicar al borrador**. Repite con cada ranura.
7. Vigila las cifras de arriba: **Estimación del escudo**, **Modelo de integridad del casco**, **Masa en vacío**,
   **Consumo de energía**, **Estimación de salto único** y **Coste de compra base**. En **Validación de la
   configuración y plan de materiales**, ajusta la **Carga transportada (t)** y la **Carga de combustible (t)**, y
   comprueba qué módulos siguen teniendo energía.
8. Si quieres, anota una **Función (etiqueta local)** y **Notas** en **Notas y función de la configuración**.
9. Pulsa **Guardar**. Si ya existe una configuración con ese nombre, confirma **¿Reemplazar la configuración
   guardada?**

Tu borrador sobrevive a los cambios de página y a los reinicios, pero no se guarda hasta que pulsas **Guardar**.

> **Solo cuentan las configuraciones guardadas.** Elite Intel, los objetivos de ingeniería y las necesidades de
> materiales de la página Materiales leen tus configuraciones guardadas. Un borrador sin guardar es invisible para
> ellos.

### Busca una configuración de salto

**Búsqueda de configuración de salto con restricciones** busca el mejor alcance de salto cambiando solo el motor de
distorsión y la planta de energía. Introduce un **Coste máximo de la configuración completa (Cr)** y una **Capacidad
de carga mínima (t)**, pulsa **Buscar configuración de salto** y después **Aplicar candidata al borrador** o
**Descartar candidata**.

### Qué se modela y qué no

- Los costes son los precios base del catálogo.
- En las cifras, la ingeniería cambia la masa, la energía y el alcance de salto. Las resistencias, el daño por
  segundo, la velocidad, el calor y los efectos de los experimentales en las estadísticas aparecen como **NO MODELADO**.
- **Estimación del escudo** es la fuerza completa del escudo, no su estado actual.
- Los datos de naves y módulos vienen con la app, a partir de los datos que publica Coriolis. Coriolis en sí no se
  usa.

---

## Configuraciones guardadas

![FrameShift Command, Configuraciones guardadas, comparación de configuraciones](images/fsc-guide-saved-builds.png)

La **Biblioteca de configuraciones guardadas** enumera tus configuraciones. Búscalas, fíltralas por nave y ordénalas
por **Última actualización** o **Nombre (A–Z)**. Para la configuración seleccionada:

- **Cargar configuración** la abre en el Planificador de configuraciones para cambiarla.
- **Duplicar** hace una copia para probar una variante.
- **Materiales de ingeniería que faltan** enumera los materiales que te faltan para su ingeniería.
- **Comparar con** elige una segunda configuración. **Comparativa de estadísticas clave** muestra las diferencias una
  al lado de la otra.
- **Eliminar** la borra, después de que lo confirmes.

### Importar y exportar

FrameShift Command lee y escribe dos formatos: **FrameShift JSON** y **SLEF**, el formato de configuración que
comparten muchas herramientas de Elite (archivos de hasta 500 KB). Usa **Exportar JSON de FrameShift** o **Exportar
SLEF** en una configuración, e **Importar JSON / SLEF de FrameShift** para traer una. Si un archivo SLEF contiene
varias configuraciones, eliges una. Lo importado se convierte en un borrador sin guardar: lee los avisos y después
pulsa **Guardar** para quedártelo. No hay importación ni exportación de Coriolis o EDSY.

Las configuraciones se guardan en la propia base de datos de FrameShift Command, un conjunto por comandante.

---

## Con Elite Intel

Elige una configuración guardada por su número y Vega busca dónde comprar las piezas que te faltan, traza la ruta y
mantiene una lista de compra en el overlay: consulta [Configuraciones de nave](FrameShift-Ship-Builds). Después
pregunta qué ingenieros necesita la configuración: consulta [Ingeniería](FrameShift-Engineering).
