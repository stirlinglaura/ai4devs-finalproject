package uy.raiza3.informes;

/**
 * Las secciones de un A3. Son las 7 cajas de la hoja A3 clásica.
 *
 * 📘 Vive en el paquete raíz del módulo (y no en dominio) porque es parte de su API pública:
 *    el módulo coach necesita nombrar la sección que va a revisar.
 *
 * 💡 El coach solo revisa tres: SITUACION_ACTUAL, OBJETIVO y CAUSA_RAIZ (ver {@link #esRevisablePorElCoach()}).
 *    Son las secciones donde el error de método es más caro: si el problema está mal planteado
 *    o la causa es una hipótesis disfrazada, todo lo que sigue se construye torcido.
 */
public enum Seccion {

    ANTECEDENTES,
    SITUACION_ACTUAL,
    OBJETIVO,
    CAUSA_RAIZ,
    CONTRAMEDIDAS,
    PLAN,
    SEGUIMIENTO;

    public boolean esRevisablePorElCoach() {
        return this == SITUACION_ACTUAL || this == OBJETIVO || this == CAUSA_RAIZ;
    }
}
