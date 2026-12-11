package uy.k12.docentes;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.RouterFunctions;
import org.springframework.web.servlet.function.ServerResponse;

/**
 * Comprueba las páginas de error.
 *
 * <p>🤔 POR QUÉ arranca un servidor de verdad: MockMvc no muestra las páginas de error,
 * porque quien las pide es el servidor (Tomcat) y MockMvc no lo usa.</p>
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class PaginasDeErrorTest {

    @Autowired
    TestRestTemplate navegador;

    /** Agrega, solo durante este test, una dirección que siempre falla. */
    @TestConfiguration
    static class RutaQueFalla {
        @Bean
        RouterFunction<ServerResponse> explota() {
            return RouterFunctions.route()
                    .GET("/explota", pedido -> {
                        throw new IllegalStateException("detalle secreto");
                    })
                    .build();
        }
    }

    private ResponseEntity<String> abrir(String ruta) {
        HttpHeaders cabeceras = new HttpHeaders();
        cabeceras.setAccept(java.util.List.of(MediaType.TEXT_HTML)); // como un navegador
        return navegador.exchange(ruta, HttpMethod.GET, new HttpEntity<>(cabeceras), String.class);
    }

    @Test
    @DisplayName("Una dirección que no existe muestra una página amable")
    void pagina404() {
        ResponseEntity<String> respuesta = abrir("/no-existe");

        assertThat(respuesta.getStatusCode().value()).isEqualTo(404);
        assertThat(respuesta.getBody()).contains("No encontramos esa página", "Volver al inicio");
        assertThat(respuesta.getHeaders()).containsKey("Content-Security-Policy");
    }

    @Test
    @DisplayName("Un error interno muestra una página amable y no revela detalles")
    void pagina500() {
        ResponseEntity<String> respuesta = abrir("/explota");

        assertThat(respuesta.getStatusCode().value()).isEqualTo(500);
        assertThat(respuesta.getBody()).contains("Algo salió mal").doesNotContain("detalle secreto");
        assertThat(respuesta.getHeaders()).containsKey("Content-Security-Policy");
    }
}
