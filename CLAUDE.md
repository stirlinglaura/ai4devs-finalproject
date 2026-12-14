# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Qué es este repositorio

**RaízA3**: aplicación web para resolver problemas con el método **A3 Lean**, con un coach de
IA que revisa el método (no el contenido). Es el proyecto final de AI4Devs, y el repositorio
contiene **la entrega documental y el código en un solo lugar**.

```
docs/entrega-1/   La especificación: 7 secciones + anexo. El diseño está cerrado acá.
openspec/         El contrato HTTP (OpenAPI) + su verificador.
backend/          Java 21 + Spring Boot 3.3.6 + Spring Modulith. El dominio vive acá.
frontend/         React 18 + TypeScript + Vite + React Query.
AGENTS.md         Comportamiento del PRODUCTO (el coach), no de Claude.
prompts.md        Los prompts usados para generar la entrega. Es material evaluado.
```

Remote: `github.com/stirlinglaura/ai4devs-finalproject`, rama `feature/entrega-1-lst`.

Hitos: entrega 1 (documentación) **3 de diciembre de 2026** — entregada; entrega 2 (código
funcional) **21 de enero de 2027**; entrega final (código + tests + despliegue + `prompts.md`
+ evidencia) **5 de febrero de 2027**.

## Comandos

Hay un `Makefile` con atajos, pero **`make` no está instalado en esta máquina**: usar los
comandos directos de abajo.

### Backend — desde `backend/`

No hay wrapper (`mvnw`): se usa el `mvn` del sistema.

```powershell
mvn test                                        # 39 tests, sin red ni base de datos
mvn spring-boot:run "-Dspring-boot.run.profiles=demo"   # http://localhost:8080
mvn test -Dtest=ArquitecturaTest                # solo los límites entre módulos
mvn test -Dtest=InformeA3Test                   # solo las reglas del método A3
mvn test '-Dtest=InformeA3Test$HaciaAnalisis#nombreDelMetodo'   # un solo caso
```

📘 Las comillas importan en PowerShell: sin ellas parte `-Dspring-boot.run.profiles=demo` en el
primer punto. Y `InformeA3Test` agrupa sus casos en clases `@Nested`: sin `$Grupo` antes del
`#`, Maven corre **0 tests y dice `BUILD SUCCESS`**.

Arranca **sin PostgreSQL y sin API key**: los adaptadores de persistencia son en memoria y el
proveedor de LLM es el simulado (ADR-003). Cuentas del perfil `demo` (contraseña
`raiza3demo`): `ana@raiza3.demo` (autora), `bruno@raiza3.demo` (facilitador),
`carla@raiza3.demo`.

### Frontend — desde `frontend/`

```powershell
npm install
npm run dev          # http://localhost:5173 (espera el backend en 8080)
npm run typecheck    # tsc --noEmit
npm run build        # tsc -b && vite build
```

Si el backend está en otro puerto: `$env:RAIZA3_API="http://localhost:8081"` antes de `npm run dev`.

⚠️ **`npm run build` no corre en esta máquina**: Application Control de Windows bloquea el
binario nativo de Rollup (`@rollup/rollup-win32-x64-msvc`). `npm run typecheck` sí corre y
pasa — usarlo como verificación. No hay tests de frontend todavía.

### Base de datos — desde la raíz

```powershell
Copy-Item .env.example .env     # una sola vez; .env está en .gitignore
docker compose up -d            # PostgreSQL 16 + pgvector en localhost:5432
docker compose down             # apaga y conserva los datos (volumen raiza3_raiza3-pgdata)
docker compose down -v          # apaga y BORRA los datos
```

Requiere Docker Desktop abierto. El perfil `demo` no usa la base: el backend la usa desde T-04
(⏳ entrega 2). `docker compose` lee `.env` solo; Spring no: sus variables van en la terminal o
en la configuración de ejecución. No definir `RAIZA3_JWT_SECRETO` vacía: Spring toma `""` en
lugar del valor por defecto y la app no arranca.

### Contrato de la API

```powershell
python openspec/verificar.py    # valida el YAML y lo compara con los controladores (usa PyYAML)
```

El verificador compara **método HTTP + ruta, con el nombre exacto de cada parámetro de ruta**.
No compara parámetros de query ni esquemas (DTOs). `make api-diff` no sirve todavía: pide `/v3/api-docs`, pero `springdoc` no está en el
`pom.xml` (y la receta tampoco compara nada, solo descarga).

### Hook de formato

`.claude/settings.json` corre Prettier sobre cada archivo de `frontend/` que Claude edita,
**también los `.md`**, con `frontend/.prettierrc` (comillas simples, ancho 110,
`endOfLine: auto`). `src/index.css` queda fuera por `.prettierignore`: su formato compacto se
mantiene a mano. El código existente no se formateó nunca con Prettier, así que la primera
edición de un archivo arrastra reacomodos ajenos al cambio (imports, listas largas): revisar el
diff antes de commitear.

