# Puente LLM (experimental)

> **Experimental. Solo para usuarios avanzados. Úsalo bajo tu propia responsabilidad.**
> El puente LLM permite que Elite Intel hable con modelos de IA que no soportamos. Lo bien que
> funcione depende por completo del modelo que pongas detrás. Puede funcionar bien, puede inventarse
> parámetros y datos, o puede no funcionar en absoluto. El equipo de Elite Intel no puede ayudarte
> con los problemas que tengas mientras usas el puente.

[Elite Intel Bridge](https://github.com/ai4coo/EliteIntelBridge) es una pequeña aplicación que se
ejecuta junto a Elite Intel en tu ordenador. Elite Intel cree que habla con LM Studio, pero el
puente pasa cada pregunta a la herramienta de línea de comandos de una suscripción de IA que ya
tienes, y devuelve la respuesta.

Es un proyecto aparte, hecho por un miembro de la comunidad, no por el equipo de Elite Intel.

<img src="images/llm-bridge.png" width="400" alt="Elite Intel Bridge con Claude elegido y peticiones en su lista Activity">

---

## Para quién es

El puente es para jugadores que ya pagan una suscripción de IA, se manejan con una ventana de
comandos y quieren experimentar. Si solo quieres que Elite Intel funcione, usa una de las
configuraciones compatibles:

| Configuración compatible | Guía |
|--------------------------|------|
| **Local**: LM Studio con `google/gemma-4-e4b` | [Elige tu LLM](installing-local-llms) |
| **Nube**: una clave API de xAI, OpenAI, Anthropic, Google o DeepSeek | [LLM en la nube](cloud-llm-options) |

Elite Intel está construido y probado en torno a ellas. Sus instrucciones, sus comandos y la forma
en que lee las respuestas están ajustados para ellas.

---

## Antes de empezar

Lee todo esto primero. Si algo de esto es un problema para ti, no uses el puente.

**Los resultados cambian de un modelo a otro.** Elite Intel le pide al modelo que elija el comando
correcto y que rellene sus detalles: un nombre de sistema, una mercancía, una distancia. Un modelo
para el que no está hecho puede:

| Qué puede pasar | Cómo se nota |
|-----------------|--------------|
| **Funciona bien** | Vega responde y actúa como en un modelo compatible |
| **Se inventa cosas** | Comandos equivocados, parámetros inventados, sistemas o estaciones que no existen, precios o distancias que no están en tus datos |
| **No funciona en absoluto** | Vega no responde, responde tarde o falla en cada turno |

Un modelo también puede portarse bien un día y mal al siguiente, cuando su fabricante lo actualiza.

**Revisa las condiciones de tu suscripción.** El puente maneja una suscripción de IA de consumo
desde otra aplicación. Cada proveedor tiene sus propias reglas sobre eso, y algunos no lo permiten.
La cuenta que está en juego es la tuya.

**Cada pregunta cuenta contra tu suscripción.** Cuando llegas al límite de uso de tu plan, Vega
deja de responder hasta que el límite se reinicia.

**La ayuda viene del puente, no de nosotros.** Si Elite Intel se comporta mal mientras está
conectado al puente, infórmalo en la [página de incidencias](https://github.com/ai4coo/EliteIntelBridge/issues)
del puente y di qué herramienta de IA y qué modelo usabas. Por favor, no lo informes al equipo de
Elite Intel: no podemos distinguir un fallo de Elite Intel de un fallo de un modelo para el que no
lo hicimos. Para saber si un problema es nuestro, vuelve a una configuración compatible y prueba
otra vez.

---

## Con qué funciona

El puente usa la herramienta de línea de comandos de tu suscripción de IA, no una clave API:

| IA | Herramienta de línea de comandos | Probado con Elite Intel |
|----|----------------------------------|-------------------------|
| **Claude** (Pro, Max, Team o Enterprise) | Claude Code | Sí. El más rápido, y la sugerencia del propio puente |
| **ChatGPT** (Plus, Pro, Business, Edu o Enterprise) | Codex CLI | Sí |
| **Grok** (un plan que incluya Grok Build) | Grok CLI | Sí |
| **Gemini** (una cuenta de Google) | Antigravity CLI | No por nosotros |

"Probado" significa que el puente se probó con esa herramienta y su modelo ligero por defecto para
demostrar que la idea funciona. No significa que el modelo sea compatible, y no dice nada de otros
modelos.

En el puente puedes elegir otro modelo para cada herramienta, o escribir cualquier nombre de modelo
que la herramienta acepte. Cada modelo que elijas es un experimento en sí mismo. Los modelos
ligeros y rápidos con los que arranca el puente son el mejor punto de partida: Vega hace preguntas
cortas, y tú esperas cada respuesta.

Necesitas Windows 10 u 11, o Linux (Ubuntu 24.04 o posterior). El puente debe ejecutarse en **el
mismo PC que Elite Intel**: no acepta conexiones de otros ordenadores.

---

## Configurarlo

La [guía propia](https://github.com/ai4coo/EliteIntelBridge#quick-start) del puente tiene los pasos
completos y actualizados, con los comandos de instalación de cada herramienta de IA. En resumen:

1. **Instala una herramienta de IA de línea de comandos e inicia sesión** con la cuenta de tu suscripción.
2. **Instala Elite Intel Bridge** desde su [página de versiones](https://github.com/ai4coo/EliteIntelBridge/releases).
3. **Abre el puente, elige tu IA y pulsa Test.** Una línea verde dice que la IA ha respondido.
4. **Copia las dos líneas que el puente muestra para Elite Intel**: **Address for EliteIntel** y
   **Model name for EliteIntel**. Cada una tiene un botón **Copy**.
5. **En Elite Intel**, abre **Servicios → Servicios de IA → Modelo de lenguaje (LLM)** y elige
   **LMStudio**. Pega la dirección en **Dirección** y el nombre del modelo en **Modelo**, y pulsa
   **Guardar**:

| Campo | Valor |
|-------|-------|
| **Dirección** | `http://127.0.0.1:18434/v1/chat/completions`, salvo que hayas cambiado el puerto del puente |
| **Modelo** | El nombre del modelo que da el puente. Siempre empieza por `eibridge/`, por ejemplo `eibridge/claude-haiku` |

6. **Inicia o reinicia los servicios** en la pestaña Vega.

El `eibridge/` al principio del nombre del modelo es lo que le dice a Elite Intel que hay un puente
en uso. La primera vez que los servicios arrancan con él, Vega te avisa una vez de que estás
conectado a otro modelo de IA a través de un puente, y de que su comportamiento no se puede
predecir. Es lo esperado. No lo volverás a oír. Elite Intel además deja parado su propio LM Studio
mientras haya un puente configurado, para que no ocupe la memoria de tu tarjeta gráfica.

---

## Mientras juegas

- **Abre el puente antes de jugar** y déjalo abierto. Puedes minimizarlo. Si no está en marcha,
  Vega no puede responder.
- **Si eliges otra IA u otro modelo en el puente, su nombre de modelo cambia.** Copia el nuevo
  nombre otra vez en el campo **Modelo** de Elite Intel.
- **Cada pregunta aparece en la lista Activity del puente**, con el tiempo que tardó la respuesta.
  Si Vega se queda callada, mira ahí primero.
- **Las frases de comando exactas siguen siendo instantáneas.** Elite Intel las reconoce por sí
  mismo sin preguntar a la IA, así que funcionan igual que con cualquier otra configuración.

---

## Volver atrás

Para volver a una configuración compatible, vuelve a poner tu dirección de LM Studio y
`google/gemma-4-e4b` en **LMStudio**, o elige **Configuración en la nube** y configura un proveedor
como en [LLM en la nube](cloud-llm-options). Pulsa **Guardar**, reinicia los servicios en la
pestaña Vega y cierra el puente. No hay que deshacer nada más en Elite Intel.
