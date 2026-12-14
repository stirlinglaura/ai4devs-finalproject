---
name: harness-eval
description: Diseña y ejecuta un eval para comprobar si una regla, skill o subagente del harness cambia de verdad el comportamiento del agente, comparando contra una línea base sin esa configuración. Úsala para decidir si mantener o eliminar una regla/skill, o cuando el usuario diga "eval", "¿esta regla sirve?", "mide el harness". Basada en el Módulo 8 de AI4Devs.
---

# harness-eval — medir el cumplimiento en vez de suponerlo (Módulo 8)

Una regla que se cumple el 80 % de las veces es más peligrosa que una que nunca se cumple. Una tasa alta sin línea base no demuestra nada.

## Pasos
1. **Qué se evalúa**: una regla o skill concreta y la hipótesis ("con X, el agente hace Y").
2. **Tarea fija**: un prompt y un estado del repo reproducibles (rama o fixture).
3. **Criterio de éxito definido ANTES de ejecutar**, comprobable de forma determinista si es posible (archivo existe, test pasa, patrón en el diff). Si hace falta un juez LLM, define la rúbrica.
4. **Ejecuciones**: N corridas con la configuración y N corridas **sin ella** (línea base), cada una en un subagente `eval-runner` (`.claude/agents/eval-runner.md`) con contexto limpio. Nunca ejecutes la tarea en esta misma conversación: el contexto actual contamina ambas condiciones. Para la línea base, usa una rama o copia del repo sin la regla o skill evaluada. Un N pequeño (5–10) basta para detectar diferencias grandes; dilo. El criterio lo aplicas tú, no el `eval-runner`.
5. **Validar el eval**: comprueba que el checker no lo aprueba todo, que los fallos no se deben a permisos o al entorno, y que ambas condiciones corren en el mismo entorno.
6. **Resultado**: tasa con y sin la configuración, diferencia y decisión (mantener, reforzar con un guardarraíl o eliminar).

## Formato de salida
`evals/<nombre>/` con `task.md`, `criterio.md`, `resultados.md`:
| Condición | N | Éxitos | Tasa |

## Límites
- Evalúa el harness de desarrollo, no un producto con IA.
- Cuesta ejecuciones y tokens: estímalo y pide confirmación antes de lanzar N corridas.
