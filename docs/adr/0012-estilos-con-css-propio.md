# ADR-012 · Estilos con CSS propio en lugar de MUI

- **Estado:** Aceptada
- **Fecha:** 13 de diciembre de 2026
- **Reemplaza:** la elección de MUI de la entrega 1 (sección 2, tabla *Frontend*: "MUI, para no invertir horas en diseño visual")

## Contexto

La documentación de la entrega 1 eligió **MUI** como librería de componentes, con el argumento de no invertir horas en diseño visual.

Al revisar la documentación contra el código, el 13 de diciembre de 2026, el frontend no usaba MUI: `frontend/package.json` no lo tiene como dependencia, y los estilos están escritos a mano en `frontend/src/index.css`, unas 640 líneas con 77 clases. Las pantallas del MVP ya estaban construidas: login, equipos, unirse por código, editor del A3, análisis (5 porqués + Ishikawa), contramedidas, métricas, panel del coach, No conformidad y cierre.

## Decisión

Los estilos del frontend se escriben con **CSS propio** (`src/index.css`), sin librería de componentes.

## Alternativas consideradas

| Alternativa | Por qué no |
|---|---|
| Incorporar MUI y migrar las pantallas existentes | Las pantallas del MVP ya estaban hechas: migrarlas costaba horas sin agregar funcionalidad |

## Consecuencias

- El frontend no tiene dependencias de estilos.
- La vista de impresión (ADR-008, T-23) se resuelve con `@media print` sobre CSS propio.
- Los componentes nuevos se construyen a mano.
- La documentación de la entrega 1 (ficha y sección 2, en `README.md` y en `docs/entrega-1/`) se corrigió para decir lo que hace el código.
