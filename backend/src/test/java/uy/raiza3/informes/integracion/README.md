# Tests de integración del módulo informes

⏳ **Entrega 2**, cuando exista el adaptador JPA.

## Qué va a probarse acá, y qué NO

Los tests de `informes/dominio/` ya cubren las reglas del método A3, y lo hacen sin base de
datos. **No hay que repetirlos acá.** Lo que un test de integración prueba es lo que un test
unitario no puede ver:

1. **Que el mapeo del agregado sea completo.** Guardar un `InformeA3` con métricas, dos cadenas
   de porqués, causas de Ishikawa, causas raíz, contramedidas vinculadas y acciones; volverlo a
   leer en una sesión nueva; verificar que sea idéntico. Es el test que encuentra el hijo que
   alguien se olvidó de mapear.
2. **Que el borrado en cascada funcione.** Borrar un informe y verificar que no queden huérfanos
   en `metrica`, `porque`, `contramedida_causa`, etc.
3. **Que el bloqueo optimista salte de verdad.** Dos transacciones leyendo la misma versión y
   guardando: la segunda tiene que fallar.
4. **Que las restricciones de la base coincidan con las del dominio.** Por ejemplo, intentar
   insertar una `causa_raiz` con `porque_id` Y `causa_ishikawa_id` a la vez: tiene que fallar por
   el CHECK `ck_causa_raiz_un_origen`. Si el dominio valida algo que la base no, una inserción
   por fuera de la aplicación puede dejar datos inválidos.
5. **Que el filtro por equipo esté en el SQL.** Que `listarDeEquipo` no devuelva informes de otro
   equipo, ni siquiera con los filtros de estado y tipo en null.

## Con qué

**Testcontainers** con PostgreSQL 16, no H2 ni una base en memoria. El motivo es concreto: las
migraciones de Flyway están escritas para PostgreSQL, y una base distinta no las ejecutaría igual
(los tipos, los CHECK y, en la entrega 3, pgvector). Un test de integración contra otro motor
prueba algo que no es lo que se va a desplegar.
