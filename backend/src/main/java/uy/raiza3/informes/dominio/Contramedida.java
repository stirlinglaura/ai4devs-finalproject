package uy.raiza3.informes.dominio;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import uy.raiza3.compartido.dominio.Entidad;
import uy.raiza3.compartido.dominio.Limites;
import uy.raiza3.compartido.dominio.ReglaA3Incumplida;

/**
 * Una contramedida: qué va a hacer el equipo para que la causa raíz deje de producir el problema.
 *
 * 📘 LA REGLA MÁS IMPORTANTE DE ESTA CLASE: {@code causasVinculadas} no puede quedar vacío
 *    al avanzar a IMPLEMENTACION. Una contramedida "huérfana" (que no ataca ninguna causa raíz
 *    identificada) es la forma más común de arruinar un A3: el equipo hace el análisis, y
 *    después implementa lo que ya tenía decidido de antemano. Vincular cada contramedida a la
 *    causa que ataca es lo que obliga a que el análisis sirva para algo.
 *
 * 💡 Una contramedida se ejecuta con una o más acciones del plan ({@code acciones}).
 */
public class Contramedida extends Entidad {

    private final String titulo;
    private final String descripcion;
    private final Set<UUID> causasVinculadas;
    private final List<AccionPlan> acciones;

    public Contramedida(String titulo, String descripcion, Set<UUID> causasVinculadas, List<AccionPlan> acciones) {
        this.titulo = Limites.obligatorio(titulo, Limites.TITULO, "Título de la contramedida");
        this.descripcion = Limites.texto(descripcion, Limites.LARGO, "Descripción de la contramedida");
        this.causasVinculadas = causasVinculadas == null ? Set.of() : Set.copyOf(causasVinculadas);
        this.acciones = acciones == null ? List.of() : List.copyOf(acciones);
    }

    public Contramedida(UUID id, String titulo, String descripcion, Set<UUID> causasVinculadas, List<AccionPlan> acciones) {
        super(id);
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.causasVinculadas = Set.copyOf(causasVinculadas);
        this.acciones = List.copyOf(acciones);
    }

    /** ¿No ataca ninguna causa raíz? (la contramedida "huérfana" que el método prohíbe) */
    public boolean esHuerfana() {
        return causasVinculadas.isEmpty();
    }

    /** Busca una acción propia por id, para cambiarle el estado. */
    java.util.Optional<AccionPlan> buscarAccion(UUID accionId) {
        return acciones.stream().filter(a -> a.id().equals(accionId)).findFirst();
    }

    /** Valida que todas las causas vinculadas existan de verdad entre las causas raíz del informe. */
    void verificarQueLasCausasExistan(Set<UUID> idsDeCausasRaizDelInforme) {
        for (UUID causaId : causasVinculadas) {
            if (!idsDeCausasRaizDelInforme.contains(causaId)) {
                throw new ReglaA3Incumplida("La contramedida «" + titulo
                        + "» apunta a una causa raíz que no está en este informe.");
            }
        }
    }

    public String titulo() {
        return titulo;
    }

    public String descripcion() {
        return descripcion;
    }

    public Set<UUID> causasVinculadas() {
        return causasVinculadas;
    }

    public List<AccionPlan> acciones() {
        return acciones;
    }
}
