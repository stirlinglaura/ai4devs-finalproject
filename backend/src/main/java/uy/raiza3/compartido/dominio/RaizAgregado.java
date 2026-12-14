package uy.raiza3.compartido.dominio;

import java.util.UUID;

import uy.raiza3.compartido.dominio.excepciones.ConflictoDeVersion;

/**
 * 📘 CONCEPTO DDD: AGREGADO (aggregate root).
 * Un agregado es un racimo de objetos que se guarda y se modifica como una unidad.
 * La raíz es su ÚNICA puerta de entrada: para agregar un porqué a un A3 no se toca la lista,
 * se le pide al informe ({@code informe.reemplazarCadenasPorques(...)}).
 *
 * ¿Para qué tanto ceremonial? Para que las reglas del método A3 vivan en UN solo lugar y
 * nadie pueda dejar el objeto en un estado inválido.
 *
 * 💡 {@code version} implementa el bloqueo optimista: quien modifica manda la versión que
 *    leyó; si no coincide, otro guardó antes y la API responde 409 Conflict.
 */
public abstract class RaizAgregado extends Entidad {

    private long version;

    protected RaizAgregado() {
        super();
    }

    protected RaizAgregado(UUID id, long version) {
        super(id);
        this.version = version;
    }

    public long version() {
        return version;
    }

    /**
     * Compara la versión que leyó quien edita contra la actual.
     *
     * @throws ConflictoDeVersion si alguien más guardó cambios mientras tanto
     */
    public void verificarVersion(long versionLeida) {
        if (versionLeida != version) {
            throw new ConflictoDeVersion(id(), versionLeida, version);
        }
    }

    /** La llama el repositorio al guardar: cada guardado incrementa la versión. */
    public void incrementarVersion() {
        this.version++;
    }
}
