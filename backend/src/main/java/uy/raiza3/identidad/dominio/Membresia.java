package uy.raiza3.identidad.dominio;

import java.time.Instant;
import java.util.UUID;
import uy.raiza3.compartido.dominio.Entidad;

/**
 * La relación entre una persona y un equipo, con su rol.
 *
 * 📘 ¿Por qué una entidad y no una simple lista de ids dentro de Equipo? Porque la relación
 *    TIENE datos propios (el rol y desde cuándo). Cuando una relación tiene atributos, deja
 *    de ser una lista y pasa a ser una entidad.
 */
public class Membresia extends Entidad {

    private final UUID equipoId;
    private final UUID usuarioId;
    private RolEquipo rol;
    private final Instant unidoEn;

    public Membresia(UUID equipoId, UUID usuarioId, RolEquipo rol) {
        this.equipoId = java.util.Objects.requireNonNull(equipoId, "equipoId");
        this.usuarioId = java.util.Objects.requireNonNull(usuarioId, "usuarioId");
        this.rol = java.util.Objects.requireNonNull(rol, "rol");
        this.unidoEn = Instant.now();
    }

    public Membresia(UUID id, UUID equipoId, UUID usuarioId, RolEquipo rol, Instant unidoEn) {
        super(id);
        this.equipoId = equipoId;
        this.usuarioId = usuarioId;
        this.rol = rol;
        this.unidoEn = unidoEn;
    }

    public boolean esAdmin() {
        return rol == RolEquipo.ADMIN;
    }

    public void cambiarRol(RolEquipo nuevo) {
        this.rol = java.util.Objects.requireNonNull(nuevo, "nuevo");
    }

    public UUID equipoId() {
        return equipoId;
    }

    public UUID usuarioId() {
        return usuarioId;
    }

    public RolEquipo rol() {
        return rol;
    }

    public Instant unidoEn() {
        return unidoEn;
    }
}
