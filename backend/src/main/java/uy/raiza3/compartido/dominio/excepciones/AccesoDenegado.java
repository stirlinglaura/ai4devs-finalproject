package uy.raiza3.compartido.dominio.excepciones;

/**
 * El usuario está autenticado pero no tiene permiso sobre ESTE objeto.
 *
 * 📘 Autorización por objeto: no alcanza con "está logueado". Cada caso de uso verifica que
 *    el usuario sea miembro del equipo dueño del A3. La web lo traduce a 403 Forbidden.
 */
public class AccesoDenegado extends RuntimeException {

    public AccesoDenegado(String mensaje) {
        super(mensaje);
    }
}
