---
name: ai4devs-delivery-check
description: Revisa si el repositorio del proyecto final de AI4Devs cumple el checklist de una entrega (1, 2 o final) antes de crear la rama y enviar el Typeform. Úsala cuando el usuario diga "revisa la entrega", "¿estoy listo para entregar?", "checklist entrega N", o antes de crear ramas feature/entrega-N-*.
---

# ai4devs-delivery-check — checklist de entregas del Proyecto Final

La fuente de verdad es la Lección 1 "Introducción y Reglas del Proyecto Final" en training.lidr.co. Si algo de esta skill contradice esa lección, manda la lección; avisa al usuario.

## Pasos
1. Si no está claro qué entrega se revisa (1, 2 o final), pregúntalo.
2. Localiza `readme.md` y `prompts.md` del proyecto final.
3. Recorre el checklist. Es acumulativo: cada entrega incluye las anteriores. Marca cada punto con ✅ / ⚠️ / ❌ y su evidencia (archivo y sección).

### Entrega 1 — Documentación (0% código)
- [ ] Ficha del proyecto completa (sección 0).
- [ ] Descripción general: objetivo y 3–5 funcionalidades must-have.
- [ ] Arquitectura: diagrama y componentes.
- [ ] Modelo de datos.
- [ ] Especificación de la API.
- [ ] Historias de usuario y tickets (backend, frontend, BD).
- [ ] Stack tecnológico.
- [ ] `prompts.md` con el registro inicial.
- [ ] **Contenido propio**: no queda ningún texto guía de la plantilla (las líneas `> ...` de instrucciones) sin reemplazar.
- [ ] IA usada o planificada en al menos 4 de las 6 fases: análisis, diseño, implementación, pruebas, despliegue y mantenimiento.
- [ ] Coherencia: arquitectura, modelo de datos, API y tickets encajan entre sí.

### Entrega 2 — Código funcional
- [ ] Scaffolds de la arquitectura conectados.
- [ ] Al menos 1 funcionalidad operativa de extremo a extremo.

### Entrega final
- [ ] 3–5 funcionalidades 100% operativas.
- [ ] Tests unitarios, de integración y al menos 1 E2E del flujo principal.
- [ ] Evidencia de funcionamiento: URL, video de 2–3 min o acceso con credenciales de prueba.
- [ ] Readme con instalación, seed, `.env.example` (con las variables vacías) y docker-compose si aplica.
- [ ] Ningún secreto real en el repo: busca claves, tokens y archivos `.env` versionados.

### prompts.md (todas las entregas)
- [ ] Herramientas por fase y modelos usados, con para qué.
- [ ] Contexto avanzado: skills, rules, subagentes, CLAUDE.md.
- [ ] 3–5 prompts clave agrupados por fase.
- [ ] Criterio humano: ajustes manuales sobre la salida de la IA.

### Rama
- Entrega 1: `feature/entrega-1-<iniciales>`.
- Entrega 2: `feature/entrega-2-<iniciales>`.
- Final: `final-project-<iniciales>`.
- Las iniciales van en minúsculas. La rama parte del estado más reciente e incluye las entregas anteriores.

4. Resume: bloqueantes (❌), mejoras (⚠️) y siguiente paso.

## Límites
- **No** crea ramas, no hace commit ni push y no rellena el Typeform: indica al usuario que lo haga.
- La entrega es rama + Typeform; no se abre Pull Request.
