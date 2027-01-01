# StarVizion: fórmulas

Puedes construir mucho sin una sola fórmula. Cuando quieras más, cada línea de una Synapse tiene una **ƒ** que abre una.
El lenguaje se llama **StarCalc**, y se lee como las fórmulas de una hoja de cálculo.

![Una fórmula abierta en una línea de una Synapse](images/sv-formula.png)

---

## Empieza con lo que ya hay

Toma una forma de 300 píxeles de ancho. Activa **In Synapse** (en la Synapse) junto a **Width** (ancho), suelta el
acelerador en esa línea de la Synapse y pulsa **ƒ**. StarVizion ha escrito la fórmula por ti:

```text
(Axis1 + 1) / 2 * 300
```

**`Axis1` es solo un ejemplo.** En todos los mandos, los ejes se llaman `Axis1`, `Axis2`, etc., y los botones `Button1`,
`Button2`. Para encontrar el tuyo, muévelo y mira qué barra se mueve en el nodo del dispositivo.

Un eje va de −1 a 1. Si le sumas 1 y lo divides entre dos, va de 0 a 1. Multiplicado por 300, va de 0 a 300 píxeles.
Cambia el 300 y mira qué pasa.

Borra la fórmula entera para recuperar la primera. Mientras una fórmula tiene un error, la **ƒ** está en rojo, un mensaje
dice qué falla, y el dibujo se queda como estaba.

## ¿Tamaño o posición?

La fórmula de arriba es para un **tamaño**. En **Left/right** (izquierda/derecha) y **Up/down** (arriba/abajo) no sirve: un
movimiento mínimo saca el dibujo de la ventana. Ahí, en **Fit**, 1 ya es el borde de la ventana, 0 es el centro y −1 es el otro
borde, igual que el eje.

| En Left/right o Up/down, en Fit | Escribe |
|---|---|
| De borde a borde | `Axis1` |
| Casi hasta los bordes | `Axis1 * 0.8` |
| Del centro a un borde | `(Axis1 + 1) / 2` |
| Al revés | `-Axis1` |

En **Pixels** (píxeles), 1 es un píxel desde el centro, así que ahí sí se multiplica: `Axis1 * 100`.

---

## Recetas

| Quieres | Escribe |
|---|---|
| Una barra tan alta como la ventana | `(Axis1 + 1) / 2 * VizletHeight` |
| Una aguja lenta y pesada | `smooth(Axis3, 3) * 90` |
| Ignorar un joystick que no queda del todo centrado | `deadzone(Axis1, 0.05)` |
| Seguir girando mientras se mantiene el joystick | `spin(Axis3, 180)` |
| Girar todo el tiempo | `time * 90` |
| Crecer y encoger | `20 + sin(time * 3) * 5` |
| Verde en reposo, rojo al máximo | `lerp(#00FF00, #FF0000, (Axis1 + 1) / 2)` |
| Rojo mientras se pulsa un botón | `Button1 ? #FF0000 : #FFFFFF` |
| El acelerador en porcentaje, como texto | `format((Axis1 + 1) * 50, 0) + "%"` |
| Dos textos juntos | `YouTubeChatAuthor + ": " + YouTubeChatMessage` |
| A qué distancia del centro está el joystick | `length(Axis1, Axis2)` |

Usa los nombres de tus propias piezas. Si [le pones nombre a un eje](StarVizion-Controllers), tus fórmulas cambian con él.

---

## Las reglas

- **Las mayúsculas cuentan.** `Axis1` y `axis1` son dos nombres distintos.
- **`a ? b : c`** significa: si `a` está activado, entonces `b`; si no, `c`.
- **El texto** va entre comillas dobles. Une textos con `+`. `\n` empieza una línea nueva.
- **Un número dentro de un texto** necesita `format(number, decimals)`.
- **Los colores** son `#RRGGBB`, o `#RRGGBBAA`: `00` al final es invisible y `FF` es opaco.
- **Los decimales** llevan punto, no coma: `0.5`, no `0,5`. La coma separa los valores de una función.
- **Signos:** `+ - * / %` y `^` para potencias. `== != < <= > >=` comparan. `&&` es «y», `||` es «o», `!` es «no».
- **Los nombres de las opciones** se escriben sin comillas: `OutlineStyle = Button1 ? Dashed : Solid`.

