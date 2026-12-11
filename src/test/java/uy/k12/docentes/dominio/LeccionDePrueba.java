package uy.k12.docentes.dominio;

import java.util.List;
import uy.k12.docentes.dominio.Leccion.Momento;

/**
 * Fábrica de clases mínimas para los tests.
 *
 * <p>🤔 POR QUÉ existe: Leccion tiene muchos campos. Así cada test escribe solo
 * lo que le importa y el resto lleva un valor de relleno.</p>
 */
public final class LeccionDePrueba {

    private LeccionDePrueba() { }

    public static Leccion con(String id, int duracionMin, List<Momento> cronograma) {
        return new Leccion(id, "Título", "Asignatura", "3.º", 8, duracionMin, "🔺", "Resumen",
                "¿Pregunta?", List.of("Objetivo"), "Objetivo", List.of("Criterio"),
                new Leccion.Alineacion("Verificar", "Texto", "https://ejemplo.uy", "Fuente"),
                List.of(), List.of(), cronograma,
                new Leccion.Actividad("Nombre", "Propósito", List.of(), "Grupos", List.of(),
                        List.of(), List.of(), "Variante", "Variante"),
                new Leccion.Lectura("Lectura", List.of(), List.of()), List.of(),
                new Leccion.Ficha("Ficha", "Instrucciones", List.of()),
                List.of(), List.of(), List.of(),
                List.of(new Leccion.Revision(Leccion.Etiqueta.FUENTE, "Texto")));
    }

    public static Momento momento(int desde, int hasta) {
        return new Momento(desde, hasta, "Etapa", "Docente", "Estudiantes", "Evidencia");
    }
}
