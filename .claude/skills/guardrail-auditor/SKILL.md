---
name: guardrail-auditor
description: Audita las reglas del harness (CLAUDE.md, AGENTS.md, rules) y clasifica cada una como petición (texto que el agente puede ignorar) o guardarraíl (hook, CI, permiso que se comprueba siempre), proponiendo el mecanismo para las críticas. Úsala al montar o revisar el harness, o cuando el usuario diga "guardrails", "¿esta regla se cumple?", "convierte esto en hook". Basada en el Módulo 5 de AI4Devs.
---

# guardrail-auditor — una regla escrita es una petición (Módulo 5)

Pregunta guía: *¿esto se cumple porque alguien se acuerda, o porque algo lo comprueba?*

## Pasos
1. Recoge las reglas de `CLAUDE.md`, `AGENTS.md`, `.claude/rules/`, `.claude/settings.json` (permisos y hooks) y CI (`.github/workflows/`).
2. Clasifica cada regla:
   - **Petición**: solo texto, y el agente decide en cada turno.
   - **Guardarraíl**: un mecanismo que se ejecuta siempre y puede detener el proceso.
3. Para cada petición, evalúa su criticidad: qué pasa el día que no se cumple, y si se notaría.
4. Para las críticas, propone el mecanismo y dónde vive:
   - **Permiso** (`settings.json` deny/allow): acciones prohibidas.
   - **Hook** local (PreToolUse/PostToolUse/Stop): comprobaciones en el momento.
   - **CI** (pipeline o revisor automático en el PR): lo que debe cumplirse antes de integrar.
5. Estima el ruido. Un guardarraíl que avisa constantemente acaba ignorado: propone umbrales o limita su alcance.
6. Estima el coste: tiempo de máquina y tokens si usa un modelo.

## Formato de salida
| Regla | Dónde está | Tipo actual | Criticidad | Mecanismo propuesto | Dónde vive | Riesgo de ruido | Coste |

## Límites
- Solo propone. Para crear hooks o permisos, usa la skill `update-config` con la aprobación del usuario.
- No automatiza lo que ya genera una señal inmediata: automatiza lo que podría pasar desapercibido.
