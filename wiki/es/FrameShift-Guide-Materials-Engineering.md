# FrameShift Command: materiales e ingeniería

La página **Materiales** de [FrameShift Command](FrameShift-Command) muestra los materiales de ingeniería que tienes,
dónde conseguir más y qué te da un intercambio con un comerciante de materiales. **Ingeniería** sigue tu progreso con
los ingenieros y planifica tus desbloqueos, tus planos y los materiales que cuestan. Las dos funcionan sin conexión, a
partir del diario del juego y de los datos de referencia que trae la app.

---

## Materiales

Elige **EN BRUTO**, **FABRICADOS** o **CODIFICADOS**. Los materiales están agrupados por familias, una fila cada una,
en el orden en que los enumera un comerciante de materiales. Cada casilla muestra su grado, cuántos tienes frente a
cuántos puedes llevar y lo que todavía necesitan tus configuraciones guardadas y tus objetivos: **Faltan N** o
**Listo · N planificados**.

![FrameShift Command, Materiales, las mejores ubicaciones de un material](images/fsc-guide-materials.png)

### Filtra el inventario

- **Buscar materiales…** encuentra uno por su nombre.
- **Grado** muestra un solo grado.
- **Solo en posesión**, **Faltan para configuraciones** y **Solo lista de vigilancia** reducen la cuadrícula. La
  estrella de una casilla lo añade a tu lista de vigilancia.
- **Familia** muestra una sola familia; **Ordenar** cambia entre **Orden del comerciante** y **Alfabético**.
- **Restablecer filtros** los borra todos.

Tus elecciones se guardan para cada comandante. Los materiales guardianes y thargoides se marcan como **Materiales
no intercambiables**. Cuando la app no puede demostrar un límite, dice **Límite no verificado** en lugar de adivinar.

### Dónde conseguir un material

Haz clic en una casilla. El cuadro de diálogo tiene cinco pestañas:

