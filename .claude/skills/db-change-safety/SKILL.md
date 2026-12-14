---
name: db-change-safety
description: Hace que el agente consulte el esquema real de la base de datos antes de proponer consultas o migraciones, verifique resultados que "no dan error" pero pueden estar mal, y acompañe cada migración de su reversión y análisis de pérdida de datos. Úsala en cualquier trabajo de SQL, esquema, migraciones o búsqueda vectorial, o cuando el usuario diga "migración", "consulta SQL", "pgvector", "esquema". Basada en el Módulo 10 de AI4Devs.
---

# db-change-safety — un resultado sin error no es un resultado correcto (Módulo 10)

## Antes de escribir SQL
1. **Lee el esquema real** por una conexión de solo lectura (MCP de BD o `\d`/`information_schema`): tablas, tipos, restricciones e índices. Nunca lo deduzcas solo del código.
2. **Comprueba los valores reales** de las columnas que usarás en un filtro (`SELECT DISTINCT estado ...`). Si inventas una columna, la consulta falla; si inventas un valor, devuelve cero filas en silencio.

## Revisar cada consulta
- [ ] **JOIN**: ¿puede multiplicar filas e inflar sumas o conteos? Compara el conteo antes y después.
- [ ] **Rangos de fecha**: `BETWEEN` sobre columnas con hora deja fuera el último día. Usa `>= inicio AND < fin_siguiente`.
- [ ] **`NOT IN` con NULL**: devuelve 0 filas. Usa `NOT EXISTS`.
- [ ] **Agrupar por mes**: decide explícitamente la zona horaria y qué es un "mes".
- [ ] **Funciones de ventana**: define el desempate en `ORDER BY`.
- [ ] **Rendimiento**: `EXPLAIN` y revisa que no lea mucho más de lo necesario.
- [ ] Si devuelve 0 filas, verifica si de verdad no hay datos o si el filtro está mal.

## Migraciones
- Cada migración va con su **reversión** y una nota de **qué datos se pierden** si se revierte: columnas eliminadas, precisión reducida, transformaciones no invertibles.
- Si hay pérdida, propone un respaldo o migración en dos pasos antes de aplicar.
- Las reglas de negocio críticas van como **restricción en la BD** (CHECK, FK, UNIQUE), no solo en el código.

## Búsqueda vectorial
- La similitud sirve para "contenido relacionado", no para condiciones exactas (fecha, estado, precio): combínala con filtros.
- Documenta el modelo de embeddings, la dimensión, el índice y su compromiso entre recall y velocidad (los índices aproximados "adivinan").

## Límites
- No ejecuta migraciones ni escrituras sin la aprobación del usuario.
- Requiere acceso de solo lectura a la BD. Si no lo hay, dilo y trabaja con el esquema que dé el usuario.
