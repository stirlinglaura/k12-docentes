package uy.k12.docentes.dominio;

import java.util.List;
import java.util.Locale;

/**
 * Una clase completa lista para que la maestra o el maestro la use.
 *
 * <p>Es un <b>record</b> de Java: una clase inmutable (no cambia después de creada)
 * que genera sola constructor, getters, equals y toString. Es ideal para datos que
 * solo se leen. Los records anidados describen cada parte de la clase.</p>
 *
 * <p>Los nombres de los campos coinciden con los del archivo JSON
 * (resources/lecciones/*.json): así Jackson convierte JSON → objeto sin código extra.</p>
 */
public record Leccion(
        String id,
        String titulo,
        String asignatura,
        String grado,
        int edad,
        int duracionMin,
        String icono,
        String resumen,
        String preguntaGuia,
        List<String> objetivosDocente,
        String objetivoEstudiante,
        List<String> criteriosExito,
        Alineacion alineacion,
        List<Termino> vocabulario,
        List<String> erroresFrecuentes,
        List<Momento> cronograma,
        Actividad actividad,
        Lectura lectura,
        List<Diapositiva> diapositivas,
        Ficha ficha,
        List<String> listaCotejo,
        List<Adaptacion> accesibilidad,
        List<String> notasDocente,
        List<Revision> revisar) {

    /**
     * 📚 CONCEPTO: el "constructor compacto" corre SIEMPRE que se crea el record, también cuando
     * lo crea Jackson al leer el JSON. Así no puede existir una Leccion inválida: si una clase está
     * mal escrita, no se puede guardar (y si es una precargada, el sitio no arranca).
     */
    public Leccion {
        exigirTexto(id, "id");
        if (!id.matches("[a-z0-9-]{1,80}")) { // el id forma parte de la URL: /clases/{id}
            throw new LeccionInvalidaException(
                    "El id '" + id + "' solo puede tener minúsculas sin tilde, números y guiones (hasta 80)");
        }
        exigirTexto(titulo, "titulo");
        exigirTexto(asignatura, "asignatura");
        exigirTexto(grado, "grado");
        exigirTexto(icono, "icono");
        exigirTexto(resumen, "resumen");
        exigirTexto(preguntaGuia, "preguntaGuia");
        exigirTexto(objetivoEstudiante, "objetivoEstudiante");
        if (edad <= 0) {
            throw new LeccionInvalidaException("Falta 'edad' o no es mayor que cero");
        }
        exigir(alineacion, "alineacion");
        exigir(actividad, "actividad");
        exigir(lectura, "lectura");
        exigir(ficha, "ficha");

        // 🤔 POR QUÉ copiar: "record" no vuelve inmutables a sus listas; List.copyOf sí.
        objetivosDocente = copiar(objetivosDocente, "objetivosDocente");
        criteriosExito = copiar(criteriosExito, "criteriosExito");
        vocabulario = copiar(vocabulario, "vocabulario");
        erroresFrecuentes = copiar(erroresFrecuentes, "erroresFrecuentes");
        cronograma = copiar(cronograma, "cronograma");
        diapositivas = copiar(diapositivas, "diapositivas");
        listaCotejo = copiar(listaCotejo, "listaCotejo");
        accesibilidad = copiar(accesibilidad, "accesibilidad");
        notasDocente = copiar(notasDocente, "notasDocente");
        revisar = copiar(revisar, "revisar");

        if (objetivosDocente.isEmpty() || objetivosDocente.size() > 2) {
            throw new LeccionInvalidaException("'objetivosDocente' debe tener 1 o 2 objetivos");
        }
        if (revisar.isEmpty()) {
            throw new LeccionInvalidaException("'revisar' debe tener al menos una nota");
        }

        // ⚠️ CUIDADO: acá los campos todavía no están asignados. Por eso se llama a un método
        // static que recibe los datos, y no a cronogramaCoherente().
        if (!esCoherente(cronograma, duracionMin)) {
            throw new LeccionInvalidaException("El cronograma de '" + id + "' debe empezar en 0, "
                    + "no tener huecos y terminar en el minuto " + duracionMin);
        }
    }

    private static <T> T exigir(T valor, String campo) {
        if (valor == null) {
            throw new LeccionInvalidaException("Falta el campo '" + campo + "'");
        }
        return valor;
    }

    private static void exigirTexto(String valor, String campo) {
        if (exigir(valor, campo).isBlank()) {
            throw new LeccionInvalidaException("El campo '" + campo + "' está vacío");
        }
    }

    private static <T> List<T> copiar(List<T> lista, String campo) {
        for (T elemento : exigir(lista, campo)) {
            if (elemento == null) {
                throw new LeccionInvalidaException("La lista '" + campo + "' tiene un elemento vacío");
            }
        }
        return List.copyOf(lista);
    }

    /** Relación (aproximada) con el programa oficial. Siempre debe verificarla el docente. */
    public record Alineacion(String estado, String texto, String enlace, String enlaceTexto) {
        public Alineacion {
            exigirTexto(estado, "alineacion.estado");
            if (!estado.toLowerCase(Locale.ROOT).contains("verificar")) {
                throw new LeccionInvalidaException(
                        "'alineacion.estado' debe incluir la palabra «verificar»");
            }
            exigirTexto(texto, "alineacion.texto");
            exigirTexto(enlace, "alineacion.enlace");
            // ⚠️ CUIDADO: un enlace "javascript:..." podría ejecutar código al hacer clic.
            if (!enlace.matches("https?://\\S+")) {
                throw new LeccionInvalidaException("'alineacion.enlace' debe empezar con https://");
            }
            exigirTexto(enlaceTexto, "alineacion.enlaceTexto");
        }
    }

    /** Palabra clave con su explicación para niños. */
    public record Termino(String palabra, String explicacion) {
        public Termino {
            exigir(palabra, "vocabulario.palabra");
            exigir(explicacion, "vocabulario.explicacion");
        }
    }

    /** Un momento del cronograma: desde el minuto X hasta el minuto Y. */
    public record Momento(int desde, int hasta, String etapa, String docente,
                          String estudiantes, String evidencia) {
        public Momento {
            exigir(etapa, "cronograma.etapa");
            exigir(docente, "cronograma.docente");
            exigir(estudiantes, "cronograma.estudiantes");
            exigir(evidencia, "cronograma.evidencia");
        }

        /** Minutos que dura este momento. */
        public int minutos() {
            return hasta - desde;
        }
    }

    public record Actividad(String nombre, String proposito, List<String> materiales,
                            String organizacion, List<String> pasos,
                            List<String> preguntasDocente, List<String> seguridad,
                            String sinTecnologia, String dentroDelAula) {
        public Actividad {
            exigir(nombre, "actividad.nombre");
            exigir(proposito, "actividad.proposito");
            materiales = copiar(materiales, "actividad.materiales");
            exigir(organizacion, "actividad.organizacion");
            pasos = copiar(pasos, "actividad.pasos");
            preguntasDocente = copiar(preguntasDocente, "actividad.preguntasDocente");
            seguridad = copiar(seguridad, "actividad.seguridad");
            exigir(sinTecnologia, "actividad.sinTecnologia");
            exigir(dentroDelAula, "actividad.dentroDelAula");
        }
    }

    public record Lectura(String titulo, List<String> parrafos, List<String> preguntas) {
        public Lectura {
            exigir(titulo, "lectura.titulo");
            parrafos = copiar(parrafos, "lectura.parrafos");
            preguntas = copiar(preguntas, "lectura.preguntas");
        }
    }

    public record Diapositiva(String titulo, String texto, String visual, String nota) {
        public Diapositiva {
            exigir(titulo, "diapositivas.titulo");
            exigir(texto, "diapositivas.texto");
            exigir(visual, "diapositivas.visual");
            exigir(nota, "diapositivas.nota");
        }
    }

    /** Hoja de trabajo imprimible. Cada ítem tiene un tipo que decide cómo se dibuja. */
    public record Ficha(String titulo, String instrucciones, List<ItemFicha> items) {
        public Ficha {
            exigir(titulo, "ficha.titulo");
            exigir(instrucciones, "ficha.instrucciones");
            items = copiar(items, "ficha.items");
        }
    }

    /**
     * Cómo se dibuja un ítem de la ficha.
     *
     * <p>📚 CONCEPTO: un enum es una lista cerrada de valores. Si el JSON dice "DIBUJOS", falla
     * al arrancar en vez de mostrar una ficha incompleta sin avisar.</p>
     */
    public enum TipoItem {
        /** Cuadro grande. */
        DIBUJO,
        /** Columnas = opciones. */
        TABLA,
        /** Frase con huecos. */
        COMPLETAR,
        /** Lista para tildar. */
        CASILLAS
    }

    public record ItemFicha(TipoItem tipo, String titulo, String consigna, List<String> opciones) {
        public ItemFicha {
            exigir(tipo, "ficha.items.tipo");
            exigir(titulo, "ficha.items.titulo");
            exigir(consigna, "ficha.items.consigna");
            opciones = copiar(opciones, "ficha.items.opciones");
        }
    }

    public record Adaptacion(String necesidad, String estrategia) {
        public Adaptacion {
            exigir(necesidad, "accesibilidad.necesidad");
            exigir(estrategia, "accesibilidad.estrategia");
        }
    }

    /** Qué clase de comprobación se le pide a la maestra o al maestro. */
    public enum Etiqueta { HECHO, FUENTE, INCLUSION, SEGURIDAD, ENSENANZA, CONTEXTO }

    public record Revision(Etiqueta etiqueta, String texto) {
        public Revision {
            exigir(etiqueta, "revisar.etiqueta");
            exigir(texto, "revisar.texto");
        }

        /** Nombre amigable que se muestra en pantalla. */
        public String titulo() {
            return switch (etiqueta) {
                case HECHO -> "Revisar el dato";
                case FUENTE -> "Revisar la fuente";
                case INCLUSION -> "Revisar la inclusión";
                case SEGURIDAD -> "Revisar la seguridad";
                case ENSENANZA -> "Decisión didáctica";
                case CONTEXTO -> "Adaptar al lugar";
                // Sin "default": si se agrega una etiqueta al enum, el compilador obliga a nombrarla acá.
            };
        }
    }

    /** Una copia de esta clase con otro id (un record no se modifica: se crea uno nuevo). */
    public Leccion conId(String nuevoId) {
        return new Leccion(nuevoId, titulo, asignatura, grado, edad, duracionMin, icono, resumen,
                preguntaGuia, objetivosDocente, objetivoEstudiante, criteriosExito, alineacion,
                vocabulario, erroresFrecuentes, cronograma, actividad, lectura, diapositivas, ficha,
                listaCotejo, accesibilidad, notasDocente, revisar);
    }

    /** Suma de los minutos del cronograma (debe coincidir con duracionMin). */
    public int minutosPlanificados() {
        return cronograma.stream().mapToInt(Momento::minutos).sum();
    }

    /**
     * Comprueba que el cronograma empieza en 0, que cada momento arranca donde terminó
     * el anterior y que el total coincide con la duración de la clase.
     * El constructor lo exige, así que para una Leccion ya creada siempre es verdadero.
     */
    public boolean cronogramaCoherente() {
        return esCoherente(cronograma, duracionMin);
    }

    private static boolean esCoherente(List<Momento> cronograma, int duracionMin) {
        int minutoActual = 0;
        for (Momento m : cronograma) {
            if (m.desde() != minutoActual || m.hasta() <= m.desde()) {
                return false;
            }
            minutoActual = m.hasta();
        }
        return minutoActual == duracionMin;
    }
}
