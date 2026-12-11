package uy.k12.docentes.dominio;

/** Se lanza cuando alguien pide una clase que no existe. La capa web la convierte en un 404. */
public class LeccionNoEncontradaException extends RuntimeException {

    public LeccionNoEncontradaException(String id) {
        super("No existe la clase: " + id);
    }
}
