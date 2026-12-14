---
name: living-docs
description: Regenera desde el código los artefactos de documentación viva (diagrama de arquitectura, contrato OpenAPI, README) y registra ADRs solo para decisiones que el usuario tomó de verdad. Úsala tras cambios de API o arquitectura, antes de una entrega, o cuando el usuario diga "actualiza la documentación", "genera el OpenAPI", "diagrama de arquitectura", "escribe un ADR". Basada en el Módulo 4 de AI4Devs.
---

# living-docs — tres se generan, uno se decide (Módulo 4)

| Artefacto | Origen | Cómo |
|-----------|--------|------|
| Diagrama de arquitectura | Se **genera** | Desde la estructura real: módulos, servicios, BD, integraciones. Mermaid en Markdown. |
| Contrato de la API (OpenAPI) | Se **genera** | Desde las rutas, los validadores y los DTOs del código, o con el generador del framework. |
| README | Se **genera** | Instalación, variables (`.env.example`), seed y cómo ejecutar los tests, extraídos de los scripts reales. |
| ADR | Se **decide** | Solo con la decisión, las alternativas y el porqué que aporta el usuario. |

## Pasos
1. Detecta qué cambió desde la última regeneración (`git diff`) y qué artefactos están afectados.
2. Regenera los tres artefactos generables **a partir del código**, nunca de memoria. Señala las diferencias con la versión anterior.
3. Si el cambio implica una decisión de diseño, pregunta al usuario:
   - qué se decidió
   - qué alternativas se descartaron
   - por qué
4. Solo con esas respuestas escribe `docs/adr/NNNN-titulo.md` (Contexto, Decisión, Alternativas, Consecuencias).

## Regla crítica
**Nunca inventes la justificación de un ADR.** Si el usuario no ha decidido, escribe "Decisión pendiente" y lista las preguntas. Una justificación convincente de algo que nadie decidió es peor que no tener ADR.

## Límites
- Generar no es lo mismo que ser útil: indica qué sección merece que alguien la lea.
- Para automatizar la regeneración (hook o CI), usa `guardrail-auditor`.
