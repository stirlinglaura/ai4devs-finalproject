---
name: data-egress-guard
description: Revisa qué datos salen del sistema hacia LLMs, proveedores, logs o trazas, decide cuáles deben bloquearse, propone un control automático que bloquee y deje rastro, y produce un análisis de amenazas fechado contra un catálogo público. Úsala si el proyecto usa LLMs o datos personales, o cuando el usuario diga "privacidad", "datos personales", "RGPD", "¿puedo mandar esto al modelo?", "AI Act". Basada en el Módulo 9 de AI4Devs.
---

# data-egress-guard — un prompt es una transferencia de datos (Módulo 9)

## Pasos
1. **Inventario de salidas**: llamadas a LLMs y APIs externas, logs, trazas de error, analítica y herramientas de soporte.
2. **Por cada dato que sale**, responde:
   - ¿Identifica a una persona, directa o indirectamente? ¿Es de una categoría especial (salud, etc.)?
   - ¿Con qué finalidad se envía?
   - ¿Quién lo recibe y con qué rol (responsable o encargado)?
   - Una traza de error puede contener datos personales aunque nadie la haya marcado como confidencial.
3. **Casilla de riesgo por uso**: clasifica el sistema según lo que hace sobre las personas (interactúa con ellas, genera contenido, decide su acceso a empleo, crédito o seguros), no según la tecnología. Usa la UE como referencia e indica qué comprobar en otra jurisdicción.
4. **Control automático** para lo que no debe salir:
   - Filtro o redacción antes del envío (en código o en un hook).
   - Cuando bloquea, **deja rastro**: qué, cuándo, por qué vía.
5. **Análisis de amenazas fechado** contra un catálogo público, por ejemplo OWASP Top 10 for LLM Applications. Riesgo a riesgo: qué se revisó en este sistema, qué se decidió y la evidencia. Incluye la inyección indirecta: el ataque entra por lo que el agente lee.

## Formato de salida
- Tabla de egresos: `Dato | Vía | Identifica persona | Finalidad | Receptor | Decisión (permitir/redactar/bloquear)`.
- `docs/threat-analysis-AAAA-MM-DD.md`.

## Límites
- No es asesoramiento legal: señala qué validar con quien corresponda.
- Para un modelado de amenazas general de seguridad, usa `claude-security:threat-model`; esta skill se centra en datos y privacidad.
