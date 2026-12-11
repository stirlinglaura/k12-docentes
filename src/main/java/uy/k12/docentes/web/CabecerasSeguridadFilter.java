package uy.k12.docentes.web;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Agrega cabeceras HTTP de seguridad a TODAS las respuestas.
 *
 * <p>La más importante es Content-Security-Policy (CSP): le dice al navegador que solo
 * ejecute scripts y estilos que vengan de este mismo sitio. Por eso en las plantillas NO
 * hay {@code <script>} ni {@code style="..."} escritos dentro del HTML.</p>
 */
@Component
public class CabecerasSeguridadFilter extends OncePerRequestFilter {

    private static final String CSP = "default-src 'self'; img-src 'self' data:; "
            + "style-src 'self'; script-src 'self'; base-uri 'self'; "
            + "form-action 'self'; frame-ancestors 'self'";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain cadena) throws ServletException, IOException {
        response.setHeader("Content-Security-Policy", CSP);
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("Referrer-Policy", "strict-origin-when-cross-origin");
        cadena.doFilter(request, response); // continúa con el resto de la cadena
    }
}
