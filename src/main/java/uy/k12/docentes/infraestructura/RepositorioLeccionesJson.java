package uy.k12.docentes.infraestructura;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Repository;
import uy.k12.docentes.dominio.Leccion;
import uy.k12.docentes.dominio.interfaces.IRepositorioLecciones;

/**
 * Implementación del puerto {@link IRepositorioLecciones}: junta dos grupos de clases.
 * <ul>
 *   <li><b>Precargadas</b>: {@code resources/lecciones/*.json}. Vienen dentro del programa.</li>
 *   <li><b>Guardadas</b>: las que se crean desde el sitio, en la carpeta
 *       {@code k12.lecciones.directorio}.</li>
 * </ul>
 * Se leen UNA sola vez, al arrancar, y quedan en memoria.
 */
@Repository
public class RepositorioLeccionesJson implements IRepositorioLecciones {

    private static final Logger LOG = LoggerFactory.getLogger(RepositorioLeccionesJson.class);
    private static final Comparator<Leccion> POR_TITULO = Comparator.comparing(Leccion::titulo);

    private final ObjectMapper objectMapper;
    private final Path directorio;

    /**
     * ⚠️ CUIDADO: varias personas pueden leer mientras otra guarda. La lista nunca se modifica:
     * se reemplaza entera por otra, y "volatile" hace que todos vean la nueva enseguida.
     */
    private volatile List<Leccion> lecciones;

    /** Spring nos entrega el ObjectMapper (el conversor JSON ↔ objetos) ya configurado. */
    public RepositorioLeccionesJson(ObjectMapper objectMapper,
                                    @Value("${k12.lecciones.directorio}") String directorio) {
        this.objectMapper = objectMapper;
        this.directorio = Path.of(directorio);
        try {
            Resource[] archivos = new PathMatchingResourcePatternResolver()
                    .getResources("classpath:lecciones/*.json");
            List<Leccion> todas = new ArrayList<>(Arrays.stream(archivos)
                    .map(recurso -> leer(objectMapper, recurso))
                    .toList());
            exigirIdsUnicos(todas);
            agregarGuardadas(todas);
            this.lecciones = todas.stream().sorted(POR_TITULO).toList();
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudieron cargar las clases", e);
        }
    }

    /**
     * 🤔 POR QUÉ un archivo malo se saltea (y en las precargadas no): estas no pasan por los
     * tests, y un solo archivo dañado no debería dejar sin sitio a todo el mundo.
     */
    private void agregarGuardadas(List<Leccion> todas) throws IOException {
        if (!Files.isDirectory(directorio)) {
            return; // todavía no se guardó ninguna
        }
        try (Stream<Path> rutas = Files.list(directorio)) {
            for (Path ruta : rutas.filter(r -> r.toString().endsWith(".json")).sorted().toList()) {
                try {
                    Leccion leccion = leer(objectMapper, new FileSystemResource(ruta));
                    if (todas.stream().anyMatch(l -> l.id().equals(leccion.id()))) {
                        LOG.warn("Se ignora {}: ya hay otra clase con el id {}", ruta, leccion.id());
                    } else {
                        todas.add(leccion);
                    }
                } catch (UncheckedIOException e) {
                    LOG.warn("Se ignora {}: no es una clase válida", ruta, e);
                }
            }
        }
    }

    // synchronized: si dos personas guardan a la vez, se hace de a una y no se pisan.
    @Override
    public synchronized Leccion guardar(Leccion leccion) {
        // Se recorta para que, con el número agregado, no supere el largo máximo del id
        String base = leccion.id().substring(0, Math.min(60, leccion.id().length()));
        try {
            Files.createDirectories(directorio);
            for (int numero = 1; ; numero++) {
                String id = numero == 1 ? base : base + "-" + numero;
                if (porId(id).isPresent()) {
                    continue; // ocupado: probar con el número siguiente
                }
                Leccion definitiva = leccion.conId(id);
                try {
                    escribir(definitiva);
                } catch (FileAlreadyExistsException e) {
                    continue; // hay un archivo que se salteó al arrancar: no se pisa
                }
                lecciones = Stream.concat(lecciones.stream(), Stream.of(definitiva))
                        .sorted(POR_TITULO).toList();
                return definitiva;
            }
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo guardar la clase", e);
        }
    }

    private void escribir(Leccion leccion) throws IOException {
        byte[] json = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsBytes(leccion);
        // El prefijo evita nombres que Windows reserva, como "con.json" o "nul.json"
        Path archivo = directorio.resolve("clase-" + leccion.id() + ".json");
        Files.write(archivo, json, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE); // falla si ya existe
    }

    /**
     * 🤔 POR QUÉ acá y no en Leccion: una clase sola no puede saber si otra usa su mismo id.
     * El repositorio es quien las ve a todas.
     */
    static void exigirIdsUnicos(List<Leccion> lecciones) {
        Set<String> vistos = new HashSet<>();
        for (Leccion leccion : lecciones) {
            if (!vistos.add(leccion.id())) { // add devuelve false si ya estaba
                throw new IllegalStateException("Hay dos clases con el mismo id: " + leccion.id());
            }
        }
    }

    // Visible dentro del paquete (sin "private") para poder probarlo con JSON incorrecto.
    static Leccion leer(ObjectMapper objectMapper, Resource recurso) {
        // try-with-resources: cierra el archivo automáticamente al terminar
        try (InputStream entrada = recurso.getInputStream()) {
            return ConversorLeccionesJson.lector(objectMapper).readValue(entrada);
        } catch (IOException e) {
            throw new UncheckedIOException("JSON inválido en " + recurso.getFilename(), e);
        }
    }

    @Override
    public List<Leccion> todas() {
        return lecciones;
    }

    @Override
    public Optional<Leccion> porId(String id) {
        return lecciones.stream().filter(l -> l.id().equals(id)).findFirst();
    }
}
