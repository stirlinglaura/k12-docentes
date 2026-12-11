package uy.k12.docentes.dominio;

/**
 * Se lanza cuando una clase no cumple las reglas (falta un campo, el cronograma no suma...).
 *
 * <p>El mensaje está escrito para la maestra o el maestro: la página lo muestra tal cual.</p>
 */
public class LeccionInvalidaException extends IllegalArgumentException {

    public LeccionInvalidaException(String mensaje) {
        super(mensaje);
    }
}
