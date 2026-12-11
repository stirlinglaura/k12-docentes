package uy.k12.docentes.aplicacion;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Arma el texto (prompt) que la docente copiará y pegará en su asistente de IA para
 * obtener una clase completa. Es la "plantilla maestra" mejorada.
 *
 * <p>Decisiones de diseño:</p>
 * <ul>
 *   <li>No depende de ningún complemento externo: funciona en cualquier asistente.</li>
 *   <li>Trabaja en DOS etapas (vista previa → materiales finales) para que la docente
 *       revise antes de que se produzca todo.</li>
 *   <li>Lo que la docente deja vacío se marca como [SUPUESTO] en vez de inventarse.</li>
 *   <li>Se pide NO usar nombres ni diagnósticos de estudiantes reales (privacidad).</li>
 * </ul>
 */
@Service
public class GeneradorPrompt {

    /** Largo máximo aceptado por campo: evita pedidos enormes o abusivos. */
    private static final int MAXIMO_POR_CAMPO = 400;

    /**
     * Lo que la IA debe entregar para poder guardar la clase en este sitio.
     *
     * <p>⚠️ CUIDADO: el ejemplo debe ser una clase válida. Hay un test que lo lee igual que si lo
     * hubiera pegado una maestra: si cambia Leccion y no este ejemplo, el test falla.</p>
     */
    private static final String ETAPA_GUARDAR = """

            ETAPA 3 – VERSIÓN PARA GUARDAR EN EL SITIO (solo cuando yo escriba "guardar")
            Entrega la clase aprobada en un único bloque de código JSON, sin comentarios y con \
            exactamente las claves del ejemplo, todas obligatorias. Reglas:
            - "id": corto, en minúsculas sin tildes ni eñes, con guiones en lugar de espacios.
            - "edad", "duracionMin", "desde" y "hasta" son números. El cronograma empieza en 0, no \
            tiene huecos y termina en "duracionMin".
            - "objetivosDocente": 1 o 2. "icono": un solo emoji.
            - "alineacion": "estado" debe incluir la palabra "verificar" y "enlace" empezar con https://.
            - "tipo" de cada ítem de la ficha: DIBUJO, TABLA, COMPLETAR o CASILLAS. En "opciones" van \
            las columnas (TABLA) o las casillas (CASILLAS); en los demás, [].
            - "etiqueta": HECHO, FUENTE, INCLUSION, SEGURIDAD, ENSENANZA o CONTEXTO. Pasa aquí todo \
            lo que marcaste para revisar, también los supuestos; incluye al menos uno.
            - Las listas pueden tener los elementos que hagan falta.
            - Dentro de los textos usa «» en lugar de comillas dobles.

            {
              "id": "ejemplo-de-clase",
              "titulo": "...", "asignatura": "...", "grado": "3.º", "edad": 8, "duracionMin": 50,
              "icono": "📘", "resumen": "...", "preguntaGuia": "...",
              "objetivosDocente": ["..."],
              "objetivoEstudiante": "...",
              "criteriosExito": ["..."],
              "alineacion": { "estado": "Propuesta aproximada: verificar en el programa vigente", \
            "texto": "...", "enlace": "https://www.anep.edu.uy", "enlaceTexto": "..." },
              "vocabulario": [ { "palabra": "...", "explicacion": "..." } ],
              "erroresFrecuentes": ["..."],
              "cronograma": [
                { "desde": 0, "hasta": 10, "etapa": "...", "docente": "...", "estudiantes": "...", "evidencia": "..." },
                { "desde": 10, "hasta": 50, "etapa": "...", "docente": "...", "estudiantes": "...", "evidencia": "..." }
              ],
              "actividad": { "nombre": "...", "proposito": "...", "materiales": ["..."], \
            "organizacion": "...", "pasos": ["..."], "preguntasDocente": ["..."], "seguridad": ["..."], \
            "sinTecnologia": "...", "dentroDelAula": "..." },
              "lectura": { "titulo": "...", "parrafos": ["..."], "preguntas": ["..."] },
              "diapositivas": [ { "titulo": "...", "texto": "...", "visual": "...", "nota": "..." } ],
              "ficha": { "titulo": "...", "instrucciones": "...", "items": [
                { "tipo": "TABLA", "titulo": "...", "consigna": "...", "opciones": ["..."] },
                { "tipo": "DIBUJO", "titulo": "...", "consigna": "...", "opciones": [] }
              ] },
              "listaCotejo": ["..."],
              "accesibilidad": [ { "necesidad": "...", "estrategia": "..." } ],
              "notasDocente": ["..."],
              "revisar": [ { "etiqueta": "FUENTE", "texto": "..." } ]
            }
            """;

    private final boolean guardadoHabilitado;

