# openspec/

El **contrato HTTP** de RaízA3: [`openapi.yaml`](openapi.yaml).

## Por qué existe, si springdoc ya publica `/v3/api-docs`

Los dos describen la API, pero no son lo mismo y no se reemplazan:

| | `openspec/openapi.yaml` | `/v3/api-docs` (springdoc) |
|---|---|---|
| Describe | Lo que la API **debe** hacer | Lo que el código **hace** |
| Origen | Escrito a mano, acordado en la entrega 1 | Generado al arrancar la app |
| Puede existir antes que el código | Sí | No |
| Puede estar desactualizado | Sí — por eso se compara | No |

El valor del archivo escrito a mano es poder diseñar un endpoint **antes** de implementarlo, y
tener contra qué comparar cuando el código se desvía. El valor del generado es que nunca miente
sobre el presente.

**Cuando los dos difieren, hay que decidir cuál tiene razón, no sincronizarlos a ciegas.** Si el
código se apartó del contrato por descuido, se arregla el código. Si el contrato quedó viejo
porque el diseño evolucionó, se actualiza el contrato *y* la sección 4 de la documentación.

## Comparar el contrato con lo que corre

```bash
make api-diff          # levanta el backend, baja /v3/api-docs y lo compara con openapi.yaml
```

O a mano, con el backend corriendo:

```bash
curl -s http://localhost:8080/v3/api-docs > /tmp/vivo.json
```

## Verificar que el contrato es válido

```bash
make openspec-check    # parsea el YAML, busca $ref rotos y operationId duplicados
```

Esa verificación también compara las rutas del contrato contra los `@RequestMapping` de los
controladores, que es el desvío más fácil de cometer y el más barato de detectar.

## Relación con la documentación

La sección 4 de la entrega (`docs/entrega-1/4-especificacion-de-la-api.md`) explica la API en
prosa e incluye el YAML de los **tres endpoints principales**. Este archivo es la versión
completa de ese mismo contrato: los 25 recursos y 28 operaciones.

Si cambiás un endpoint, el cambio toca **tres** lugares:

1. `openspec/openapi.yaml` — el contrato.
2. `docs/entrega-1/4-especificacion-de-la-api.md` — la explicación.
3. `README.md` — que repite la sección 4 (ver la nota de sincronización en `CLAUDE.md`).

## Generar tipos del frontend desde el contrato

`frontend/src/api/tipos.ts` está escrito a mano como espejo de los DTO. Cuando el contrato se
estabilice, conviene generarlo:

```bash
npx openapi-typescript openspec/openapi.yaml -o frontend/src/api/tipos.ts
```

No está automatizado todavía a propósito: mientras el contrato se mueve, un archivo generado
que cambia entero en cada commit hace ilegibles los diffs.
