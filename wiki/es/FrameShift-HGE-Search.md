# FrameShift Command: búsqueda de HGE

Las emisiones de alto grado (HGE) son donde caen los materiales fabricados más raros. El material que dan las HGE
de un sistema depende del estado de su facción y de su lealtad. El **Buscador de HGE** de
[FrameShift Command](FrameShift-Command) conoce esas reglas. Pregunta por voz, y Vega pone los sistemas que encuentra
en el overlay de Elite Intel, listos para volar a ellos.

---

## Pedir un material

- *«Usa FrameShift para buscar aislantes farmacéuticos.»*
- *«Usa FrameShift para buscar aleaciones de grado militar en un radio de 200 años luz.»*
- *«Busca HGE de protorradiadores térmicos en FrameShift.»*
- *«Pide a FrameShift que busque escudos imperiales.»*

Vega dice que se lo está pidiendo a FrameShift Command. FrameShift Command hace la búsqueda en su página Buscador de
HGE, donde la ves como si la hubieras escrito tú. Puede tardar hasta medio minuto, porque FrameShift Command
consulta a Spansh a un ritmo prudente.

![Buscador de HGE de FrameShift Command](images/fsc-hge-finder.png)

Los materiales que busca FrameShift Command:

- Escudos imperiales
- Compuestos de Core Dynamics
- Protorradiadores térmicos
- Aleaciones protorradiadas
- Componentes improvisados
- Aislantes farmacéuticos
- Aleaciones de grado militar
- Supercapacitadores militares

**Alcance.** FrameShift Command busca en un radio de 100, 250, 500, 1.000 o 5.000 años luz. Nombra un alcance, y
busca en el menor de esos que lo cubra, y Vega se queda solo con los sistemas dentro del alcance que nombraste. Si no
nombras ninguno, FrameShift Command usa el alcance fijado en su página Buscador de HGE.

---

## Elegir un sistema

Vega no lee la lista en voz alta: una ristra de nombres de estrellas es ruido. Dice el alcance en el que buscó, y
pone los sistemas en el overlay, numerados, ocho por página, en el orden en que los lista FrameShift Command, cada
uno con su distancia. El material aparece en la tarjeta con el nombre que le da tu juego.

![Candidatos HGE en el overlay](images/ei-overlay-hge-candidates.png)

| Di | Qué pasa |
|---|---|
| *«Navega al candidato 3»*, o *«navega al número 3»* | Traza la ruta al sistema 3. |
| *«Siguiente página»*, *«página anterior»* | Pasa la página. |
| *«Cierra la lista de candidatos»* | Guarda la tarjeta. Los números siguen funcionando. |
| *«Muestra la lista HGE»*, *«muestra los resultados de FrameShift»* | Vuelve a mostrar la tarjeta. |

La lista se queda hasta que tu siguiente búsqueda la sustituye, aunque la tarjeta se cierre sola a los dos minutos.

Si el overlay está desactivado, los sistemas siguen en la página Buscador de HGE de FrameShift Command, y Vega lo
dice.

> Una HGE prevista es un sitio probable, no una promesa. El estado de facción que la produce puede cambiar en el
> siguiente tick.

---

## Cuando no funciona

| Oyes | Qué hacer |
|---|---|
| FrameShift no ha encontrado sistemas candidatos | Pregunta otra vez con un alcance mayor. |
| FrameShift tiene desactivadas las búsquedas de Spansh | Activa Spansh en **Ajustes → Proveedores y privacidad** de FrameShift Command. |
| FrameShift aún no sabe dónde estamos | Deja que FrameShift Command se ponga al día con el diario: salta una vez, o vuelve a cargar el juego. |
| FrameShift no puede buscar ese material | No es uno de los materiales de arriba. |
| FrameShift no ha podido hacer la búsqueda | FrameShift Command se negó. Dice por qué en su página Buscador de HGE. |
| FrameShift no ha respondido, o no está conectado | Consulta [Con Elite Intel](FrameShift-Elite-Intel#cuando-no-funciona). |
