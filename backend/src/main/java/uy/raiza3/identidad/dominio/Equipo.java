package uy.raiza3.identidad.dominio;

import java.time.Instant;
import java.util.UUID;
import uy.raiza3.compartido.dominio.Entidad;
import uy.raiza3.compartido.dominio.Limites;
import uy.raiza3.compartido.dominio.Rubro;

/**
 * Un grupo de personas que comparte sus A3.
 *
 * 📘 El equipo es la unidad de AISLAMIENTO del sistema: todo A3 pertenece a un equipo y nadie
 *    ve los A3 de otro equipo. Esa frontera se verifica en cada caso de uso y, en la búsqueda
 *    de similares, se filtra por equipo_id en el propio SQL (no después, en memoria: filtrar
 *    después es la forma estándar de que se escape un dato).
 *
 * 💡 El rubro vive acá, en el equipo, y cada A3 se lo copia al crearse. ¿Por qué copiarlo?
 *    Para que cambiar el rubro del equipo no reescriba la historia de los A3 ya cerrados.
 */
public class Equipo extends Entidad {

    private String nombre;
    private Rubro rubro;
    private final UUID creadoPorId;
    private final Instant creadoEn;

    private Equipo(String nombre, Rubro rubro, UUID creadoPorId) {
        this.nombre = Limites.obligatorio(nombre, 100, "Nombre del equipo");
        this.rubro = java.util.Objects.requireNonNull(rubro, "rubro");
        this.creadoPorId = java.util.Objects.requireNonNull(creadoPorId, "creadoPorId");
        this.creadoEn = Instant.now();
    }

    public Equipo(UUID id, String nombre, Rubro rubro, UUID creadoPorId, Instant creadoEn) {
        super(id);
        this.nombre = nombre;
        this.rubro = rubro;
        this.creadoPorId = creadoPorId;
        this.creadoEn = creadoEn;
    }

    /** Crea el equipo. Quien lo crea queda como ADMIN (lo arma el caso de uso con la membresía). */
    public static Equipo crear(String nombre, Rubro rubro, UUID creadoPorId) {
        return new Equipo(nombre, rubro, creadoPorId);
    }

    public void renombrar(String nuevo) {
        this.nombre = Limites.obligatorio(nuevo, 100, "Nombre del equipo");
    }

    public void cambiarRubro(Rubro nuevo) {
        this.rubro = java.util.Objects.requireNonNull(nuevo, "nuevo");
    }

    public String nombre() {
        return nombre;
    }

    public Rubro rubro() {
        return rubro;
    }

    public UUID creadoPorId() {
        return creadoPorId;
    }

    public Instant creadoEn() {
        return creadoEn;
    }
}
