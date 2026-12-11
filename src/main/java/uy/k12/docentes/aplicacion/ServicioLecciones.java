package uy.k12.docentes.aplicacion;

import java.util.List;
import org.springframework.stereotype.Service;
import uy.k12.docentes.dominio.Leccion;
import uy.k12.docentes.dominio.LeccionInvalidaException;
import uy.k12.docentes.dominio.LeccionNoEncontradaException;
import uy.k12.docentes.dominio.interfaces.IConversorLecciones;
import uy.k12.docentes.dominio.interfaces.IRepositorioLecciones;

/**
 * Casos de uso: consultar y guardar clases.
 *
 * <p>Fíjate que depende de la INTERFAZ {@link IRepositorioLecciones}, no de la clase JSON.
 * Spring inyecta la implementación por el constructor (inyección de dependencias).</p>
 */
@Service
public class ServicioLecciones {

    /** Una clase completa ronda los 15.000 caracteres: esto deja margen y frena abusos. */
    private static final int LARGO_MAXIMO = 200_000;

    private final IRepositorioLecciones repositorio;
    private final IConversorLecciones conversor;

    public ServicioLecciones(IRepositorioLecciones repositorio, IConversorLecciones conversor) {
        this.repositorio = repositorio;
        this.conversor = conversor;
    }

    public List<Leccion> listar() {
        return repositorio.todas();
    }

    public Leccion obtener(String id) {
        return repositorio.porId(id).orElseThrow(() -> new LeccionNoEncontradaException(id));
    }

    /**
     * Guarda la clase que la maestra o el maestro pegó como texto.
     *
     * @throws LeccionInvalidaException si el texto no es una clase correcta
     */
    public Leccion guardar(String texto) {
        if (texto == null || texto.isBlank()) {
            throw new LeccionInvalidaException("Pega primero el texto que te dio el asistente de IA");
        }
        if (texto.length() > LARGO_MAXIMO) {
            throw new LeccionInvalidaException("El texto es demasiado largo para ser una clase");
        }
        return repositorio.guardar(conversor.desdeTexto(texto));
    }
}
