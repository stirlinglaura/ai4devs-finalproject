# Registro de IA — RaízA3

Cómo se usó la IA en cada fase del proyecto: qué herramientas y modelos, qué contexto se les dio, los prompts más relevantes y, sobre todo, **qué decidió una persona** cuando la propuesta de la IA no servía tal cual.

> Las celdas marcadas con ⏳ se completan a medida que avanza el proyecto. El registro original por secciones de la entrega 1 está al final, como [anexo](#anexo-registro-por-secciones-historial).

## Índice

1. [Herramientas por fase](#1-herramientas-por-fase)
2. [Modelos](#2-modelos)
3. [Contexto avanzado](#3-contexto-avanzado)
4. [Prompts clave](#4-prompts-clave)
5. [Criterio humano](#5-criterio-humano)
6. [Anexo: registro por secciones (historial)](#anexo-registro-por-secciones-historial)

---

## 1. Herramientas por fase

| Fase | Herramienta | Para qué |
|---|---|---|
| Exploración | ⏳ | Prototipo inicial en .NET 8 + React, descartado después (ver [Criterio humano](#5-criterio-humano)) |
| Especificación | Claude (chat, proyecto LidrAI) | Documentación 0–6, historias de usuario, tickets, ADRs y plan de entrega |
| Código | Claude Code (extensión de VS Code) | Backend y frontend, refactors, verificación del contrato de la API |
| Revisión | Claude Code con la skill `adversarial-reviewer` y el subagente del mismo nombre | Intentar romper cada cambio contra su spec antes de darlo por terminado |
| Git y documentación | Claude Code con las skills `commit` y `living-docs` | Commits convencionales y documentación sincronizada con el código |

## 2. Modelos

| Modelo | Uso | Por qué |
|---|---|---|
| ⏳ | Especificación y arquitectura (chat) | ⏳ |
| Claude Opus 5.5 | Código, refactors y revisión en Claude Code | Trabajo de varios pasos sobre el repositorio: leer, cambiar, correr tests y verificar |
| ⏳ (modelo económico, se elige en la entrega 2) | Coach IA en producción | Costo por revisión: el objetivo de operación es USD 5–15/mes |
| `ProveedorLlmSimulado` (sin modelo) | Coach en modo demo, tests y CI | Determinista, sin red ni costo (ADR-003) |

## 3. Contexto avanzado

Qué contexto recibe el agente para trabajar sin que haya que explicarle el proyecto cada vez, y qué se comprueba automáticamente en vez de pedirlo.

| Archivo | Qué contiene | Por qué |
|---|---|---|
| `CLAUDE.md` | Comandos reales de esta máquina, arquitectura por módulos y capas, reglas del método A3, las tres copias de la documentación | Evita errores fáciles: por ejemplo, que `make` no está instalado, o que un cambio en una sección va en dos archivos |
| `AGENTS.md` | Comportamiento del **producto**: qué revisa el coach, su catálogo de observaciones, qué pasa si el modelo responde fuera del esquema | Separa cómo se comporta el coach de cómo trabaja Claude Code |
| `.claude/skills/` (13 skills) | Flujos repetibles: `tdd-red-first`, `spec-writer`, `adversarial-reviewer`, `living-docs`, `commit`, `ai4devs-delivery-check`, `db-change-safety`, `data-egress-guard`, entre otras | Cada flujo se escribe una vez y se invoca por nombre, en lugar de redactar el pedido de nuevo en cada sesión |
| `.claude/agents/` (4 subagentes) | `test-writer` (escribe solo tests, nunca implementación), `adversarial-reviewer`, `codebase-auditor`, `eval-runner` | Contexto limpio y una sola responsabilidad: quien escribe el test no ve la implementación |
| `.claude/settings.json` | Hook que corre Prettier sobre cada archivo del frontend que edita Claude | Una regla que se **comprueba**, no que se pide: el formato no depende de que el agente se acuerde |
| `backend/src/main/resources/prompts/*.v1.st` | Prompts del coach por sección: `situacion-actual`, `objetivo`, `causa-raiz` | Versionados como archivos (ADR-006): cambiar un prompt es crear `v2`, porque cada revisión guarda qué versión usó |
| `ArquitecturaTest` + `openspec/verificar.py` | Límites entre módulos verificados con Spring Modulith; contrato de la API comparado con los controladores | El agente puede equivocarse con las dependencias o las rutas: el build y el verificador lo detectan |

## 4. Prompts clave

### P1 · Diseño del producto

**Herramienta:** ⏳

> DISENA UN PROYECTO PARA COMPLETAR UN FORMULARIO lean A3 https://www.lean.org/lexicon-terms/a3-report/ para calidad de software considerando https://mtp.global/es/blog/quality-assurance/prevencion-de-defectos-en-el-aseguramiento-de-la-calidad-del-software/ Amigable, y que sea innovador y facilite el análisis de causas. Debe completarse en una web con registro y acceso para equipos. Considera opciones innovadoras, geniales, fáciles

**Resultado:** asistente de 7 pasos, 5 porqués con evidencia, Ishikawa con arrastrar y soltar, copiloto socrático, modo "sin culpables", 4 roles, invitaciones por correo y edición simultánea.

**Qué cambié:** me quedé con el núcleo del método (7 secciones, 5 porqués, Ishikawa, coach) y saqué del MVP la edición simultánea, el arrastrar y soltar y las invitaciones por correo. Los 4 roles quedaron en 2 (autor y facilitador, por A3).

### P2 · Ampliación a otros rubros y a no conformidades ISO

**Herramienta:** ⏳

> Actualiza la ficha del proyecto para que el proyecto sirva para analizar causas de distintos rubros, gestión, iso por ejemplo

**Resultado:** presets de rubro con sus categorías de Ishikawa y un segundo tipo de A3 para no conformidades.

**Qué cambié:** los rubros pasaron a ser **datos** y no código (ADR-010), y la No conformidad quedó en el mismo agregado que el A3 de mejora (ADR-011), en vez de un modelo aparte.

### P3 · Revisión de calidad del prototipo

**Herramienta:** ⏳

> Como mejor QA Revisa el proyecto buscando fallas y listalas al final

**Resultado:** ⏳

**Qué cambié:** ⏳

### P4 · Dominio con TDD

⏳ Entrega 2: implementación de `InformeA3` y sus reglas con la skill `tdd-red-first`.

### P5 · Coach y esquema JSON

⏳ Entrega 2: adaptador real del proveedor de IA y set de evaluación del coach.

## 5. Criterio humano

| Qué propuso la IA | Qué ajusté | Por qué |
|---|---|---|
| Stack .NET 8 + SQLite + SignalR, con edición simultánea | Java 21 + Spring Boot 3 + PostgreSQL con pgvector, sin colaboración en tiempo real | Continuidad: el prototipo original ya era Java 21 + Spring Boot. La versión .NET fue una exploración, y volví a lo que ya estaba probado |
| Invitaciones por correo con enlace firmado | Invitación por código | ⏳ |
| Componentes con MUI "para no invertir horas en diseño visual" (documentación de la entrega 1) | CSS propio y ADR-012 | Las pantallas del MVP ya estaban hechas con CSS propio: migrarlas costaba horas sin agregar funcionalidad |
| React Hook Form con "validación equivalente a la del backend" y carga diferida por ruta (documentación de la entrega 1) | Eliminé las dos promesas y registré el ADR-013 | No se usan por ahora: ninguna de las dos estaba en el código. Además, duplicar la validación contradice la regla de no reimplementar en el frontend lo que calcula el dominio, y con 5 rutas partir el bundle no tiene ganancia medible. Se incorporan si hacen falta |
| Plan de entrega del 13 de diciembre: "todavía no hay código en el repo" | Verifiqué contra git antes de seguir el plan: el código existía, pero en un commit local sin subir y con la rama separada de GitHub | Si seguía el plan al pie de la letra, iba a rehacer trabajo ya hecho. Lo subí a una rama nueva, `feature/entrega-2-lst`, sin tocar la rama ya entregada |
| La documentación de la entrega 1 listaba JPA, Spring Security y Spring AI en el stack | Columna **Estado** en la tabla del stack: ✅ en el código, ⏳ entrega 2, 📋 entrega final | Esas dependencias están comentadas en el `pom.xml`: la documentación no puede prometer lo que el código todavía no tiene |

---

## Anexo: registro por secciones (historial)

Registro original de la entrega 1, organizado por las secciones de la documentación. Se conserva tal como se usó.

> Detalla en esta sección los prompts principales utilizados durante la creación del proyecto, que justifiquen el uso de asistentes de código en todas las fases del ciclo de vida del desarrollo. Esperamos un máximo de 3 por sección, principalmente los de creación inicial o  los de corrección o adición de funcionalidades que consideres más relevantes.
Puedes añadir adicionalmente la conversación completa como link o archivo adjunto si así lo consideras

<!-- Conversación completa (opcional): pegar aquí el enlace o indicar el archivo adjunto -->

### 1. Descripción general del producto

**Prompt 1:**

DISENA UN PROYECTO PARA COMPLETAR UN FORMULARIO lean A3 https://www.lean.org/lexicon-terms/a3-report/para calidad de software considerando https://mtp.global/es/blog/quality-assurance/prevencion-de-defectos-en-el-aseguramiento-de-la-calidad-del-software/ Amigable, y que sea innovador y facilite el análisis de causas. Debe completarse en una web con registro y acceso para equipos. Considera opciones innovadoras, geniales, fáciles

resp (lo que tiene la app):

- Informe A3 en un asistente de 7 pasos: contexto, defecto, meta, causa raíz, contramedidas, plan de acciones y seguimiento.
- Escalera de 5 Porqués con enlace de evidencia.
- Tablero Ishikawa con arrastrar y soltar.
- Semáforo de causa raíz.
- Copiloto socrático (sugiere una pregunta).
- Modo "sin culpables" (avisa si el texto culpa a una persona).
- Revisión del coach, seguimiento a 30/60 días y vista A3 de una hoja imprimible en PDF.
- Registro, login y equipos con roles Propietaria/o, Coach, Miembro y Observador/a.
- Invitaciones por enlace y por correo.
- Edición simultánea con presencia y avisos de cambios.

**Prompt 2:** comparación de las dos ideas finalistas para decidir.

analiza y compara raizA3 y ruraMarket incluyendo valoración respecto a objetivos del curso y nivel de dificultad, impacto, etc
RaizA3:  DISENA UN PROYECTO PARA COMPLETAR UN FORMULARIO lean A3 https://www.lean.org/lexicon-terms/a3-report/para distintos rubros
 Amigable, y que sea  innovador y facilite el análisis de causas.
Debe completarse en una web con registro y acceso para equipos. Considera opciones innovadoras, geniales, fáciles

**Prompt 3:** ampliación a otros rubros y a no conformidades ISO.

Actualiza la ficha del proyecto para que el proyecto sirva para analizar causas de distintos rubros, gestión, iso por ejemplo


---

### 2. Arquitectura del Sistema

> **Aclaración:** algunos prompts y respuestas de esta sección corresponden a la **exploración inicial**, un prototipo en .NET 8 con SQLite, SignalR, PBKDF2 e invitaciones por email. El diseño final de RaízA3 usa **Java 21 + Spring Boot 3, PostgreSQL + pgvector, BCrypt e invitaciones por código**, como se documenta en `readme.md` y en `docs/entrega-1/`. Los prompts se conservan tal como se usaron.

#### **2.1. Diagrama de arquitectura:**

**Prompt 1:**

Backend	.NET 8, Minimal APIs, EF Core 8 (SQLite ), JWT
Frontend	React, TypeScript estricto, Vite, Bootstrap, @dnd-kit (Ishikawa), @microsoft/signalr
Pruebas	xUnit (Domain, Application, Infrastructure, Api) y pruebas de extremo a extremo con Playwright
clean arquitecture, DDD

resp (resumen): Clean Architecture y DDD con `A3Report` como agregado raíz, SignalR para la colaboración y JWT para la autenticación.

**Prompt 2:**

Esqueleto de código (solución .NET con DDD + React) con el módulo de A3 y los 5 Porqués
paso a paso y con comentarios agregados

resp: ¡Vamos con el esqueleto! Voy a armar una solución .NET 8 (DDD + Clean Architecture, multi-tenant) más un frontend React, con una guía paso a paso y comentarios educativos en cada archivo. Primero reviso qué herramientas hay disponibles para poder compilar y verificar.

**Prompt 3:**

Explica aso a paso la arquitectura utilizada con fundamento. Verificable  sin inventar . De manera objetiva y didáctica. Arma diagrama uml mermaid

#### **2.2. Descripción de componentes principales:**

**Funcionalidades del producto (extracto del README):**

- Cuentas y equipos: registro, login y equipos separados por cliente, con roles Propietaria/o, Coach, Miembro y Observador/a.
- Informe A3 completo: asistente de 7 pasos, vista de una hoja imprimible como PDF y flujo de revisión del coach.
- Análisis de causa raíz: escalera de 5 Porqués con evidencia, tablero Ishikawa y semáforo de causa raíz.

**Prompt 1:**

Sigue con invitación y luego con edición simultánea

resp (extracto del flujo de invitaciones):

- La persona propietaria escribe un email, elige el rol y genera un enlace.
- Quien lo recibe lo abre; si no tiene cuenta, se registra, y la app lo devuelve solo al enlace para aceptar.
- La invitación vence a los 7 días y se puede usar una sola vez.
- Solo sirve para el email invitado, así que un enlace filtrado no lo puede usar otra persona.
- La base guarda solo el hash del token, y el enlace completo se muestra una única vez.
**Prompt 2:**



**Prompt 3:**


#### **2.3. Descripción de alto nivel del proyecto y estructura de ficheros**

**Prompt 1:**

raizA3,  alcance y funcionalidades y arquitectura

**Prompt 2:**


**Prompt 3:**



#### **2.4. Infraestructura y despliegue**

**Prompt 1:**


**Prompt 2:**


#### **2.5. Seguridad**

**Prompt 1:**

agrwgaria analogia a esto :Seguridad Robusta

* OWASP LLM Top 10 mitigado completamente
* Validación de inputs con Pydantic
* Sanitización de outputs para prevenir inyección de contenido
* Secrets management con Google Secret Manager

⚡ Performance Optimizada

* Cache inteligente para respuestas frecuentes
* Latencia < 2 segundos end-to-end
* Throughput 30-50 requests/minuto
* Costos optimizados ($6-17/mes)

resp (seguridad de RaízA3):

- Contraseñas con PBKDF2 con sal y JWT.
- Invitaciones con token de un solo uso, atadas a un email, de las que solo se guarda el hash.
- Multi-tenancy: respuesta 404 para recursos ajenos.
- Validación de entradas en el dominio (longitudes, valores válidos, enlaces solo `http`/`https`).
- Escape de HTML en los correos.
- Límite de 10 peticiones por minuto en registro y login; HSTS y cabeceras seguras.
- Secretos por variables de entorno (clave JWT, contraseña SMTP).

**Prompt 2:**


**Prompt 3:**



#### **2.6. Tests**

**Prompt 1:**

planifica el proyecto  sin considerar el ejemplo 1, incluye tests en el mvp.

**Prompt 2:**

Como mejor QA Revisa el proyecto buscando fallas y listalas al final

**Prompt 3:**

Corrijo los tests y genera un Word con n arquitectura

---

### 3. Modelo de Datos

**Prompt 1:**

Sigue con invitación y luego con edición simultánea

**Prompt 2:**

Las migraciones

---

### 4. Especificación de la API

**Prompt 1:**

Al ishikawa de arrastrar y soltar

**Prompt 2:**

Sigue con invitación y luego con edición simultánea

**Prompt 3:**

Como mejor QA Revisa el proyecto buscando fallas y listalas al final

---

### 5. Historias de Usuario

**Prompt 1:**

"Como [rol], quiero [acción], para [beneficio]" con criterios de aceptación Dado/Cuando/Entonces, basadas en las funcionalidades definidas

**Prompt 2:**

completa los siguientes puntos con el proyecto desarrrollado RaizA3

**Prompt 3:**

realiza esquema con los casos de uso y funcionalidades de la app

---

### 6. Tickets de Trabajo

**Prompt 1:**



**Prompt 2:**


---

### 7. Pull Requests

**Prompt 1:**


**Prompt 2:**

**Prompt 3:**