---

## Lo que puedes leer

| Nombre | Qué es |
|---|---|
| El nombre de una pieza | Un eje (de −1 a 1), un botón (activado o no) o un elemento de un plugin |
| `VizletWidth`, `VizletHeight` | El tamaño de la ventana en píxeles |
| `SynapseWidth`, `SynapseHeight`, `SynapseX`, `SynapseY` | La parte de la ventana en la que dibuja la Synapse |
| `time`, `deltaTime` | Segundos desde que arrancó el Vizlet, y desde la última imagen |
| `engram.Width`, `kinesis.Rotation`, `glia.Opacity` | Lo que está ajustado en el propio nodo |
| `pi`, `e` | Las dos constantes |

La lista que hay junto a la fórmula en los editores los tiene todos. Arrastra uno a la fórmula, o haz doble clic en él.

**Variables:** en **STARCALC**, en el editor de Synapses, una línea con un nombre nuevo, como
`Speed = (Axis1 + 1) / 2`, le da nombre a un cálculo. Todas las líneas de esa Synapse pueden usarlo.

---

## Todas las funciones

| Función | Qué da |
|---|---|
| `abs(x)`, `sign(x)` | El número sin su signo menos; −1, 0 o 1 |
| `round(x)`, `floor(x)`, `ceiling(x)` | Redondeado, redondeado hacia abajo, redondeado hacia arriba |
| `min(a, b)`, `max(a, b)` | El más pequeño, el más grande. También acepta más de dos. |
| `clamp(value, min, max)` | Nunca por debajo ni por encima de estos |
| `map(value, from min, from max, to min, to max)` | De un intervalo a otro: `map(Axis1, -1, 1, 0, 300)` |
| `lerp(a, b, how far)` | Entre dos números o dos colores. 0 es el primero, 1 el segundo. |
| `smooth(value, speed)` | Sigue despacio. 0 es inmediato, 10 es muy lento. |
| `deadzone(value, size)` | 0 cerca del centro. El joystick al máximo sigue dando el máximo. |
| `spin(value, speed)` | Un ángulo que sigue girando, a tantos grados por segundo |
| `rising(on/off)` | Activado solo en el instante en que algo se activa |
| `format(number, decimals)` | Un número como texto |
| `rgba(red, green, blue, alpha)` | Un color a partir de cuatro números de 0 a 1 |
| `dark(colour, amount)` | Un tono más oscuro. 1 es negro. |
| `length(x, y)` | La distancia al centro |
| `sin`, `cos`, `tan`, `atan2(y, x)` | En radianes. `rad()` y `deg()` convierten grados en radianes y al revés. |
| `sqrt`, `exp`, `ln`, `log10` | La raíz cuadrada, la exponencial y los logaritmos |
| `pick(which, first, second)` | El que está en ese lugar, contando desde 1 |
| `spread(which, how many, distance)` | Espacios iguales, para las [copias](StarVizion-Synapses#copias) |
| `walkx(how far, x1, y1, x2, y2)`, `walky(…)` | Un lugar en el camino que pasa por estos puntos |

---

## Una forma a partir de una fórmula

La forma **Custom formula** (fórmula propia) dibuja lo que calculas. `t` va de 0 a 1 a lo largo del contorno, y `x` e `y`
dicen dónde está. Esto es una flor:

```text
Size = 60
r = Size * (1 + 0.3 * sin(t * 5 * 2 * pi))
x = cos(t * 2 * pi) * r
y = sin(t * 2 * pi) * r
```

![Una flor dibujada con una Custom formula](images/sv-custom-formula.png)

La fórmula de una forma no puede leer tu mando ni el tiempo. Para que la forma se mueva, ponla en una Synapse.