## Arquitectura del backend

Leer `docs/entrega-1/2-arquitectura-del-sistema.md` antes de proponer estructura o dependencias.

**Monolito modular con Clean Architecture (hexagonal) + DDD**, un solo artefacto Maven.
Paquete raíz `uy.raiza3`:

```
compartido/     Tipos base, errores problem+json, UsuarioActual.   Módulo ABIERTO
identidad/      Usuarios, equipos, membresías, invitaciones.       Depende de: —
informes/       Agregado InformeA3 y reglas PDCA.                  Depende de: identidad
coach/          Revisión con IA (solo sugiere).                    Depende de: informes (lectura)
conocimiento/   Embeddings y A3 similares (P3).                    Escucha: InformeGuardado
```

Cuatro capas por módulo, con las flechas siempre hacia adentro: `dominio` (Java puro, sin
Spring ni JPA) → `aplicacion` (casos de uso + **puertos** + DTOs) → `infraestructura`
(adaptadores) y `web` (controladores REST).

- `compartido/dominio/` se subdivide en `excepciones/` (`AccesoDenegado`, `ConflictoDeVersion`,
  `NoEncontrado`, `LimiteDeUsoExcedido`) y `auxiliares/` (`DatosDemo`); los tipos base
  (`RaizAgregado`, `Entidad`, `ReglaA3Incumplida`) siguen en la raíz. Al importar, usar esos
  subpaquetes.
- **Los límites se verifican con un test**, no por disciplina: `ArquitecturaTest` usa Spring
  Modulith `verify()` y el build falla si un módulo toca las clases internas de otro o si
  aparece un ciclo. Es la razón de que haya un solo módulo Maven en lugar de 16 (ADR-001).
- **Un módulo llama a otro solo por su API pública** (`ApiInformes`, `ApiIdentidad`) **o por
  eventos de dominio** (`@ApplicationModuleListener`). `coach` lee de `informes` pero no
  escribe nunca.
- **`InformeA3` es la única puerta para modificar un A3.** `avanzarA(estadoDestino, usuario)`
  devuelve **la lista completa de faltantes** en `ReglaA3Incumplida`, no el primer error — el
  frontend muestra esa lista y no reimplementa la regla.
- Reglas no negociables: ninguna contramedida huérfana (toda contramedida ataca ≥1 causa
  raíz), nadie facilita su propio A3, solo el facilitador cierra; en No conformidad, no se
  analiza sin corrección inmediata ni se cierra sin verificación de eficacia.
- **Un solo agregado para los dos tipos de A3** (ADR-011): `tipo` = `MEJORA` |
  `NO_CONFORMIDAD`; la No conformidad agrega value objects y reglas en los mismos métodos de
  validación, no un modelo paralelo.
- **Los rubros son datos, no código** (ADR-010): `resources/rubros/*.yml` define categorías de
  Ishikawa, plantillas y `contextoCoach`. Agregar un rubro no debe requerir programar.
- **El LLM va detrás del puerto propio `ProveedorLlm`** (ADR-003), hoy con
  `ProveedorLlmSimulado`. El modo demo sin API key no se recorta: garantiza la demo y los
  tests sin red ni costo.
- **Pipeline del coach** (`RevisarSeccion`): caché por hash del contenido (si la sección no
  cambió, devuelve la revisión anterior **sin consumir cupo**) → límite de uso
  (`LimitadorUso` → `LimiteDeUsoExcedido`; hoy es un cupo diario por equipo, y lo decidido es
  por usuario y por minuto más presupuesto mensual: ⏳ T-14) → plantilla vigente de la sección (`resources/prompts/<seccion>.vN.st`,
  versionada como archivo, ADR-006: cambiar un prompt es crear `v2`, no editar `v1`, porque las
  revisiones guardadas registran qué versión usaron) → **enmascarar
  datos personales** (`coach/infraestructura/privacidad/EnmascaradorDatosPersonales`, regex:
  reduce riesgo, no lo elimina) → `ProveedorLlm` devuelve JSON crudo → `ValidadorObservacionesJson`
  lo valida contra `resources/schemas/observaciones.schema.json` (a mano, sin librería). Si el
  JSON no valida se reintenta **una** vez y después se lanza `ReglaA3Incumplida`: nunca se
  devuelven observaciones inventadas ni parciales.
- **Autenticación sin Spring Security todavía:** `FiltroAutenticacion` lee el `Bearer` y deja
  el id en `ContextoUsuario` (ambos en `identidad/infraestructura/seguridad/`);
  `UsuarioActualHttp` es el adaptador del puerto `UsuarioActual` que usan los casos de uso.
  En el frontend el token vive en `localStorage` y un 401 limpia la sesión (`api/cliente.ts`).
