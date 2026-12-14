---
name: tdd-red-first
description: Impone el ciclo TDD en trabajo de backend: no se escribe implementación sin un test que falle, y se empieza por el test que entra por donde entra el cliente (API/E2E). Úsala al implementar cualquier endpoint, caso de uso o regla de negocio de backend, o cuando el usuario diga "TDD", "test primero", "red-green". Basada en el Módulo 11 de AI4Devs.
---

# tdd-red-first — el test que falla es la especificación (Módulo 11)

El orden decide quién manda. Si el código se escribe antes, los tests describen lo que el código hace. Si el test va antes, el código obedece a algo que no eligió.

## Ciclo obligatorio
1. **Criterio primero.** Identifica el criterio de aceptación (CA-n) que se implementa. Si no existe, para y pídelo, o usa `spec-writer`.
2. **Rojo: delegar el test.** Lanza el subagente `test-writer` pasándole SOLO el criterio y la interfaz pública (ruta, contrato), nunca tu idea de implementación. El primer test entra por la misma puerta que el cliente: una petición HTTP o el comando real.
3. **Confirmar el rojo.** Ejecuta el test y comprueba que falla por la razón correcta, no por un error de compilación o de import.
4. **Verde mínimo.** Escribe la implementación mínima que lo pase. Está prohibido modificar el test para que pase.
5. **Anti verde-falso.** Si la implementación podría ser una respuesta hardcodeada, pide a `test-writer` un **segundo caso** con datos distintos que la rompa.
6. **Refactor**, con todo en verde.
7. **Bajar de nivel solo si compensa.** Escribe un test unitario aislado de una regla únicamente cuando tiene tantos casos límite que cubrirlos desde la API sale caro.

## Reglas
- La base de datos de los tests es real (contenedor o BD de test), no se finge. Cada test deja la BD como estaba.
- Cada test es un compromiso de mantenimiento. Antes de añadir uno, pregúntate si protege algo que el cliente consume.

## Salida por iteración
`CA-n | test (ruta) | rojo ✔ | verde ✔ | 2º caso ✔/n.a.`

## Límites
- No aplica a cambios triviales sin lógica (renombrados, config): dilo y sigue sin ciclo.
