# RaízA3 — backend (Spring Boot 3 · Java 21)

Monolito modular con **Clean Architecture (hexagonal)** y **DDD**, según la sección 2 de la
documentación: [`docs/entrega-1/2-arquitectura-del-sistema.md`](../docs/entrega-1/2-arquitectura-del-sistema.md).

## Comandos

```powershell
mvn test                          # 39 tests, sin red ni base de datos
mvn spring-boot:run "-Dspring-boot.run.profiles=demo"
mvn test -Dtest=ArquitecturaTest  # solo la verificación de límites entre módulos
mvn test -Dtest=InformeA3Test     # solo las reglas del método A3
mvn test '-Dtest=InformeA3Test$HaciaAnalisis#nombreDelMetodo'   # un solo caso
```

📘 Dos detalles de esos comandos que no son caprichos:

- **Las comillas en PowerShell.** Sin ellas, PowerShell parte `-Dspring-boot.run.profiles=demo`
  en el primer punto y Maven recibe dos argumentos sin sentido. En el último van comillas
  simples para que PowerShell no tome `$HaciaAnalisis` como una variable.
- **El `$HaciaAnalisis`.** `InformeA3Test` agrupa sus casos en clases `@Nested` (`Creacion`,
  `HaciaAnalisis`, `HaciaImplementacion`, `FacilitadorYCierre`, `OtrasReglas`). Si se pide
  `InformeA3Test#metodo` sin el grupo, Maven no encuentra el método, corre **0 tests y dice
  `BUILD SUCCESS`**: parece que pasó y no se probó nada.

La app arranca en http://localhost:8080 sin PostgreSQL y sin API key: los adaptadores de
persistencia son en memoria y el proveedor de LLM es el simulado (ADR-003).

## Los cuatro módulos

```
uy.raiza3
├── compartido/      Tipos base, errores (problem+json), UsuarioActual.   Módulo ABIERTO
├── identidad/       Usuarios, equipos, membresías, invitaciones.         Depende de: —
├── informes/        Agregado InformeA3 y reglas PDCA.                    Depende de: identidad
├── coach/           Revisión con IA (solo sugiere).                      Depende de: informes (lectura)
└── conocimiento/    Embeddings y A3 similares (P3).                      Escucha: InformeGuardado
```

Cada módulo tiene las mismas cuatro capas, y las flechas de dependencia apuntan siempre hacia
adentro:

| Capa | Contiene | Puede depender de |
|---|---|---|
| `dominio` | Entidades, value objects, agregados, reglas, eventos. **Java puro: sin Spring, sin JPA** | nada |
| `aplicacion` | Casos de uso + **puertos** (interfaces) + DTOs | dominio |
| `infraestructura` | **Adaptadores**: repositorios, LLM, seguridad, lectura de configuración | aplicacion, dominio |
| `web` | Controladores REST, validación de entrada | aplicacion |

**Los límites no se cuidan con disciplina: los verifica `ArquitecturaTest`** con Spring Modulith.
Si coach importa el dominio de informes, o si aparece un ciclo, el build falla. Ese test ya
encontró un problema real durante la construcción: el puerto `UsuarioActual` estaba dentro de
`identidad` y lo necesitaban tres módulos; está documentado en el javadoc de la clase, en
`compartido/seguridad/`.

## Por dónde empezar a leer

1. `informes/dominio/InformeA3.java` — el agregado. Todas las reglas del método están acá, y en
   particular `avanzarA`, que devuelve **la lista completa** de faltantes y no el primer error.
2. `ArquitecturaTest.java` — lo que sostiene todo lo demás.
3. `coach/aplicacion/casosdeuso/RevisarSeccion.java` — el caso de uso más complejo: ocho pasos,
   seis puertos, cero reglas de negocio propias.
4. `RevisarSeccionTest.java` — cómo se testea una integración con un LLM sin red ni costo.

## Qué está y qué falta

| | Estado |
|---|---|
| Dominio completo con las reglas del método A3 | ✅ |
| Puertos, casos de uso y los 25 endpoints de la especificación | ✅ |
| Errores como problem+json (RFC 9457), bloqueo optimista, autorización por objeto | ✅ |
| Rubros como `.yml`, prompts versionados, esquema JSON de salida | ✅ |
| `ProveedorLlmSimulado` + límite de uso + caché por hash de contenido | ✅ |
| Migración Flyway con el esquema completo | ✅ escrita, ⏳ sin ejecutar |
| Adaptadores JPA (hoy: en memoria) | ⏳ entrega 2 |
| `ProveedorLlmSpringAi`, Spring Security, set de evaluación del coach | ⏳ entrega 2 |
| Módulo conocimiento con pgvector | ⏳ entrega 3 (P3) |

Los `⏳ ENTREGA 2` están marcados en el código, en el lugar exacto donde va cada cosa.
