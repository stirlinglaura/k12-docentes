package uy.k12.docentes.dominio.interfaces;

import java.util.List;
import java.util.Optional;
import uy.k12.docentes.dominio.Leccion;

/**
 * "Puerto" del dominio: dice QUÉ necesitamos (obtener clases) sin decir CÓMO.
 *
 * <p>Hoy las clases se leen de archivos JSON; mañana podrían venir de una base de datos
 * sin tocar el dominio ni los controladores. Esa es la gracia de depender de una interfaz.</p>
 */
public interface IRepositorioLecciones {

    /** Todas las clases disponibles, ordenadas por título. */
    List<Leccion> todas();

    /** Busca una clase por su identificador (por ejemplo "geometria"). */
    Optional<Leccion> porId(String id);

    /**
     * Guarda una clase nueva. Nunca pisa otra: si el id ya existe, le agrega un número.
     *
     * @return la clase guardada, con su id definitivo
     */
    Leccion guardar(Leccion leccion);
}
