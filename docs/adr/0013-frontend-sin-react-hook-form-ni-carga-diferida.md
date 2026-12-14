# ADR-013 · Frontend sin React Hook Form ni carga diferida por ruta

- **Estado:** Aceptada
- **Fecha:** 13 de diciembre de 2026
- **Reemplaza:** dos elecciones de la entrega 1 (sección 2, tabla *Frontend*): "React Hook Form + validación equivalente a la del backend" y "React Router, con carga diferida por ruta"

## Contexto

La documentación de la entrega 1 prometía dos cosas que el código no tiene:

- **React Hook Form**, con validación equivalente a la del backend. No está en `frontend/package.json`: los formularios usan estado local de React (`useState`).
- **Carga diferida por ruta.** No hay ningún `lazy(` en `frontend/src`: las 5 rutas de `App.tsx` se importan de forma estática.

## Decisión

Se eliminan las dos promesas de la documentación: **no se usan por ahora**.

- Los formularios usan estado local de React. La forma la valida el backend con `@Valid`, y las reglas del método las calcula el dominio: el frontend no las copia.
- Las rutas se importan sin dividir el bundle.

## Alternativas consideradas

| Alternativa | Por qué no, por ahora |
|---|---|
| React Hook Form con validación equivalente a la del backend | No se usa. Además, copiar la validación en el frontend haría que las dos copias se separaran, y eso contradice la regla de no reimplementar en el frontend lo que calcula el dominio |
| Carga diferida por ruta (`React.lazy`) | No se usa. Con 5 rutas el bundle es chico, y dividirlo no tiene ganancia medible |

## Consecuencias

- La documentación no promete dependencias que el código no tiene.
- Las dos se pueden incorporar si hacen falta. Para la carga diferida, la señal es que Lighthouse Performance quede por debajo de 85, el objetivo de la ficha.
- La documentación de la entrega 1 (ficha y sección 2, en `README.md` y en `docs/entrega-1/`) se corrigió.
