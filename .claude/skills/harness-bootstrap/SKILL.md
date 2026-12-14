---
name: harness-bootstrap
description: Crea o cura el harness de un repositorio para que un agente sepa conducirlo sin que se lo expliquen cada vez - CLAUDE.md denso y corto, permisos, comprobaciones automáticas - revisando los tres pilares (prompt, contexto, harness). Úsala al iniciar el repo del proyecto final o cuando el usuario diga "monta el harness", "mejora el CLAUDE.md", "configura el agente para este repo". Basada en el Módulo 1 de AI4Devs.
---

# harness-bootstrap — tres pilares co-iguales (Módulo 1)

El modelo ya no es el cuello de botella; el margen está en lo que lo rodea. Más contexto no es mejor contexto: importa la densidad.

## Pasos
1. **Explora el repo**: stack, comandos reales (build, test, lint, run), estructura y convenciones visibles.
2. **CLAUDE.md** (o AGENTS.md), corto y denso:
   - Qué es el proyecto, en 2–3 líneas.
   - Comandos exactos para instalar, ejecutar y testear.
   - Convenciones que el código no deja claras.
   - Prohibiciones explícitas.
   - Punteros a las specs (`docs/`) en vez de copiar su contenido.
   - Cada línea debe cambiar el comportamiento del agente. Si no, fuera.
3. **Permisos** (`.claude/settings.json`): qué puede hacer sin preguntar y qué está denegado (secretos, push, borrados).
4. **Comprobaciones automáticas**: hooks para lint, formato y tests rápidos donde toque. Coordina con `guardrail-auditor` y aplícalos con `update-config` tras la aprobación del usuario.
5. **Curación de contexto**: identifica qué no debe cargarse siempre (docs largos, generados) y muévelo a skills o archivos referenciados.
6. **Revisión de los tres pilares**: un pilar flojo no se compensa con los otros dos. Indica cuál es el más débil.

## Límites
- Todo se versiona en el repo. No toques la configuración global del usuario sin pedirlo.
- Para medir si una regla aporta valor, usa `harness-eval`.
