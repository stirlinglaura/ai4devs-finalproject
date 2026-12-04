package uy.raiza3.identidad;

import java.util.UUID;

/**
 * API pública del módulo identidad: lo único que los otros módulos pueden preguntarle.
 *
 * 📘 Son tres preguntas, y con eso alcanza. El módulo informes usa {@code esMiembro} para la
 *    autorización por objeto (¿este usuario pertenece al equipo dueño del A3?) y
 *    {@code buscarEquipo} para copiarle el rubro al crear un A3.
 */
public interface ApiIdentidad {

    /**
     * 🔒 La pregunta de autorización más usada del sistema.
     * Cada caso de uso que toca un A3 la hace antes de hacer cualquier otra cosa.
     */
    boolean esMiembro(UUID equipoId, UUID usuarioId);

    /** @return el equipo, o vacío si no existe */
    java.util.Optional<DatosEquipo> buscarEquipo(UUID equipoId);

    /** ¿Es administrador del equipo? (quien puede generar invitaciones) */
    boolean esAdmin(UUID equipoId, UUID usuarioId);
}
