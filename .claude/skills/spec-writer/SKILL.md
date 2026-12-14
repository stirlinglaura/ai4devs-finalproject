---
name: spec-writer
description: Convierte una idea difusa en un documento de producto (alcance y no-alcance explícitos) y lo baja a historias de usuario con criterios de aceptación observables; luego lo agujerea. Úsala al definir el MVP (Entrega 1 del proyecto final AI4Devs), al empezar una feature nueva, o cuando el usuario diga "escribe la spec", "historias de usuario", "criterios de aceptación" o "PRD". Basada en el Módulo 2 (SDD) de AI4Devs.
---

# spec-writer — de idea a plano (Módulo 2, SDD)

La spec es la memoria que el modelo no tiene. Se escribe para que quien ejecute el trabajo, sea persona o agente, no tenga que adivinar nada.

## Antes de empezar: ¿hace falta?
Pregunta: *¿este cambio va a tener que entenderlo alguien dentro de tres meses?* Si es un ajuste desechable, dilo y propone ir directo (plan → aprobar → iterar) sin spec formal.

## Pasos
1. **Problema y usuario.** Pregunta, no supongas:
   - qué problema se resuelve y para quién
   - qué introduce el usuario
   - qué le devuelve el sistema
2. **Documento de producto** (`docs/producto.md` o la sección 1 del `readme.md` del proyecto final):
   - Objetivo y valor.
   - **Alcance**: 3–5 funcionalidades must-have, más 1–2 should-have opcionales.
   - **No-alcance**: lista explícita de lo que NO se hace, tan concreta como el alcance.
3. **Bajar de zoom**: cada funcionalidad se convierte en una historia de usuario `Como <rol> quiero <acción> para <beneficio>`.
4. **Criterios de aceptación**, escritos como reglas de negocio observables (Dado / Cuando / Entonces):
   - Prueba de una línea: *si el resultado no se puede observar sin abrir el código, todavía no es un criterio.*
   - El criterio no lleva endpoints, códigos HTTP ni nombres de campos; el detalle técnico va al ticket.
5. **Tickets** por historia (backend, frontend, BD), cada uno con su definición de terminado y con referencia a sus criterios.
6. **Agujerear**: actúa como lector hostil de lo escrito y lista:
   - ambigüedades
   - casos límite no cubiertos
   - contradicciones entre alcance y no-alcance
   - criterios no observables

   Presenta la lista al usuario para que decida. No la "arregles" por tu cuenta.

## Formato de salida
- Documento de producto en Markdown.
- Tabla de historias: `ID | Historia | Criterios (CA-n) | Prioridad`.
- Sección "Huecos detectados" con lo encontrado en el paso 6.

## Límites
- No inventa requisitos: lo que el usuario no ha decidido queda como pregunta abierta.
- No escribe código ni tests.
