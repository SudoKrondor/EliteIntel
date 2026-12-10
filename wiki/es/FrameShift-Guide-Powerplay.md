# FrameShift Command: Powerplay

La página **Powerplay** sigue tu juramento, tu rango y tus méritos a partir del diario del juego, encuentra sistemas
en los que trabajar y guarda como objetivos los que elijas, con tu propia prioridad y tus notas. Una pestaña opcional,
**Inteligencia**, añade informes de la comunidad de EliteHub.

La página tiene cinco pestañas: **Mi potencia**, **Inteligencia**, **Sistemas**, **Objetivos** y **Estrategia**. Todas
menos **Inteligencia** funcionan sin conexión, con tu propio diario. FrameShift Command nunca jura lealtad, deserta ni
abandona un poder por ti.

---

## Mi potencia

- **Poder jurado**: tu poder, tu **Rango de lealtad registrado** y tus **Méritos registrados**, cada uno con la hora en
  que el diario lo notificó por última vez. La barra de progreso hacia el siguiente rango es una cifra de referencia:
  lo que cuenta es el rango del juego.
- **Información del poder** abre los detalles de tu poder y sus recompensas, con un enlace para buscar el módulo
  distintivo en Equipamiento.
- Las cifras de debajo muestran los méritos que ganaste con este juramento y en esta sesión, y cuándo toca el
  siguiente tick semanal (UTC).
- **Actividad de méritos** enumera tus últimos méritos. **Ver todos / filtrar** abre el historial completo, que puedes
  filtrar por sistema, actividad, poder y fechas.
- **Sistema actual** muestra quién controla el sistema en el que estás y su estado.

---

## Sistemas

**Sistemas** busca entre los sistemas que FrameShift Command ha visto en tu diario. Solo conoce los sistemas que has
visitado, así que crece a medida que vuelas.

1. Ajusta el **Sistema de referencia**, o haz clic en el botón de al lado para usar tu sistema actual.
2. Elige un **Radio de búsqueda** (de 100 a 5000 LY), el **Poder controlador**, el **Estado** y la **Antigüedad de
   las pruebas** (cuánto de antiguo puede ser un registro). Ajusta el orden en **Ordenar**.
3. Haz clic en **Buscar sistemas**.
4. Haz clic en un sistema de los resultados. El panel de al lado muestra su poder controlador, los poderes a su
   alcance, su estado, su facción controladora y su población, y el último progreso de control registrado.

**Abrir búsqueda de sistemas**, **Abrir Minería** y **Abrir Mercancías** llevan ese sistema a esas páginas.

---

## Objetivos

**Objetivos** busca de la misma forma, sistemas en los que tu poder puede actuar, y guarda los que elijas.

### Guarda un objetivo

1. Abre **Objetivos**. Ajusta el **Sistema de referencia** y el **Radio de búsqueda**, el **Poder seleccionado** y el
   **Estado**.
2. Elige el **Tipo de objetivo**: **Adquisición**, **Refuerzo**, **Socavamiento** o **Defensa**.
3. Haz clic en **Buscar objetivos** y después en un sistema de los resultados.
4. En **Detalles del objetivo**, haz clic en **Guardar como objetivo**. El objetivo se guarda con el tipo de objetivo
   que buscaste.
5. Pon **Mi prioridad** en **Alta**, **Normal** o **Baja**, y escribe lo que piensas hacer allí en **Mis notas del
   objetivo** (hasta 500 caracteres).
6. Haz clic en **Guardar notas**. La página dice **Notas guardadas localmente.**

Para ver todos los objetivos que guardaste, pon **Tipo de objetivo** en **Guardados** y busca. Los objetivos guardados
se conservan estén donde estén, así que el radio no se aplica. Selecciona uno para cambiar su prioridad o sus notas, o
haz clic en **Quitar objetivo**.

![Pestaña Objetivos de Powerplay con un objetivo guardado](images/fsc-guide-powerplay-targets.png)

---

## Estrategia

**Estrategia** dibuja la red de apoyo de tu poder alrededor del sistema que elijas, a partir de los sistemas de tu
diario: los bastiones y los sistemas fortificados apoyan a los sistemas que están dentro de su alcance. Acerca y aleja
la vista, o haz clic en **Restablecer vista**.

En **Evaluación estratégica**, elige un **Escenario modelado**: **Quitar el ancla seleccionada**, **Cambiar el ancla
seleccionada a Fortificado** o **Cambiar el ancla seleccionada a Explotado**. **Impacto potencial** enumera los
sistemas que perderían todo el apoyo que conoce FrameShift Command.

Son escenarios hipotéticos sobre los sistemas que has visto, no previsiones. Un sistema que no has visitado puede
estar apoyando a los demás igualmente.

---

## Inteligencia (EliteHub)

La pestaña **Inteligencia** busca en los informes de la comunidad de EliteHub, para que puedas ver sistemas que nunca
has visitado. Está desactivada hasta que des tu consentimiento:

1. Abre **Inteligencia** y despliega **Ajustes de inteligencia de Powerplay** (los mismos ajustes están en **Ajustes →
   Proveedores y privacidad → Inteligencia de Powerplay**).
2. Activa **Activar datos de la comunidad de EliteHub**.
3. Opcional: pega una clave de EliteHub en **Clave de API de EliteHub opcional** y haz clic en **Guardar la clave de
   EliteHub de forma segura**. Va al almacén de credenciales de tu sistema. Las búsquedas funcionan sin clave.

Después ajusta el **Sistema de referencia** (o **Usar el sistema actual**), el poder, el estado notificado y el radio,
y haz clic en **Buscar sistemas de la comunidad**. Haz clic en un informe para ver sus detalles, incluidos los
**Conflictos de adquisición notificados**. **Sistema actual · observación de la comunidad** compara lo que dice tu
diario con lo que notifica la comunidad.

FrameShift Command solo envía a EliteHub los nombres de sistemas, el poder y el estado que buscas. Nunca envía tu
diario ni tu nombre de comandante. Los resultados se guardan diez minutos; **Actualizar informes** vuelve a
preguntar. Los informes de la comunidad pueden estar desfasados, y el territorio cambia en cada tick semanal.

**Activar inteligencia de Powerplay**, activado por defecto, tiene que seguir activado para que la pestaña
Inteligencia pueda buscar y para los avisos de Powerplay, como un cambio de control visto en tu sistema actual.

---

## Con Elite Intel

Mientras tengas un juramento, Elite Intel enumera todos los objetivos que guardaste aquí, primero los de mayor
prioridad, sea cual sea lo que muestren los filtros de la página, y traza la ruta al que elijas. Consulta
[Objetivos de Powerplay](FrameShift-Saved-Places#objetivos-de-powerplay).