- **Errores de API:** Problem Details RFC 9457, sin stack traces (`ManejadorErroresGlobal`).
  Modificaciones de un A3 llevan la `version` leída → `409 Conflict` si hubo cambio concurrente.
- **Autorización por objeto:** cada caso de uso verifica que el usuario sea miembro del equipo
  dueño del A3; toda búsqueda de similares filtra por `equipo_id` en SQL.

Para el comportamiento del coach (prompts, catálogo de observaciones, qué pasa si el modelo
responde cualquier cosa) la referencia es [`AGENTS.md`](AGENTS.md).

Lo que **falta**, marcado en el código como `⏳ ENTREGA 2` en el lugar exacto: adaptadores JPA
reales — hoy todo es en memoria y las dependencias de persistencia están comentadas en
`pom.xml`; `V1__esquema_inicial.sql` está escrita pero sin ejecutar; `ProveedorLlmSpringAi`,
Spring Security y el set de evaluación del coach.

Para leer el backend por primera vez: `informes/dominio/InformeA3.java` → `ArquitecturaTest.java`
→ `coach/aplicacion/casosdeuso/RevisarSeccion.java` → `RevisarSeccionTest.java`.

## Arquitectura del frontend

Sin framework de estilos (`index.css` a mano). Tres decisiones que hay que respetar:

1. **Ninguna regla del método se reimplementa acá.** La pantalla muestra
   `faltantesParaAvanzar`, calculado por el dominio con la misma función que corre al avanzar.
   Duplicar la regla haría que las dos copias se separaran y la pantalla mintiera.
2. **Toda escritura pasa por `useInforme().guardar`** (`compartido/useInforme.ts`): manda la
   `version` leída y mete en caché el A3 completo que devuelve el backend. Ningún componente
   sabe de versiones y no hace falta un GET después de guardar.
3. **Las listas se reemplazan enteras** (`PUT` de la lista completa, no altas/bajas). Más
   tráfico a cambio de eliminar una familia entera de errores de sincronización. Consecuencia:
   el dominio regenera los ids de los hijos, así que la pantalla siempre se redibuja con lo que
   respondió el servidor, nunca con estado local adivinado.

`api/cliente.ts` es el **único** lugar que hace `fetch`; traduce Problem Details a `ErrorApi`.
`api/tipos.ts` está escrito a mano como espejo de los DTO (a futuro: generar desde `openspec/`).

## Idioma del código

El dominio, las tablas y los endpoints están **nombrados en español** (`InformeA3`,
`CadenaPorques`, `CausaRaiz`, `causa_ishikawa`, `/api/informes/{id}/transiciones`). Mantener
ese idioma; no traducir identificadores al inglés.

## Las tres copias de la documentación (el error fácil de cometer)

`README.md` concatena las secciones 0 a 7, y las secciones **0 a 6** existen **también** como
archivo aparte en `docs/entrega-1/`. Son copias, no includes: **cualquier cambio en una de
esas secciones hay que aplicarlo en los dos lugares.** Dos excepciones:

- **Sección 7 (Pull Requests)** vive solo en `README.md` y está vacía; se completa en las
  entregas siguientes.
- **`docs/entrega-1/anexo-casos-de-uso-y-funcionalidades.md`** vive solo como archivo y no
  está en `README.md`.

Si además tocás un endpoint, el cambio llega a **tres** lugares: `openspec/openapi.yaml`,
`docs/entrega-1/4-especificacion-de-la-api.md` y `README.md`. `python openspec/verificar.py`
detecta la parte que puede detectarse sola.

`prompts.md` está con el esqueleto vacío (hasta 3 prompts por sección). Es parte de la entrega
evaluada: si se genera documentación o código con IA, los prompts relevantes van ahí.

## Estilo y comunicación

Todo el material está en español y escrito para alguien que está aprendiendo: comentarios de
código que explican el *por qué* (y a veces el *qué es* — qué es un DTO, qué es un puerto),
guías paso a paso. Los comentarios didácticos se marcan con `📘`. Mantener ese tono.

## Fuera de este repositorio

La carpeta de trabajo que lo contiene tiene además dos prototipos **que no son base de código
a extender**, sino referencia de lo que ya se probó:

- `../a3-root-cause-agent-main/.../A3RootCauseAgent/` — el prototipo original (Java + JS vanilla).
- `../raiza3/raiza3/backend/` y `frontend/` — un prototipo .NET 8 + EF Core + SignalR, en
  **inglés**, con funcionalidad que RaízA3 todavía no tiene (tiempo real, invitaciones por
  correo, Ishikawa con drag & drop). Útil para mirar cómo se resolvió algo; **no** copiar sus
  convenciones de nombres a este repo.
