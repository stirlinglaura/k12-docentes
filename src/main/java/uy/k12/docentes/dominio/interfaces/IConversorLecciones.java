package uy.k12.docentes.dominio.interfaces;

import uy.k12.docentes.dominio.Leccion;

/**
 * Puerto: convierte un texto en una clase. El dominio no sabe que el formato es JSON.
 */
public interface IConversorLecciones {

    /**
     * @throws uy.k12.docentes.dominio.LeccionInvalidaException si el texto no es una clase correcta
     */
    Leccion desdeTexto(String texto);
}
