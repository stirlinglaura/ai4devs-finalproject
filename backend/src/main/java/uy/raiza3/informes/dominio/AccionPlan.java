package uy.raiza3.informes.dominio;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import uy.raiza3.compartido.dominio.Entidad;
import uy.raiza3.compartido.dominio.Limites;
import uy.raiza3.compartido.dominio.ReglaA3Incumplida;

/**
 * Una acción concreta del plan: qué se hace, quién lo hace y para cuándo.
 *
 * 📘 Regla del método: toda acción tiene responsable Y fecha límite. Una acción sin dueño
 *    o sin plazo no se ejecuta nunca; es una intención, no un plan. El dominio lo permite al
 *    GUARDAR (así se puede dejar a medio hacer y seguir mañana), pero lo exige al AVANZAR
 *    a IMPLEMENTACION: ahí es cuando el plan tiene que ser ejecutable.
 */
public class AccionPlan extends Entidad {

    private final String descripcion;
    private final UUID responsableId;
    private final LocalDate fechaLimite;
    private EstadoAccion estado;
    private Instant completadaEn;

    public AccionPlan(String descripcion, UUID responsableId, LocalDate fechaLimite, EstadoAccion estado) {
        this.descripcion = Limites.obligatorio(descripcion, Limites.LARGO, "Descripción de la acción");
        this.responsableId = responsableId;
        this.fechaLimite = fechaLimite;
        this.estado = estado == null ? EstadoAccion.PENDIENTE : estado;
        this.completadaEn = this.estado == EstadoAccion.COMPLETADA ? Instant.now() : null;
    }

    public AccionPlan(UUID id, String descripcion, UUID responsableId, LocalDate fechaLimite,
                      EstadoAccion estado, Instant completadaEn) {
        super(id);
        this.descripcion = descripcion;
        this.responsableId = responsableId;
        this.fechaLimite = fechaLimite;
        this.estado = estado;
        this.completadaEn = completadaEn;
    }

    /** ¿Está lista para ejecutarse, o le falta dueño o plazo? */
    public boolean esEjecutable() {
        return responsableId != null && fechaLimite != null;
    }

    public boolean estaCompletada() {
        return estado == EstadoAccion.COMPLETADA;
    }

    /**
     * Cambia el estado de la acción. Lo llama el informe (la raíz del agregado), nunca
     * un servicio de afuera: así la regla de "no se toca un A3 cerrado" se cumple siempre.
     */
    void cambiarEstado(EstadoAccion nuevo) {
        if (nuevo == null) {
            throw new ReglaA3Incumplida("Falta el estado nuevo de la acción.");
        }
        this.estado = nuevo;
        this.completadaEn = nuevo == EstadoAccion.COMPLETADA ? Instant.now() : null;
    }

    public String descripcion() {
        return descripcion;
    }

    public UUID responsableId() {
        return responsableId;
    }

    public LocalDate fechaLimite() {
        return fechaLimite;
    }

    public EstadoAccion estado() {
        return estado;
    }

    public Instant completadaEn() {
        return completadaEn;
    }
}
