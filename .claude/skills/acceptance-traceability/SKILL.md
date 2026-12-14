---
name: acceptance-traceability
description: Construye la matriz de trazabilidad criterio de aceptación → tests → estado, y señala criterios sin prueba y tests que no cubren ningún criterio. Úsala al cerrar una historia, antes de la entrega final, o cuando el usuario pregunte "¿qué está probado de verdad?", "trazabilidad", "cobertura de criterios". Basada en los Módulos 4 y 11 de AI4Devs.
---

# acceptance-traceability — "tests verdes ≠ correcto" (Módulo 4)

El verde habla de tu cobertura, no de tu código. Lo que nadie probó sigue sin comprobarse.

## Pasos
1. Extrae todos los criterios de aceptación (CA-n) de las historias: sección 5 del `readme.md`, specs y tickets.
2. Inventaría los tests (unitarios, integración, E2E) y ejecútalos para conocer su estado real. Si hay muchos tests (más de ~30 archivos), delega el inventario en subagentes `codebase-auditor`, uno por carpeta de tests, y trabaja con sus tablas.
3. Empareja cada criterio con los tests que lo verifican:
   - Por referencia explícita: `CA-n` en el nombre o la descripción del test. Márcalo como **explícito**.
   - Si no la hay, leyendo el test. Márcalo como **inferido**.
4. Para cada criterio, comprueba que el test verifica su resultado observable y no solo que "no falla".
5. Señala:
   - ❌ Criterios **sin ningún test**.
   - ⚠️ Criterios cubiertos solo a nivel unitario, sin un test que entre por donde entra el cliente.
   - 🔍 Tests que no cubren ningún criterio: candidatos a eliminar o a convertirse en un criterio nuevo.

## Formato de salida
| CA | Criterio | Tests | Nivel (U/I/E2E) | Estado | Emparejamiento |

Además:
- un resumen `n/m criterios cubiertos`
- la lista priorizada de tests que faltan

## Límites
- El emparejamiento inferido es heurístico: dilo.
- No escribe los tests que faltan; propone usar `tdd-red-first`.
