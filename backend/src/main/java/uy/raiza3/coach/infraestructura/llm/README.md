# Adaptadores del puerto `ProveedorLlm`

| Adaptador | Estado | Cuándo se usa |
|---|---|---|
| `ProveedorLlmSimulado` | ✅ Entrega 1 | Siempre que no haya un proveedor real configurado: demo, tests y CI |
| `ProveedorLlmSpringAi` | ⏳ Entrega 2 | Cuando haya API key (`OPENAI_API_KEY`) y el perfil no sea `demo` |

## Cómo se agrega el proveedor real (entrega 2)

1. Sumar la dependencia de Spring AI en el `pom.xml` (hay un bloque comentado listo).
2. Crear `ProveedorLlmSpringAi` en esta carpeta, implementando `ProveedorLlm`, anotado con
   `@Component("proveedorLlmSpringAi")` y condicionado a que exista la API key.
3. No tocar nada más. `ProveedorLlmSimulado` está anotado con
   `@ConditionalOnMissingBean(name = "proveedorLlmSpringAi")`: se desactiva solo.

**Lo que NO hay que hacer:** llamar a Spring AI desde `RevisarSeccion`. Ese es exactamente el
atajo que ADR-003 descarta: ataría el caso de uso a un proveedor y haría imposible testearlo
sin red.
