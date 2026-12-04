package uy.raiza3.compartido.dominio;

/**
 * Topes de longitud validados en el DOMINIO, con los mismos valores que las columnas de la
 * base (ver db/migration/V1__esquema_inicial.sql).
 *
 * 💡 ¿Por qué duplicar el tope si la base ya lo tiene? Porque si solo lo tuviera la base,
 *    un texto largo pasaría el dominio y explotaría al guardar con un error 500 ilegible.
 *    Validado acá, la persona recibe un 400 con un mensaje claro.
 *    Si cambiás un tope, cambialo también en la migración.
 */
public final class Limites {

    public static final int TITULO = 200;
    public static final int CORTO = 200;
    public static final int MEDIO = 1000;
    public static final int LARGO = 2000;
    public static final int MAXIMO = 4000;
    public static final int PREGUNTA = 500;

    private Limites() {
    }

    /**
     * Valida que el texto no supere el máximo y lo devuelve, para poder encadenar
     * ({@code this.titulo = Limites.texto(titulo, Limites.TITULO, "Título");}).
     */
    public static String texto(String valor, int maximo, String campo) {
        String v = valor == null ? "" : valor;
        if (v.length() > maximo) {
            throw new ReglaA3Incumplida(
                    "«" + campo + "» no puede superar los " + maximo + " caracteres (tiene " + v.length() + ").");
        }
        return v;
    }

    /** Valida que el texto no esté vacío ni en blanco, y lo devuelve recortado. */
    public static String obligatorio(String valor, int maximo, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new ReglaA3Incumplida("«" + campo + "» no puede quedar vacío.");
        }
        return texto(valor.trim(), maximo, campo);
    }
}
