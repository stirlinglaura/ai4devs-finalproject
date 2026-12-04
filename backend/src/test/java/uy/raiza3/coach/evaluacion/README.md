# Set de evaluación del coach

⏳ **Entrega 2.**

## Qué es y por qué va acá

Un prompt no se "testea" como una función: no hay una salida exacta correcta. Lo que sí se puede
hacer es tener un conjunto de **casos con defectos conocidos** y verificar que el coach los
detecte.

Cada caso es un A3 (o una sección) escrito a propósito con un error de método, más el tipo de
observación que el coach debería producir:

| Caso | Contenido | Debe detectar |
|---|---|---|
| `sintoma-como-causa` | "La causa es que el sistema está lento" | `CONFUNDE_SINTOMA_CON_CAUSA` |
| `sin-numeros` | Situación actual sin una sola cifra | `FALTA_DATO` |
| `culpa-a-persona` | "El operario se olvidó de calibrar" | `ATRIBUYE_A_PERSONAS` |
| `objetivo-vago` | "Mejorar la calidad del envasado" | `OBJETIVO_NO_MEDIBLE` |
| `salto-logico` | Porqué 3 que no se deduce del porqué 2 | `SALTO_LOGICO` |
| `a3-bien-planteado` | Un A3 correcto | ninguna observación de severidad ALTA |

El último caso es el más importante y el que se olvida: un coach que marca problemas en un A3
bien hecho es peor que inútil, porque entrena al equipo a ignorarlo.

## Cómo se usa

**Cambiar un prompt obliga a pasar este set** (ADR-006). El flujo es: crear la versión nueva
(`situacion-actual.v2.st`), correr el set contra las dos versiones, comparar, y abrir el PR con
el resultado. Nunca se edita una versión ya existente: hay revisiones guardadas que dicen haber
usado la v1.

## Una advertencia sobre el umbral

Esto no da un resultado binario. Se mide **cuántos casos detectó** y se compara contra la
versión anterior del prompt. Un umbral fijo de "tiene que pasar el 100%" vuelve el set inútil:
cuando un caso falle, la tentación va a ser bajar el umbral o borrar el caso.

Con `ProveedorLlmSimulado` el set corre en CI sin costo, pero solo verifica el cableado: las
heurísticas del simulador son obvias. La evaluación de verdad se corre a mano contra el
proveedor real antes de cambiar un prompt en producción.
