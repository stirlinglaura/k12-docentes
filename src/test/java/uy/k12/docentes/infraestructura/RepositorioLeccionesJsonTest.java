package uy.k12.docentes.infraestructura;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static uy.k12.docentes.dominio.LeccionDePrueba.con;
import static uy.k12.docentes.dominio.LeccionDePrueba.momento;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;
import uy.k12.docentes.dominio.Leccion;

/** Comprueba que una clase mal escrita impida arrancar, con un mensaje que ayude a corregirla. */
class RepositorioLeccionesJsonTest {

    // El mismo tipo de ObjectMapper que arma Spring (ignora claves desconocidas por defecto)
    private final ObjectMapper mapper = Jackson2ObjectMapperBuilder.json().build();

    /** Toma geometria.json (que es correcto), le introduce un error y trata de leerlo. */
    private void rechaza(String original, String conError, String pista) throws Exception {
        String json = new ClassPathResource("lecciones/geometria.json")
                .getContentAsString(StandardCharsets.UTF_8);
        assertThat(json).as("el texto a reemplazar existe").contains(original);
        byte[] roto = json.replace(original, conError).getBytes(StandardCharsets.UTF_8);
        ByteArrayResource recurso = new ByteArrayResource(roto) {
            @Override
            public String getFilename() {
                return "rota.json";
            }
        };

        assertThatThrownBy(() -> RepositorioLeccionesJson.leer(mapper, recurso))
                .hasMessageContaining("rota.json")       // dice QUÉ archivo falló...
                .hasStackTraceContaining(pista);         // ...y POR QUÉ
    }

    @Test
    @DisplayName("Los archivos reales se leen bien")
    void archivosReales() {
        assertThatCode(() -> new RepositorioLeccionesJson(mapper, "target/no-existe")).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("Rechaza un cronograma que no suma la duración")
    void cronogramaMal() throws Exception {
        rechaza("\"duracionMin\": 50", "\"duracionMin\": 45", "cronograma");
    }

    @Test
    @DisplayName("Rechaza una clave mal escrita")
    void claveMalEscrita() throws Exception {
        rechaza("\"resumen\"", "\"resumne\"", "Falta el campo 'resumen'");
        rechaza("\"consigna\"", "\"consgina\"", "ficha.items.consigna");
    }

    @Test
    @DisplayName("Rechaza un tipo de ítem o una etiqueta que no existen")
    void valoresDesconocidos() throws Exception {
        rechaza("\"tipo\": \"DIBUJO\"", "\"tipo\": \"DIBUJOS\"", "DIBUJOS");
        rechaza("\"etiqueta\": \"HECHO\"", "\"etiqueta\": \"DATO\"", "DATO");
    }

    @Test
    @DisplayName("Una clase guardada sigue estando, sin cambios, después de reiniciar")
    void sobreviveAlReinicio(@TempDir Path carpeta) {
        RepositorioLeccionesJson antes = new RepositorioLeccionesJson(mapper, carpeta.toString());
        Leccion original = antes.porId("geometria").orElseThrow();

        Leccion guardada = antes.guardar(original); // ese id ya lo usa una precargada
        RepositorioLeccionesJson despues = new RepositorioLeccionesJson(mapper, carpeta.toString());

        assertThat(guardada.id()).isEqualTo("geometria-2");
        assertThat(antes.todas()).contains(guardada);
        assertThat(despues.porId("geometria-2")).contains(guardada);
        assertThat(despues.porId("geometria")).contains(original);
    }

    @Test
    @DisplayName("Un archivo guardado dañado no impide arrancar ni se pisa al guardar")
    void archivoDaniado(@TempDir Path carpeta) throws Exception {
        Path daniado = Files.writeString(carpeta.resolve("clase-nueva.json"), "{ roto");
        RepositorioLeccionesJson repo = new RepositorioLeccionesJson(mapper, carpeta.toString());

        Leccion guardada = repo.guardar(con("nueva", 50, List.of(momento(0, 50))));

        assertThat(guardada.id()).isEqualTo("nueva-2");
        assertThat(daniado).hasContent("{ roto");
    }

    @Test
    @DisplayName("Rechaza dos clases con el mismo id")
    void idRepetido() {
        Leccion leccion = con("repetida", 50, List.of(momento(0, 50)));

        assertThatThrownBy(() -> RepositorioLeccionesJson.exigirIdsUnicos(List.of(leccion, leccion)))
                .hasMessageContaining("repetida");
    }
}
