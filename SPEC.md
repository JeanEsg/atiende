# SPEC · Atiende · Fase 2: la IA entra al producto

## Problema
El equipo de soporte no sabe qué clientes están molestos hasta leer cada mensaje.
Antes de automatizar más (Fase 3), necesitamos que Atiende pueda hablar con un modelo de IA de forma confiable, segura y con costo conocido.

## Objetivo de la fase 2
Detectar el sentimiento de un ticket (MOLESTO, NEUTRAL, CONTENTO) usando IA, con respaldo automático si el proveedor principal falla.

## Fuera de alcance (llega después)
- Guardar el sentimiento en la base de datos.
- Clasificación por categoría, prioridad automática, borradores de respuesta y chatbot.
- Autenticación (deuda técnica declarada: este endpoint consume créditos).

## Proveedores
| Orden | Nombre | Formato de API | Servicio en clase | Servicio en producción |
|---|---|---|---|---|
| 1 | openai | Chat Completions (OpenAI) | Gemini, plan gratuito | OpenAI |
| 2 | claude | Messages (Anthropic) | Ollama local | Claude |

## Reglas
1. Si un proveedor falla, se intenta el siguiente. Si todos fallan: 503.
2. Errores HTTP 400, 401, 403 y 404 son de configuración: se registran como ERROR. Los demás (429, 5xx, sin conexión, tiempo agotado, respuesta vacía) son temporales: WARN.
3. La respuesta del modelo se valida: si no es uno de los tres sentimientos, se responde 502.
4. Las llaves viven solo en `secrets.properties` (raíz del proyecto), nunca en el código ni en Git.
5. Cada análisis informa proveedor, modelo, tokens de entrada y salida, costo estimado en USD y milisegundos.
6. En los logs nunca se escribe el mensaje del cliente ni una llave.
7. Límites: tiempo máximo de espera y tokens máximos de salida, configurables.

## Endpoint
| Método | Ruta | Respuestas |
|---|---|---|
| POST | /api/tickets/{id}/sentimiento | 200 análisis · 404 ticket no existe · 502 respuesta inválida de la IA · 503 IA no disponible |

## Criterios de aceptación
- [ ] Con Gemini configurado, el análisis del ticket de Laura devuelve MOLESTO y `proveedor: openai`.
- [ ] Con una llave inválida, el análisis sigue funcionando con `proveedor: claude` y el log muestra un ERROR.
- [ ] Con Ollama apagado y llave inválida, la respuesta es 503.
- [ ] Una respuesta del modelo fuera de los tres valores produce 502.
- [ ] `secrets.properties` no aparece en `git status`.