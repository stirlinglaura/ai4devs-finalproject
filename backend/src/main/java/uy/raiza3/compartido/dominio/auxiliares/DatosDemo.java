package uy.raiza3.compartido.dominio.auxiliares;

import java.util.UUID;

/**
 * Identificadores FIJOS de los datos de demostración.
 *
 * 📘 ¿Por qué UUID escritos a mano en vez de generados? Porque el seed se reparte entre módulos
 *    —identidad crea los usuarios y el equipo, informes crea el A3 de ejemplo— y los módulos no
 *    se pueden pasar datos entre ellos sin romper sus límites. Con ids fijos, cada seed sabe a
 *    qué apuntar sin preguntarle nada a nadie.
 *
 * 💡 Además hace la demo reproducible: la URL de un A3 de ejemplo es siempre la misma, así se
 *    puede dejar anotada en la documentación de la entrega.
 *
 * ⚠️ Solo se usan con el perfil {@code demo}. En producción no existe ninguno de estos datos.
 */
public final class DatosDemo {

    /** Autora del A3 de ejemplo. */
    public static final UUID ANA = UUID.fromString("00000000-0000-0000-0000-000000000001");
    /** Facilitador del A3 de ejemplo (tiene que ser alguien distinto de la autora). */
    public static final UUID BRUNO = UUID.fromString("00000000-0000-0000-0000-000000000002");
    /** Tercera persona, para probar responsables de acciones. */
    public static final UUID CARLA = UUID.fromString("00000000-0000-0000-0000-000000000003");

    public static final UUID EQUIPO_PLANTA = UUID.fromString("00000000-0000-0000-0000-000000000010");
    public static final UUID EQUIPO_SOFTWARE = UUID.fromString("00000000-0000-0000-0000-000000000011");

    /** La contraseña de todas las cuentas de demo. Se muestra en la pantalla de login. */
    public static final String PASSWORD = "raiza3demo";

    private DatosDemo() {
    }
}
