---
name: adversarial-reviewer
description: Lanza una revisión adversarial: un subagente cuyo objetivo es ROMPER el cambio contra su spec, no validarlo. Clasifica cada hallazgo como defecto real, decisión deliberada o dudoso. Úsala antes de dar por terminada una historia o rama, antes de cada entrega, o cuando el usuario diga "revisión adversarial", "intenta romperlo", "adversarial review". Basada en el Módulo 4 de AI4Devs.
---

# adversarial-reviewer — validar vs refutar (Módulo 4)

Si le pides a un agente "revisa esto", tiende a darte la razón. Aquí se le cambia el objetivo: refutar.

## Pasos
1. **Reunir la referencia**: spec, historias, criterios de aceptación y ADRs del cambio. Sin un documento de lo esperado no se puede separar un defecto de una decisión. Si no existe, avísalo, continúa y marca más hallazgos como "dudoso".
2. **Reunir el cambio**: `git diff` contra la rama base, o los archivos indicados.
3. **Lanzar el subagente `adversarial-reviewer`** (`.claude/agents/adversarial-reviewer.md`) con la referencia y el diff. Su contexto va separado: no le pases tu razonamiento de implementación.
4. **Triage humano asistido**: compara cada hallazgo con la referencia y clasifícalo:
   - **Defecto real**: contradice un criterio o rompe una invariante. Propón el test que lo demuestra (en rojo) antes de arreglar nada.
   - **Decisión deliberada**: la spec o un ADR lo respaldan. Cita dónde.
   - **Dudoso**: la spec no lo decide. Es una pregunta para el usuario, y quizá merezca un ADR o un criterio nuevo.
5. Presenta la tabla y **deja la decisión final al usuario**.

## Formato de salida
| # | Hallazgo | Evidencia (archivo:línea) | Clasificación | Referencia en spec | Test propuesto |

## Límites
- No sustituye el code review humano ni `code-review`: llega antes y ahorra lo evidente.
- No arregla nada sin aprobación.
- Encuentra bastante, pero no todo, y puede equivocarse.
