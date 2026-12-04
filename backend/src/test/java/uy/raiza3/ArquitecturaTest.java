package uy.raiza3;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

/**
 * EL TEST QUE SOSTIENE LA ARQUITECTURA.
 *
 * 📘 Todo lo que se escribió sobre límites entre módulos —"coach solo lee de informes",
 *    "identidad no depende de nadie", "nadie entra a los subpaquetes internos de otro
 *    módulo"— no vale nada si lo único que lo defiende es la memoria de quien programa. Un
 *    import de más en un PR apurado y la arquitectura se erosiona sin que nadie lo note.
 *
 *    Este test convierte esas reglas en algo que FALLA. {@code verify()} analiza el bytecode y
 *    rompe el build si:
 *      • un módulo usa clases de un subpaquete interno de otro
 *        (por ejemplo, coach importando uy.raiza3.informes.dominio.InformeA3);
 *      • un módulo depende de otro que no está en su {@code allowedDependencies}
 *        (por ejemplo, informes empezando a usar coach);
 *      • hay un ciclo de dependencias entre módulos.
 *
 * 💡 Es, con diferencia, el test más valioso del proyecto: es lo que hace que el monolito
 *    modular se mantenga modular (ADR-001) y que separar un módulo más adelante siga siendo
 *    posible.
 *
 * ⚠️ Si este test falla, la respuesta correcta casi nunca es agregar el módulo a
 *    allowedDependencies. Primero hay que preguntarse por qué un módulo necesita algo de otro:
 *    lo habitual es que falte exponerlo en su API pública, o que la responsabilidad esté en el
 *    módulo equivocado.
 */
class ArquitecturaTest {

    private final ApplicationModules modulos = ApplicationModules.of(RaizA3App.class);

    @Test
    void losModulosRespetanSusLimites() {
        modulos.verify();
    }

    /**
     * Imprime la estructura detectada: qué módulos hay, qué expone cada uno y de quién depende.
     *
     * 💡 No es un test que verifique nada; es una herramienta de lectura. Cuando algo del test
     *    de arriba falla y no se entiende por qué, correr este y leer la salida suele alcanzar.
     */
    @Test
    void mostrarLaEstructuraDeModulos() {
        modulos.forEach(modulo -> System.out.println(modulo.toString()));
    }
}
