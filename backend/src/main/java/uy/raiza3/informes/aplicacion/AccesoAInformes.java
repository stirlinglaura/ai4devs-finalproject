package uy.raiza3.informes.aplicacion;

import java.util.UUID;
import org.springframework.stereotype.Component;

import uy.raiza3.compartido.dominio.excepciones.AccesoDenegado;
import uy.raiza3.compartido.dominio.excepciones.NoEncontrado;
import uy.raiza3.identidad.ApiIdentidad;
import uy.raiza3.informes.aplicacion.puertos.PublicadorEventos;
import uy.raiza3.informes.aplicacion.puertos.RepositorioInformes;
import uy.raiza3.informes.dominio.InformeA3;
import uy.raiza3.informes.dominio.eventos.InformeGuardado;

/**
 * El ritual que repiten TODOS los casos de uso que tocan un A3, en un solo lugar.
 *
 * Son cuatro pasos y el orden importa:
 *   1. cargar el informe (si no está, 404);
 *   2. 🔒 verificar que el usuario sea miembro del equipo DUEÑO del informe (si no, 403);
 *   3. verificar la versión leída (si alguien guardó antes, 409);
 *   4. al terminar: guardar y publicar InformeGuardado.
 *
 * 📘 ¿Por qué centralizarlo? Porque el paso 2 es el que protege los datos de un cliente de los
 *    ojos de otro, y un control de seguridad copiado en once casos de uso es un control que
 *    tarde o temprano se olvida en el doceavo. Acá se escribe una vez y se usa siempre.
 *
 * 💡 Fijate que pregunta por la membresía a {@link ApiIdentidad}, la API PÚBLICA del módulo
 *    identidad: no toca sus repositorios ni sus entidades.
 */
@Component
public class AccesoAInformes {

    private final RepositorioInformes informes;
    private final ApiIdentidad identidad;
    private final PublicadorEventos eventos;

    public AccesoAInformes(RepositorioInformes informes, ApiIdentidad identidad, PublicadorEventos eventos) {
        this.informes = informes;
        this.identidad = identidad;
        this.eventos = eventos;
    }

    /** Pasos 1 y 2: para los casos de uso de solo lectura. */
    public InformeA3 cargarParaLeer(UUID informeId, UUID usuarioId) {
        InformeA3 informe = informes.buscarPorId(informeId)
                .orElseThrow(() -> new NoEncontrado("el informe", informeId));

        if (!identidad.esMiembro(informe.equipoId(), usuarioId)) {
            // El mensaje no revela si el informe existe o no: quien no es del equipo no tiene
            // por qué poder averiguar qué A3 tiene la competencia.
            throw new AccesoDenegado("No tenés acceso a este informe.");
        }
        return informe;
    }

    /** Pasos 1, 2 y 3: para los casos de uso que van a modificar el informe. */
    public InformeA3 cargarParaEditar(UUID informeId, UUID usuarioId, long versionLeida) {
        InformeA3 informe = cargarParaLeer(informeId, usuarioId);
        informe.verificarVersion(versionLeida);
        return informe;
    }

    /** Paso 4: guardar y avisarle al resto del sistema. */
    public void guardarYPublicar(InformeA3 informe) {
        informes.guardar(informe);
        eventos.publicar(new InformeGuardado(informe.id(), informe.equipoId()));
    }
}
