package uy.k12.docentes.dominio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static uy.k12.docentes.dominio.LeccionDePrueba.con;
import static uy.k12.docentes.dominio.LeccionDePrueba.momento;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Tests unitarios de las reglas del dominio: sin Spring, sin JSON y sin web. */
class LeccionTest {

    @Test
    @DisplayName("Un cronograma sin huecos que suma la duración es coherente")
    void cronogramaCorrecto() {
        Leccion leccion = con("prueba", 50, List.of(momento(0, 10), momento(10, 50)));

        assertThat(leccion.cronogramaCoherente()).isTrue();
        assertThat(leccion.minutosPlanificados()).isEqualTo(50);
    }

    @Test
    @DisplayName("No se puede crear una clase con el cronograma mal armado")
    void cronogramaIncorrecto() {
        rechaza(List.of());                                // vacío
        rechaza(List.of(momento(5, 50)));                  // no empieza en 0
        rechaza(List.of(momento(0, 10), momento(15, 50))); // hueco
        rechaza(List.of(momento(0, 30), momento(20, 50))); // superposición
        rechaza(List.of(momento(0, 45)));                  // no llega a la duración
        rechaza(List.of(momento(0, 0), momento(0, 50)));   // momento de 0 minutos
    }

    private static void rechaza(List<Leccion.Momento> cronograma) {
        assertThatThrownBy(() -> con("prueba", 50, cronograma))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("cronograma");
    }

    @Test
    @DisplayName("El id tiene que servir como parte de una URL")
    void idInvalido() {
        for (String id : List.of("", "con espacios", "a/b", "Mayúsculas")) {
            assertThatThrownBy(() -> con(id, 50, List.of(momento(0, 50))))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Test
    @DisplayName("Modificar la lista original no cambia la clase ya creada")
    void listasInmutables() {
        List<Leccion.Momento> original = new ArrayList<>(List.of(momento(0, 50)));
        Leccion leccion = con("prueba", 50, original);

        original.clear();

        assertThat(leccion.cronograma()).hasSize(1);
    }
}
