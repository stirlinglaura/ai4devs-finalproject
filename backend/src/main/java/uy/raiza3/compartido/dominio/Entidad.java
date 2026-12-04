package uy.raiza3.compartido.dominio;

import java.util.Objects;
import java.util.UUID;

/**
 * 📘 CONCEPTO DDD: ENTIDAD.
 * Una entidad se identifica por su {@code id}, no por sus valores. Dos usuarios que se
 * llaman "Ana" son dos usuarios distintos porque tienen ids distintos.
 *
 * 💡 El UUID se genera acá, en el dominio, y NO en la base de datos. Ventaja: el objeto ya
 *    tiene identidad antes de guardarse, así se lo puede referenciar sin ir a la base.
 */
public abstract class Entidad {

    private final UUID id;

    protected Entidad() {
        this(UUID.randomUUID());
    }

    /** Se usa al reconstruir la entidad desde la base (el id ya existe). */
    protected Entidad(UUID id) {
        this.id = Objects.requireNonNull(id, "id");
    }

    public UUID id() {
        return id;
    }

    @Override
    public final boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        // Dos entidades son la misma si son del mismo tipo y comparten id, aunque sus
        // atributos difieran (por ejemplo, dos lecturas del mismo informe en distinto momento).
        return otro instanceof Entidad e && getClass().equals(e.getClass()) && id.equals(e.id);
    }

    @Override
    public final int hashCode() {
        return id.hashCode();
    }
}
