# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## What this is

Server-rendered site (Java 21, Spring Boot 3.5, Thymeleaf, vanilla JS/CSS) giving Uruguayan primary-school teachers ready-to-use lessons, plus a generator that assembles a prompt to paste into an AI assistant (the app itself calls no AI API). There is no database, and by design no teacher or student data is stored.

Identifiers, comments, tests and UI text are all in Spanish; keep it that way. Comments are deliberately didactic (they explain the "why" for someone learning).

## Commands

Requires JDK 21 and Maven 3.9+ (there is no `mvnw` wrapper).

```bash
mvn spring-boot:run                        # http://localhost:8080 (override with the PORT env var)
mvn test                                   # all tests
mvn test -Dtest=AplicacionTests#escapaHtml # a single test
mvn package                                # target/k12-docentes.jar
```

No linter is configured. Thymeleaf caching is on and devtools is absent, so restart to see template changes.

## Architecture

Simplified clean architecture under `uy.k12.docentes`; dependencies point inward to `dominio`, which may only use the JDK (`ArquitecturaTest` enforces this with ArchUnit):

- `dominio`: the `Leccion` record (with nested records for each section) and the `IRepositorioLecciones` port. Convention for every layer: interfaces go in an `interfaces` subpackage of their layer and are prefixed with `I`.
- `aplicacion`: `ServicioLecciones` (lesson queries) and `GeneradorPrompt` / `DatosClase` (the generator).
- `infraestructura`: `RepositorioLeccionesJson` loads every `resources/lecciones/*.json` once at startup into an immutable list.
- `web`: controllers, plus the filter that sets the security headers.

### Lessons are data

Adding a lesson means adding a JSON file to `resources/lecciones/`, with no Java changes. The same shape spans three places: JSON keys ↔ `Leccion` record components ↔ expressions in `leccion.html` / `ficha.html`. Changing a field means changing all three.

- `Leccion` and its nested records enforce the content rules in their constructors (all fields required, gapless `cronograma` ending at `duracionMin`, http(s) link, 1–2 objectives...), throwing `LeccionInvalidaException` with a message shown verbatim to teachers. An invalid *bundled* lesson stops the app from starting, by design; an invalid *saved* one is skipped with a warning.
- Saved lessons: `/guardar` accepts JSON pasted from the AI assistant and writes it to `k12.lecciones.directorio` (default `datos/lecciones`; tests override it in `src/test/resources/config/`). `K12_GUARDADO=false` in the Dockerfile disables this in production because there is no auth and Render's free disk is ephemeral.
- The JSON example in `GeneradorPrompt.ETAPA_GUARDAR` is a fourth copy of the lesson shape; a test fails if it drifts.
- Tests iterate over all lessons and enforce: 1–2 `objetivosDocente`; non-empty `revisar`; `alineacion.estado` contains "verificar".
- `ficha.items[].tipo` drives a `th:switch` in `ficha.html` (enum `TipoItem`; `COMPLETAR` is the default case, so a new value needs its own `th:case`).
- `revisar[].etiqueta` (enum `Etiqueta`) maps to both `Revision.titulo()` and a `.rev-*` class in `app.css`.

### Generator

Form input `name`s in `generador.html` must match the `DatosClase` components. `GeneradorPrompt` fills a text block using positional `%s`, so adding or moving a placeholder requires reordering the `.formatted(...)` arguments. Every field goes through `limpiar()` (400-char cap, blank becomes a `[SUPUESTO…]` marker).

## Constraints

- **Strict CSP** (`CabecerasSeguridadFilter`): no inline `<script>`, `style="..."` or `on*` handlers, and no external CDNs or fonts. Behavior goes in `app.js` through one delegated click listener keyed on `data-accion`.
- **Escaping**: use `th:text`, never `th:utext`, for user input; `GeneradorPrompt` relies on it.
- **Accessibility and printing are features**: preserve the skip link, visible focus, table `scope`/captions, high-contrast mode and print styles (`.sin-imprimir`).
- **Static files are cached for 7 days without fingerprinting**, so returning visitors may see stale CSS/JS after a deploy.

## Deployment

Render's free plan (512 MB) via `render.yaml` + `Dockerfile`, with auto-deploy on every push and health check at `/actuator/health`. The Docker build uses `-DskipTests`, so nothing runs the tests before a deploy (only startup validation catches bad lessons): run `mvn test` before pushing.
