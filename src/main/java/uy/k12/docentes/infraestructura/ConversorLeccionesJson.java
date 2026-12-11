package uy.k12.docentes.infraestructura;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectReader;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import com.fasterxml.jackson.databind.exc.MismatchedInputException;
import com.fasterxml.jackson.databind.exc.UnrecognizedPropertyException;
import org.springframework.stereotype.Component;
import uy.k12.docentes.dominio.Leccion;
import uy.k12.docentes.dominio.LeccionInvalidaException;
import uy.k12.docentes.dominio.interfaces.IConversorLecciones;

/** Convierte el JSON pegado en una clase y traduce los errores técnicos a mensajes claros. */
@Component
public class ConversorLeccionesJson implements IConversorLecciones {

    private final ObjectReader lector;

    public ConversorLeccionesJson(ObjectMapper objectMapper) {
        this.lector = lector(objectMapper);
    }

    /**
     * ⚠️ CUIDADO: Spring configura Jackson para IGNORAR claves desconocidas. Acá se pide lo
     * contrario, así una clave mal escrita ("titlo") da error en vez de perderse.
     */
    static ObjectReader lector(ObjectMapper objectMapper) {
        return objectMapper.readerFor(Leccion.class)
                .with(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
    }

    @Override
    public Leccion desdeTexto(String texto) {
        // Los asistentes suelen rodear el JSON con frases o con ```json: se toma de { a }.
        int inicio = texto.indexOf('{');
        int fin = texto.lastIndexOf('}');
        if (inicio < 0 || fin < inicio) {
            throw new LeccionInvalidaException(
                    "No encontramos la clase en el texto. Copia el bloque completo, desde { hasta }");
        }
        try {
            return lector.readValue(texto.substring(inicio, fin + 1));
        } catch (JsonProcessingException e) {
            throw new LeccionInvalidaException(explicar(e));
        }
    }

    private static String explicar(JsonProcessingException error) {
        // Si la regla que falló es del dominio, Jackson la trae "envuelta" como causa
        for (Throwable causa = error; causa != null; causa = causa.getCause()) {
            if (causa instanceof LeccionInvalidaException) {
                return causa.getMessage();
            }
        }
        return switch (error) {
            case UnrecognizedPropertyException e -> "La clave '" + e.getPropertyName() + "' no existe";
            case InvalidFormatException e -> "El valor '" + e.getValue() + "' no es válido" + lugar(e);
            case MismatchedInputException e -> "Hay un dato con un formato inesperado" + lugar(e);
            default -> "El texto está incompleto o mal escrito" + (error.getLocation() == null ? ""
                    : " (cerca de la línea " + error.getLocation().getLineNr() + " del bloque)");
        };
    }

    /** Dónde está el error, por ejemplo: " en 'cronograma.desde'". */
    private static String lugar(MismatchedInputException error) {
        String camino = String.join(".", error.getPath().stream()
                .map(paso -> paso.getFieldName())
                .filter(nombre -> nombre != null) // los pasos sin nombre son posiciones de una lista
                .toList());
        return camino.isEmpty() ? "" : " en '" + camino + "'";
    }
}
