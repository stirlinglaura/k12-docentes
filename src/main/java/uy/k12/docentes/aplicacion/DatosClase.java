package uy.k12.docentes.aplicacion;

/**
 * Datos que completa la maestra o el maestro en el formulario del generador.
 *
 * <p>Spring MVC rellena este record automáticamente con los campos del formulario
 * (los nombres de los inputs HTML coinciden con los de estos componentes).</p>
 */
public record DatosClase(
        String contexto,
        String grado,
        String edad,
        String asignatura,
        String tema,
        String duracion,
        String estudiantes,
        String conocimientosPrevios,
        String recursos,
        String necesidades,
        String palabrasLectura) {

    /** Valores de ejemplo para que el formulario no aparezca vacío la primera vez. */
    public static DatosClase ejemplo() {
        return new DatosClase(
                "Escuela pública urbana de Montevideo",
                "3.º",
                "8",
                "Matemática",
                "Figuras planas: triángulo, cuadrado, rectángulo y círculo",
                "50",
                "26",
                "Reconocen algunas figuras y cuentan hasta 10",
                "Pizarra, proyector, láminas, palitos, lana, patio",
                "Sin datos personales: por ejemplo, un niño con baja visión y una niña que aprende español",
                "150 a 200");
    }
}
