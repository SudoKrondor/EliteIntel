# FrameShift Command: rutas guardadas

Traza una ruta de portanaves o de neutrones en [Spansh](https://spansh.co.uk), impórtala en el **Planificador de
rutas** de [FrameShift Command](FrameShift-Command), y él la conserva. FrameShift Command guarda hasta 20 rutas,
hasta que las borras. Elige una por voz, y Elite Intel la vuela igual que vuela sus propias rutas, mientras
FrameShift Command sigue tu progreso.

---

## Importar la ruta

1. Traza la ruta en Spansh: **Fleet Carrier** o **Neutron Plotter**.
2. Descárgala como **JSON**. Un archivo CSV no tiene las direcciones de sistema ni las coordenadas que Elite Intel
   necesita para volarla, y FrameShift Command te avisa cuando importas uno.
3. En FrameShift Command, abre el **Planificador de rutas** e importa el archivo.

![Planificador de rutas de FrameShift Command](images/fsc-route-planner.png)

---

## Elegirla y volarla

| Di | Qué pasa |
|---|---|
| *«Lista las rutas de FrameShift»*, *«muestra mis rutas guardadas»* | Tus rutas guardadas en el overlay, numeradas, cada una marcada PORTANAVES o NEUTRONES, en el orden en que las lista el Planificador de rutas. |
| *«Usa la ruta de FrameShift 3»*, *«vuela la ruta 3»* | Carga la ruta 3 y empieza a volarla. |
| *«Siguiente página»*, *«página anterior»* | Pasa la página de la tarjeta. |
| *«Cierra la lista de rutas»* | Guarda la tarjeta. Los números siguen funcionando. |

![Rutas de FrameShift en el overlay](images/ei-overlay-fsc-routes.png)

Cargar una ruta sustituye la ruta de portanaves o la ruta de neutrones que Elite Intel tenía trazada antes.
FrameShift Command también empieza a seguirla, como si hubieras pulsado su botón **Seguir ruta**, y Vega lo dice. Si
FrameShift Command no la sigue (la ruta se planificó para otra nave u otro portanaves), Vega te dice por qué, y la
vuela de todos modos.

Las rutas del Galaxy Plotter no se ofrecen: Elite Intel no puede meter una ruta así en el juego.

### Una ruta de portanaves

Para tu propio portanaves. Los portanaves de escuadrón no se ofrecen.

- **Tu portanaves está en la ruta:** Vega empieza desde donde está.
- **Tu portanaves está en otro sitio:** traza en Spansh la aproximación desde el portanaves hasta el inicio de la
  ruta, con el tritio y la carga de tu portanaves, y la ruta continúa a partir de ahí. Si el inicio está a más de
  2.000 años luz del portanaves, te dice a qué distancia está y no traza nada.
- **Tu portanaves ya está al final:** no hay nada que volar.

Vega dice el destino, el número de saltos y el tritio. Después vuélala como siempre:
*«ingresar el siguiente destino del carrier»* en el mapa galáctico del portanaves. Consulta
[Navegación](Navigation-Assistance).

### Una ruta de neutrones

- **Estás en la ruta:** Vega empieza desde donde estás.
- **Estás en otro sitio:** el primer trazado te lleva al inicio de la ruta.

Vega dice el destino y el número de puntos de ruta. Después vuélala como siempre:
*«trazar la ruta al siguiente punto de ruta de la estrella de neutrones»*.

---

## Cuando no funciona

| Oyes | Qué hacer |
|---|---|
| No hay rutas de portanaves ni de neutrones guardadas en FrameShift | Importa una en el Planificador de rutas de FrameShift Command. |
| Esta ruta no tiene direcciones de sistema | Se importó de un archivo CSV. Descárgala de Spansh como JSON e impórtala de nuevo. |
| Esa ruta ya no está guardada en FrameShift | Se borró en FrameShift Command. Pide la lista otra vez. |
| Ya estamos al final de esa ruta | No queda nada que volar. |
| FrameShift sigue a un comandante distinto del que está en el juego | Carga el mismo comandante en las dos apps. |
| FrameShift no ha respondido, o no está conectado | Consulta [Con Elite Intel](FrameShift-Elite-Intel#cuando-no-funciona). |
