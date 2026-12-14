# RaízA3 — frontend (React + TypeScript + Vite)

La interfaz de RaízA3. Habla con el backend Java ([`../backend`](../backend)) por HTTP; no tiene
lógica de negocio propia: **todas las reglas del método A3 viven en el dominio del backend.**

## Arrancar

```powershell
npm install
npm run dev            # http://localhost:5173
```

Necesita el backend corriendo. Si está en el 8080 (lo normal), alcanza con `npm run dev`.
Si lo levantaste en otro puerto:

```powershell
$env:RAIZA3_API="http://localhost:8081"
npm run dev
```

Otros comandos:

```powershell
npm run typecheck      # tsc --noEmit: el chequeo de tipos, sin generar nada
npm run build          # tsc -b + vite build -> dist/
npm run preview        # sirve dist/ como lo haría producción
```

Cuentas del perfil `demo` del backend: `ana@raiza3.demo` (autora) y `bruno@raiza3.demo`
(facilitador), contraseña `raiza3demo` las dos.

## Cómo está organizado

```
src/
├── api/
│   ├── tipos.ts          Los tipos de la API, escritos a mano (espejo de los DTO del backend)
│   └── cliente.ts        El ÚNICO lugar que hace fetch. Traduce Problem Details a ErrorApi
├── auth/
│   └── SesionContext.tsx Quién está autenticado, para toda la app
├── compartido/
│   ├── Componentes.tsx   Piezas chicas reusadas (AvisoError, chips, fechas)
│   └── useInforme.ts     El A3 + su forma de guardarse (acá vive el bloqueo optimista)
├── a3/                   Las cajas de la hoja A3, una por archivo
│   ├── BarraEstados.tsx      el ciclo PDCA y qué falta para avanzar
│   ├── SeccionesTexto.tsx    antecedentes / situación / objetivo (guardado automático)
│   ├── Metricas.tsx          línea base, objetivo y resultado
│   ├── Analisis.tsx          5 porqués + Ishikawa + marcado de causas raíz
│   ├── Contramedidas.tsx     contramedidas y plan de acción
│   ├── PanelNoConformidad.tsx  datos ISO y verificación de eficacia
│   ├── PanelCierre.tsx       estandarizar o iterar, y la conclusión
│   └── PanelCoach.tsx        el coach de método (solo sugiere)
├── paginas/              Una por ruta
├── App.tsx               Las rutas y las rutas protegidas
├── main.tsx              El arranque (React Query + Router + Sesión)
└── index.css             Todos los estilos, sin framework
```

## Tres decisiones que conviene entender antes de tocar código

**1. Ninguna regla del método se reimplementa acá.** La pantalla no decide si un A3 puede
avanzar: muestra `faltantesParaAvanzar`, que viene calculado por el dominio con la *misma*
función que corre al avanzar. Si la regla se duplicara en el frontend, tarde o temprano las dos
copias dirían cosas distintas y la pantalla mentiría. Lo mismo con las contramedidas huérfanas:
el panel las pinta de rojo, pero quien las rechaza es el backend.

**2. Toda escritura pasa por `useInforme().guardar`.** Ese hook manda la `version` que se leyó
y mete en la caché el A3 completo que devuelve el backend. Por eso ningún componente sabe nada
de versiones, y por eso no hace falta un GET después de cada guardado. Si otra persona guardó
primero, llega un `409` y `AvisoError` pide recargar.

**3. Las listas se reemplazan enteras.** Métricas, porqués, causas y contramedidas se mandan
como lista completa (`PUT`), no con altas y bajas individuales. Es más tráfico y a cambio
desaparece toda una familia de errores de sincronización. Consecuencia a tener presente: al
reemplazar la lista, el dominio regenera los ids de los hijos; por eso la pantalla siempre
vuelve a dibujarse con lo que respondió el servidor y nunca con estado local adivinado.

## Formato

El formato lo define [`.prettierrc`](.prettierrc) (comillas simples, ancho 110, finales de
línea respetados), y [`.prettierignore`](.prettierignore) deja fuera `src/index.css`, que
está escrito a mano en formato compacto. Hoy no hay un script de npm que lo aplique: lo
aplica el hook de Claude Code sobre cada archivo que Claude edita. Para aplicarlo a mano a un
archivo:

```powershell
npx prettier --write src/a3/Analisis.tsx
```

⚠️ El código existente está formateado a mano, así que la primera vez que Prettier toca un
archivo también reacomoda cosas que no se editaron (imports agrupados en una línea, listas de
argumentos largas). Conviene commitear ese reformateo aparte del cambio real, para que el
diff del cambio se pueda leer.

## Lo que falta

- **`npm run build` no corre en esta máquina**: la política de Application Control de Windows
  bloquea el binario nativo de Rollup (`@rollup/rollup-win32-x64-msvc`). El chequeo de tipos
  (`npm run typecheck`) sí corre y pasa. Para compilar hace falta habilitar ese binario, o
  instalar el reemplazo en WebAssembly (`npm i -D @rollup/wasm-node`).
- **Tests**: todavía no hay. Entrega final: Vitest + React Testing Library para los
  componentes con reglas visibles (BarraEstados, Contramedidas) y Playwright para el recorrido
  completo de un A3.
- **Tiempo real**: el prototipo .NET mostraba presencia y edición concurrente por SignalR. Acá
  no está; el conflicto se resuelve con el `409` del bloqueo optimista.
- **Tipos generados**: `api/tipos.ts` está a mano. Cuando el contrato se estabilice, generarlo
  desde `/v3/api-docs` con `openapi-typescript`.