    /** Si el sitio no permite guardar clases, el texto no le pide a la IA la versión para guardar. */
    public GeneradorPrompt(@Value("${k12.guardado.habilitado}") boolean guardadoHabilitado) {
        this.guardadoHabilitado = guardadoHabilitado;
    }

    public String construir(DatosClase d) {
        // Cada dato pasa por limpiar(): recorta espacios, limita el largo y,
        // si quedó vacío, lo declara como supuesto.
        String asignatura = limpiar(d.asignatura());
        String edad = limpiar(d.edad());

        return """
                Actúa como maestra o maestro experto/a en educación primaria de Uruguay, con experiencia \
                en didáctica de %s, evaluación formativa y Diseño Universal para el Aprendizaje (DUA).

                DATOS DE LA CLASE
                - Localidad y contexto escolar: %s
                - Grado y edad: %s (%s años)
                - Asignatura o área: %s
                - Tema: %s
                - Duración: %s minutos
                - Cantidad de estudiantes: %s
                - Conocimientos previos: %s
                - Recursos y espacios disponibles: %s
                - Necesidades del grupo (sin nombres ni diagnósticos de estudiantes reales): %s

                REGLAS
                1. Usa español claro y apropiado para niños de %s años, con ejemplos del entorno local.
                2. Plantea como máximo 2 objetivos observables. Cada actividad, criterio de éxito y \
                instrumento de evaluación debe responder a esos objetivos.
                3. Deja unos 5 minutos de margen para transiciones y dilo en el cronograma. La suma de \
                los momentos debe dar exactamente %s minutos.
                4. Para la alineación con el programa vigente de ANEP (Educación Básica Integrada), cita \
                solo lo que puedas verificar y da el enlace. Si no puedes consultarlo, escribe \
                "no verificado" y ofrece una alineación aproximada. No inventes códigos, competencias \
                ni citas.
                5. Incluye errores frecuentes del alumnado y una pregunta del docente que ayude a descubrirlos.
                6. Propón siempre una variante sin tecnología y una variante dentro del aula.
                7. No uses nombres ni diagnósticos de estudiantes reales.
                8. Marca lo que debo revisar con estas etiquetas: [REVISAR–HECHO], [REVISAR–FUENTE], \
                [REVISAR–INCLUSIÓN], [REVISAR–SEGURIDAD], [REVISAR–ENSEÑANZA]. Si asumes información que \
                no te di, escribe [SUPUESTO].

                ETAPA 1 – SOLO VISTA PREVIA (no crees archivos todavía)
                Muéstrame: objetivos (versión docente y versión para niños), alineación curricular, \
                cronograma, descripción de la actividad, esquema de diapositivas (6 a 8), un fragmento \
                de la lectura, un boceto de la ficha, la lista de supuestos y 3 preguntas para ajustar la \
                propuesta. Espera mi aprobación.

                ETAPA 2 – MATERIALES FINALES (solo cuando yo apruebe)
                Plan docente completo, presentación, actividad detallada, lectura para estudiantes de \
                %s palabras con 2 preguntas de comprensión y 1 para pensar, ficha imprimible con \
                autoevaluación y ticket de salida (se puede responder hablando, dibujando o escribiendo), \
                lista de cotejo con tres niveles (con autonomía / con apoyo / en proceso) y versiones \
                accesibles.

                ANTES DE ENTREGAR, VERIFICA
                Duración total correcta, objetivos-actividades-evaluación alineados, lenguaje adecuado a \
                la edad, fuentes identificadas, afirmaciones dudosas señaladas, adaptaciones aplicables, \
                hojas legibles al imprimir y ningún dato personal de estudiantes.
                """.formatted(
                asignatura,
                limpiar(d.contexto()),
                limpiar(d.grado()), edad,
                asignatura,
                limpiar(d.tema()),
                limpiar(d.duracion()),
                limpiar(d.estudiantes()),
                limpiar(d.conocimientosPrevios()),
                limpiar(d.recursos()),
                limpiar(d.necesidades()),
                edad,
                limpiar(d.duracion()),
                limpiar(d.palabrasLectura())) + (guardadoHabilitado ? ETAPA_GUARDAR : "");
    }

    /**
     * Limpia un dato del formulario. Si es nulo o vacío devuelve un marcador de supuesto.
     * Nota de seguridad: aquí no hace falta "escapar" HTML porque Thymeleaf (th:text)
     * lo hace al mostrar el resultado.
     */
    private String limpiar(String valor) {
        if (valor == null || valor.isBlank()) {
            return "[SUPUESTO: no informado]";
        }
        String limpio = valor.strip().replaceAll("\\s+", " ");
        return limpio.length() > MAXIMO_POR_CAMPO ? limpio.substring(0, MAXIMO_POR_CAMPO) : limpio;
    }
}
