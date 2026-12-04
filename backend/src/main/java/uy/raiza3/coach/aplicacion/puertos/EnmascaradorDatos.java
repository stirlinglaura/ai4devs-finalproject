package uy.raiza3.coach.aplicacion.puertos;

/**
 * Puerto de salida: saca los datos personales del texto antes de mandarlo al modelo.
 *
 * 🔒 Por qué existe: el contenido de un A3 lo escriben personas y suele tener nombres, emails o
 *    teléfonos ("hablamos con Juan Pérez, juan@empresa.com"). Ese texto sale de la organización
 *    y va a un proveedor externo. Enmascarar antes de salir es la diferencia entre mandar un
 *    problema de proceso y mandar datos de personas identificables.
 *
 * 💡 Además mejora el análisis: sin nombres, el modelo no tiene a quién atribuirle la causa, lo
 *    que empuja al modo "sin culpables" que pide el método.
 */
public interface EnmascaradorDatos {

    /** @return el mismo texto con nombres, emails y teléfonos reemplazados por marcadores */
    String enmascarar(String texto);
}
