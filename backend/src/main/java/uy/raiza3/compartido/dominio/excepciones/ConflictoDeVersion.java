package uy.raiza3.compartido.dominio.excepciones;

import java.util.UUID;

/** Alguien guardó el mismo A3 mientras esta persona lo editaba. La web responde 409 Conflict. */
public class ConflictoDeVersion extends RuntimeException {

    private final UUID idAgregado;
    private final long versionLeida;
    private final long versionActual;

    public ConflictoDeVersion(UUID idAgregado, long versionLeida, long versionActual) {
        super("El informe cambió mientras lo editabas (leíste la versión " + versionLeida
                + " y la actual es la " + versionActual + "). Recargá para no perder lo que hizo la otra persona.");
        this.idAgregado = idAgregado;
        this.versionLeida = versionLeida;
        this.versionActual = versionActual;
    }

    public UUID idAgregado() {
        return idAgregado;
    }

    public long versionLeida() {
        return versionLeida;
    }

    public long versionActual() {
        return versionActual;
    }
}
