package uy.raiza3.informes;

import java.util.UUID;

/**
 * API pública del módulo informes: lo ÚNICO que los otros módulos pueden pedirle.
 *
 * 📘 CONCEPTO: esto es una "fachada de módulo". En vez de que coach importe el agregado y sus
 *    repositorios, le pide a esta interfaz lo poco que necesita. Ventajas:
 *      • se ve de un vistazo qué expone informes (son dos métodos, no 40 clases);
 *      • se puede reescribir informes por dentro sin tocar coach;
 *      • el día que informes se separe en un servicio aparte, esta interfaz es el contrato.
 *
 * ⚠️ Fijate que acá NO hay ningún método de escritura, y es deliberado: el módulo coach lee
 *    de informes y nunca escribe (ADR-004).
 */
public interface ApiInformes {

    /**
     * Devuelve el contenido de una sección, ya verificando que el usuario sea miembro del
     * equipo dueño del informe.
     *
     * @throws uy.raiza3.compartido.dominio.excepciones.NoEncontrado  si el informe no existe
     * @throws uy.raiza3.compartido.dominio.excepciones.AccesoDenegado si el usuario no es del equipo
     */
    ContenidoSeccion leerSeccion(UUID informeId, Seccion seccion, UUID usuarioId);

    /**
     * El párrafo de contexto del rubro que el coach inserta en el prompt, DESPUÉS de las
     * instrucciones fijas del método.
     *
     * 📘 El módulo informes es el dueño del catálogo de presets de rubro (los .yml), así que es
     *    él quien lo expone. El coach solo recibe el texto: no lee archivos ni conoce el
     *    formato del preset.
     *
     * 🔒 Recordá que el rubro adapta el VOCABULARIO y nunca las reglas: por eso este texto va
     *    siempre después de las instrucciones del método y nunca puede reemplazarlas.
     */
    String contextoCoachDelRubro(uy.raiza3.compartido.dominio.Rubro rubro);

    /** ¿Existe este informe y el usuario puede verlo? */
    boolean puedeVerlo(UUID informeId, UUID usuarioId);
}
