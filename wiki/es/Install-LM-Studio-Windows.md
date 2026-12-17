## LLM local – Configuración en Windows (LM Studio)

Ejecutar un LLM localmente mantiene todos los datos privados y sin conexión. No hay cuotas de suscripción. Se aplican costes de hardware y electricidad.

Requiere [LM Studio](https://lmstudio.ai) y una GPU suficientemente potente.

---

### Para quién es esta guía

Esta guía configura LM Studio a mano en un PC que **solo ejecuta el modelo**: un segundo PC de tu red, mientras el
juego corre en tu PC de juego, que así no lleva ninguna carga de inferencia.

> **¿El juego y el modelo en un mismo PC?** Entonces no necesitas esta guía. Si tu PC de juego tiene una NVIDIA
> RTX 3090 (24 GB) o superior, o dos o más tarjetas con unos 20 GB entre todas, Elite Intel instala y
> configura LM Studio por ti: consulta
> [Elegir tu LLM](installing-local-llms).

### Hardware para el PC del LLM

- **12 GB de memoria de vídeo.** El modelo ocupa unos 6,3 GB, así que queda margen.
- **Potencia de cálculo de la clase RTX 3080 o superior.** Una tarjeta más lenta puede cargar el modelo, pero
  responde demasiado despacio para ser útil.

---

### Modelo recomendado

| Modelo | VRAM requerida | Notas |
|---|---|---|
| `google/gemma-4-e4b` | ~6,3 GB | ✅ Requerido |

> **¿Por qué este modelo?** Admite el function calling que necesita el compañero. Un modelo que no puede emitir una
> llamada a una herramienta no puede manejar la aplicación, por bien que escriba.
> Consulta [Elegir tu LLM](installing-local-llms).

---

### Paso 1 – Instalar LM Studio

Abre **PowerShell** y ejecuta:

```powershell
irm https://lmstudio.ai/install.ps1 | iex
```

Esto instala la CLI `lms` y **llmster**, el servidor en segundo plano de LM Studio. **No** instala la aplicación de escritorio de LM Studio. Abre una ventana **nueva** de PowerShell tras la instalación para que los cambios surtan efecto.

Verifica que funcionó:

```powershell
lms --help
```

> **Nota:** Si la aplicación de escritorio de LM Studio ya está instalada, la CLI `lms` puede estar ya disponible. Ejecuta `lms --help` antes de ejecutar el script de instalación.

---

### Paso 2 – Descargar el modelo

Inicia el servidor en segundo plano de LM Studio y luego descarga el modelo:

```powershell
lms daemon up
lms get google/gemma-4-e4b
```

Si el nombre no coincide exactamente, `lms get` muestra los candidatos encontrados; elige
uno con las flechas y Enter.

Para listar los modelos descargados:

```powershell
lms ls
```

[LM Studio tiene un fallo conocido](https://github.com/lmstudio-ai/lmstudio-bug-tracker/issues/917). En algunos casos la descarga falla con:
```Error: No staff picks found with the specified search criteria.```

Si ocurre, descarga a mano el archivo GGUF desde la página del modelo en HuggingFace e impórtalo:

```powershell
lms import C:\ruta\al\modelo.gguf
```

---

### Paso 3 – Iniciar el servidor

Carga el modelo e inicia el servidor de inferencia:

```powershell
lms daemon up
lms load google/gemma-4-e4b --context-length 8192 --gpu max
lms server start --bind 0.0.0.0
```

`lms daemon up` no hace nada si el servidor en segundo plano ya está en ejecución, así que puedes incluirlo siempre.

`--bind 0.0.0.0` hace que otros PC de tu red puedan llegar al servidor, que por defecto solo responde a este.

**NOTA**: `--context-length 8192` es obligatorio, y debe ser exactamente 8192: con una ventana más pequeña el modelo alucina, y con una más grande cada respuesta es demasiado lenta.

> **Deja entrar al PC de juego.** La primera vez que el servidor escucha en la red, el Firewall de Windows Defender puede preguntar si lo permite. Permítelo en redes **privadas**. Si nunca pregunta y el PC de juego no puede conectar, añade una regla de entrada para el puerto TCP 1234.

Compruébalo desde el **PC de juego** abriendo un navegador en esta dirección, con la dirección del PC del LLM en lugar de `LLM_PC_IP`:

```
http://LLM_PC_IP:1234/v1/models
```

Deberías recibir una lista JSON de los modelos cargados. La cadena de ID del modelo en esa respuesta es lo que introducirás en el campo **Modelo** de Elite Intel.

Para detener el servidor:

```powershell
lms server stop
```

> ⚠️ **Importante:** El servidor de LM Studio **no** sobrevive a los reinicios. Ejecuta de nuevo los tres comandos del paso 3 tras cada reinicio, o configura el auto-inicio del paso 4.

---

### Paso 4 – (Opcional) Auto-inicio en el arranque

Para que el servidor siga disponible tras un reinicio, registra una tarea programada que ejecute los comandos del paso 3 cada vez que inicies sesión. Ejecuta todo lo que sigue en **PowerShell**.

Primero, crea el script de inicio:

```powershell
New-Item -ItemType Directory -Force -Path C:\Scripts | Out-Null
@'
$lms = "$env:USERPROFILE\.lmstudio\bin\lms.exe"
& $lms daemon up
& $lms load google/gemma-4-e4b --yes --context-length 8192 --gpu max
& $lms server start --bind 0.0.0.0
'@ | Set-Content -Path C:\Scripts\start-lmstudio.ps1
```

Esto crea `C:\Scripts\start-lmstudio.ps1`. Inicia el servidor en segundo plano, carga el modelo con los ajustes que necesita Elite Intel e inicia el servidor de inferencia: los mismos tres comandos del paso 3.

Después, registra la tarea:

```powershell
$me        = "$env:USERDOMAIN\$env:USERNAME"
$action    = New-ScheduledTaskAction -Execute "powershell.exe" -Argument '-NoProfile -ExecutionPolicy Bypass -WindowStyle Hidden -File "C:\Scripts\start-lmstudio.ps1"'
$trigger   = New-ScheduledTaskTrigger -AtLogOn -User $me
$principal = New-ScheduledTaskPrincipal -UserId $me -LogonType Interactive
Register-ScheduledTask -TaskName "LM Studio Server" -Action $action -Trigger $trigger -Principal $principal
```

La tarea se ejecuta con tu cuenta, al iniciar sesión, sin derechos de administrador. `-WindowStyle Hidden` evita que quede abierta una ventana de consola en cada inicio de sesión. Puede aparecer una ventana un instante mientras arranca el script.

> **¿«Acceso denegado»?** En algunas instalaciones de Windows solo un administrador puede registrar una tarea.
> Abre PowerShell con **Ejecutar como administrador** y vuelve a ejecutar los mismos comandos. La tarea se sigue
> ejecutando con tu cuenta, sin derechos de administrador.

Para probarla sin reiniciar, detén lo que inició el paso 3 y ejecuta la tarea:

```powershell
lms unload --all
lms server stop
Start-ScheduledTask -TaskName "LM Studio Server"
```

Pasado un minuto, comprueba `http://LLM_PC_IP:1234/v1/models` desde el PC de juego, como en el paso 3.

Para eliminar la tarea:

```powershell
Unregister-ScheduledTask -TaskName "LM Studio Server" -Confirm:$false
```

---

### Paso 5 – Configurar Elite Intel

**En el PC de juego:** En Elite Intel, abre **Servicios → Servicios de IA**. En **Modelo de lenguaje (LLM)**, selecciona **LMStudio**:

- **Dirección**: `http://LLM_PC_IP:1234/v1/chat/completions`, cambiando `LLM_PC_IP` por la dirección del PC del LLM en tu red (`ipconfig` en el PC del LLM la muestra).
- **Modelo**: pega la cadena de ID del modelo de `http://LLM_PC_IP:1234/v1/models`. Un solo modelo atiende tanto los comandos como las consultas.

Un LLM local no necesita clave de API.

Haz clic en **Guardar**. Elite Intel reinicia el modelo de lenguaje por sí solo.

---

Comunidad 👉[**Matrix**](https://app.element.io/#/room/#krondor:matrix.org)👈
