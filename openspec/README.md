# openspec/

El **contrato HTTP** de RaízA3: [`openapi.yaml`](openapi.yaml).

## Por qué existe, si springdoc va a publicar `/v3/api-docs`

⏳ **springdoc todavía no está en `backend/pom.xml`**: la sección 4 lo prevé, pero hoy el
backend no publica `/v3/api-docs` (ni Swagger UI). Lo que sigue explica para qué van a servir
los dos cuando estén.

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

## Verificar que el contrato es válido

```powershell
python openspec/verificar.py    # o: make openspec-check
```

Necesita PyYAML (`python -m pip install pyyaml`). Hace tres chequeos: que el YAML parsee, que
no haya `$ref` rotos ni `operationId` duplicados o faltantes, y que las operaciones del contrato
(método HTTP + ruta, con el nombre exacto de cada parámetro) sean exactamente las de los
controladores. Ese último es el desvío más
fácil de cometer (agregar un endpoint y olvidar el contrato) y el más barato de detectar.

Cuando algo no coincide, dice **qué**: si falta la operación, si cambió el método (un `PUT` que
en el código es `POST` daría 405 a quien siga el contrato) o si solo cambió el nombre de un
parámetro (`{id}` contra `{informeId}`: la misma URL, pero un cliente generado desde el contrato
usa el nombre).

⚠️ **No compara** parámetros de query ni la forma de los cuerpos (DTOs): eso queda para la
comparación con `/v3/api-docs`.

## Comparar el contrato con lo que corre

⏳ **Todavía no se puede**: hace falta springdoc (ver arriba). Cuando esté, con el backend
corriendo:

```powershell
make api-diff                                                        # o, sin make:
curl.exe -sf http://localhost:8080/v3/api-docs -o .api-viva.json
```

📘 Las dos formas solo **descargan** la spec viva a `.api-viva.json`; la comparación con
`openapi.yaml` todavía hay que hacerla aparte. En PowerShell 5.1 hay que escribir `curl.exe`:
`curl` a secas es un alias de `Invoke-WebRequest`, que no entiende esas opciones.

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
