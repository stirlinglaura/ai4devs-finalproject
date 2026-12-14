package uy.raiza3.compartido.seguridad;

import java.util.UUID;

/**
 * Puerto: quién está haciendo este pedido.
 *
 * 📘 POR QUÉ VIVE EN "COMPARTIDO" Y NO EN "IDENTIDAD".
 *    Lo descubrió ArquitecturaTest. Estaba en {@code identidad.aplicacion.puertos}, y el test
 *    falló: coach e informes lo necesitaban, y para usarlo tenían que meterse en un subpaquete
 *    interno de identidad, que es exactamente lo que los límites prohíben.
 *
 *    La respuesta correcta no era abrirle la puerta a identidad, sino darse cuenta de que
 *    "quién está autenticado" no es el modelo de identidad: es CONTEXTO AMBIENTAL que
 *    atraviesa todo el sistema, como la fecha de hoy. Identidad sigue siendo la dueña de la
 *    IMPLEMENTACIÓN (ella sabe leer el JWT); lo que se mudó es la pregunta.
 *
 * 💡 Vale como ejemplo de para qué sirve el test de arquitectura: no está ahí para molestar,
 *    está ahí para avisar que algo quedó en el módulo equivocado.
 *
 * ¿Y por qué un puerto en vez de leer el request HTTP en cada caso de uso? Porque entonces los
 * casos de uso dependerían de la web y no se podrían usar desde un test, un comando de consola
 * o una tarea programada. El adaptador que lee el JWT está en
 * identidad/infraestructura/seguridad.
 */
public interface UsuarioActual {

    /**
     * @return el id del usuario autenticado
     * @throws uy.raiza3.compartido.dominio.excepciones.AccesoDenegado si no hay nadie autenticado
     */
    UUID idODenegar();
}