- **Mejores ubicaciones**: sitios conocidos de los datos de referencia. Fíltralos por **Todos**, **Superficie**,
  **HGE**, **Misiones** u **Otros**. Haz clic en el nombre de un sistema o en las coordenadas para copiarlos. Para un
  sitio de superficie, **Seguir ubicación** abre el Seguimiento de superficie. Para un material de emisiones de alto
  grado, **Buscar candidatos de HGE** abre el [Buscador de HGE](FrameShift-Guide-System-Search#buscador-de-hge) listo
  para buscar.
- **Detalles**: cómo se obtiene el material y cuánto necesitan tus configuraciones y tus objetivos.
- **Se usa en**: las configuraciones guardadas y los planos que lo usan.
- **Comerciantes**: qué te da un intercambio y los comerciantes de materiales del tipo adecuado más cercanos.
  **Buscar comerciantes en un radio de 100 LY** necesita **Ajustes → Proveedores y privacidad → Spansh → Permitir
  búsquedas cercanas en Spansh**. **Buscar comerciantes de materiales cercanos** abre
  [Búsqueda de sistemas](FrameShift-Guide-System-Search) filtrada por ese comerciante.
- **Notas**: notas de farmeo y enlaces.

Un sitio de referencia es una zona, no una promesa: llegar a las coordenadas no demuestra que haya un yacimiento.

**Tus propias ubicaciones.** En **Mejores ubicaciones**, el botón **Ubicación personal** abre un formulario: sistema,
cuerpo, nombre del sitio, latitud, longitud, la fecha en que lo viste y notas. Marca **He verificado personalmente
este material en estas coordenadas.** y después **Guardar ubicación personal**. Tus sitios se guardan aparte de los
sitios de referencia.

### Planifica un intercambio

Abre **Planificador de intercambios**. Elige la **Categoría**, lo que **Entregar**, lo que **Recibir** y la **Cantidad
deseada**. El planificador muestra la **Tasa de intercambio**, cuánto hay que entregar y las **Existencias previstas
tras el intercambio**. Una línea debajo indica si tienes suficiente para entregar y si el resultado cabe en tu
capacidad. Subir un grado dentro de una familia cuesta 6 por 1; bajar uno da 3 por 1; cambiar de familia cuesta más.
Los materiales de Odyssey y los guardianes no se pueden intercambiar. Tus existencias solo cambian cuando el juego
notifica el intercambio.

### Seguimiento de superficie

El Seguimiento de superficie es una ventana pequeña que te guía hasta un sitio de superficie a pie o en el SRV. Se
abre desde **Seguir ubicación**, desde el botón **Seguimiento** de la página Materiales o desde el botón
**Seguimiento de superficie**, que se queda en todas las páginas mientras haya un objetivo fijado. Muestra una brújula
con el giro que tienes que hacer, tus coordenadas y las del objetivo, la distancia por superficie y tu altitud, y dice
**DESTINO ALCANZADO** cuando estás dentro del **Umbral de llegada (m)** (100 m al principio). **Dejar de rastrear** lo
termina.

En **Ajustes del seguimiento**, **Siempre visible** lo mantiene encima del juego; para eso juega en una ventana sin
bordes, porque la pantalla completa exclusiva oculta las demás ventanas. Funciona en Windows y en Linux.

---

## Ingeniería

La página tiene cuatro pestañas: **Resumen**, **Planificador de ingeniería**, **Árbol de desbloqueo** y **Planos
fijados**.

### Resumen

Todos los ingenieros, agrupados por distancia en línea recta desde tu sistema actual (**En este sistema**, **A menos
de 100 LY** y así sucesivamente). **Buscar ingenieros…** encuentra uno por su nombre o por lo que modifica. Cada
tarjeta muestra hasta dónde has llegado con ese ingeniero (**Invitado**, **Desbloqueado** y así sucesivamente), el
grado máximo de cada cosa que modifica, tu grado de acceso y los planos que ofrece. Para un ingeniero que te ha
invitado, **Para desbloquear** enumera lo que pide, con **Ver requisitos en Inara** para leer más en el navegador.

Tu progreso sale únicamente del diario del juego. Un ingeniero al que nunca has conocido según el diario aparece como
desconocido, y las entregas parciales no se siguen.

### Planificador de ingeniería

![FrameShift Command, Planificador de ingeniería, planificador de planos](images/fsc-guide-engineering-planner.png)

Arriba, **Enfoque de ingeniería** reduce los ingenieros a un tipo de trabajo (por ejemplo **Alcance de salto / FSD**
o **Escudos**). **Orientación y próximos pasos** sugiere qué hacer a continuación.

Para planificar un plano, usa **Planificador de planos de ingeniería**:

1. Elige la **Categoría de ingeniería** y después el **Módulo compatible**. Tus propios módulos y tus configuraciones
   guardadas aparecen primero.
2. Elige el **Plano**, el **Grado deseado** y un **Efecto experimental**, o **Ninguno**.
3. Ponle un **Nombre del objetivo** si quieres.
4. Revisa **Tiradas restantes estimadas — editables, no garantizadas**: cuántas tiradas esperas por grado. Cámbialas
   según tu suerte. **Usar el progreso registrado del módulo para el presupuesto** parte de lo que ya tiene tu módulo.
5. Lee el **Presupuesto combinado de materiales**: necesario, registrado y lo que falta de cada material, con un
   posible intercambio cuando ayuda.
6. Pulsa **Guardar objetivo de ingeniería**.

Para planificar una nave entera, usa **Planificar una configuración de nave guardada** en **Objetivos personales de
ingeniería**: **Seleccione una configuración local** y después **Guardar objetivo de ingeniería de la
configuración**. Cada objetivo muestra su siguiente paso y los materiales que todavía necesita. Puedes pausarlo,
editarlo, darlo por terminado (**Marcar como completado localmente**) o eliminarlo.

### Árbol de desbloqueo

Un gráfico de quién te recomienda a quién: **Desbloqueado**, **Invitado** y **Desconocido** en la leyenda. Haz clic en
un ingeniero para ver su sistema (con **Copiar**) y los **Requisitos de desbloqueo · lista de comprobación de
pruebas**. Cuando el diario no puede saber si cumpliste un requisito, regístralo tú en **Seguimiento manual**.
**Añadir un objetivo de desbloqueo** añade el desbloqueo a tus objetivos. Una marca manual es una nota para ti: nunca
cambia tu acceso en el juego.

### Planos fijados

Apunta el plano que piensas fijar con cada ingeniero. Estos planos fijados solo existen en FrameShift Command: no leen
ni fijan los del juego, así que hazlos coincidir a mano. Los objetivos, los planos fijados y los registros manuales
se guardan para cada comandante.

---

## Con Elite Intel

Pregúntale a Vega qué ingeniería le falta todavía a una configuración guardada, o quién puede modificar uno de tus
módulos instalados: consulta [Ingeniería](FrameShift-Engineering). Abre Materiales en una pestaña
(*«Muestra la pestaña fabricados en FrameShift»*) o cualquier pestaña de Ingeniería por voz: consulta
[Control por voz](FrameShift-Voice-Control).
