# 🍎 Clases K12 · sitio para docentes de primaria

<sub>Hecho por Laura Stirling (LST)</sub>

🌐 **Ver el sitio:** <https://k12-docentes-pvep.onrender.com>

Sitio web hecho con **Java 21 + Spring Boot 3.5 + Thymeleaf**. Muestra clases listas para usar
(plan de 50 minutos, actividad, lectura para niños, diapositivas, ficha imprimible, lista de cotejo,
accesibilidad y notas «Para revisar») y un **generador** que arma el texto para pedirle una clase nueva
a un asistente de IA.

No usa base de datos: cada clase es un archivo JSON. No pide datos personales de docentes ni de estudiantes.

---

## 1. Abrirlo en VS Code y correrlo

**Necesitas:** JDK 21 y Maven 3.9+ (comprueba con `java -version` y `mvn -version`).
En VS Code instala **Extension Pack for Java** y **Spring Boot Extension Pack**.

```bash
cd C:\Users\stlau\K12\k12-docentes
code .                # abre la carpeta en VS Code
mvn test              # corre las pruebas automáticas
mvn spring-boot:run   # arranca el sitio
```

Abre <http://localhost:8080>.

## 2. Publicarlo en Render y obtener el enlace


1. Crea un repositorio nuevo en GitHub (por ejemplo `k12-docentes`) y sube **el contenido de esta carpeta**
   (que `pom.xml`, `Dockerfile` y `render.yaml` queden en la raíz del repositorio):
   ```bash
   git init
   git add .
   git commit -m "Sitio K12 para docentes"
   git branch -M main
   git remote add origin https://github.com/TU_USUARIO/k12-docentes.git
   git push -u origin main
   ```
2. Entra a <https://render.com>, inicia sesión con GitHub y elige **New → Blueprint**.
   Selecciona el repositorio. Render lee `render.yaml` y crea el sitio con el plan gratuito.
   (Alternativa manual: **New → Web Service → Docker → Free**, Health Check Path `/actuator/health`.)
3. Espera el primer despliegue (varios minutos). Al terminar, Render muestra tu enlace público, algo como
   `https://k12-docentes.onrender.com`. Ese es el enlace que puedes enviar.
4. Cada vez que hagas `git push`, el sitio se actualiza solo.

**Plan gratuito:** si nadie entra durante unos 15 minutos el sitio «se duerme» y la primera visita siguiente
puede tardar cerca de un minuto en abrir. Para uso diario con docentes conviene un plan pago o avisar de esa demora.

## 3. Compartir el enlace

Cada página tiene botones para **copiar el enlace**, **enviarlo por WhatsApp** e **imprimir**.
Los enlaces directos sirven para enviar una clase puntual, por ejemplo `/clases/geometria`.

## 4. Cómo agregar una clase nueva

1. Copia `src/main/resources/lecciones/geometria.json` con otro nombre (por ejemplo `fracciones.json`).
2. Cambia el contenido (el `id` debe ser único y sin espacios).
3. Corre `mvn test`: comprueba que el cronograma sume exactamente la duración de la clase.
   Si algo está mal (cronograma, clave mal escrita, `id` repetido), el sitio no arranca y el error indica qué corregir.

No hace falta tocar código Java.

### Desde el sitio

1. En **Generador**, arma el texto y pégalo en tu asistente de IA.
2. Cuando la clase te guste, escríbele **guardar**: te dará un bloque de texto.
3. Pégalo en **Guardar clase**. Aparecerá en el inicio junto a las demás.

Se guardan en `datos/lecciones/` (se cambia con la variable `K12_DIRECTORIO`). Para borrar una, borra su archivo
y reinicia. Para incluirla en el sitio público, mueve su archivo a `src/main/resources/lecciones/`.

**En Render está apagado** (`K12_GUARDADO=false` en el `Dockerfile`): sin usuarios, cualquiera podría publicar, y el
plan gratuito borra los archivos en cada reinicio.

## 5. Mapa del código 

| Carpeta | Qué hace | Archivos para empezar |
|---|---|---|
| `dominio/` | Qué ES una clase. No depende de Spring. | `Leccion.java`, `interfaces/IRepositorioLecciones.java` |
| `aplicacion/` | Casos de uso: listar clases, armar el prompt. | `ServicioLecciones.java`, `GeneradorPrompt.java` |
| `infraestructura/` | Detalle técnico: leer los JSON. | `RepositorioLeccionesJson.java` |
| `web/` | Recibe pedidos HTTP y elige la página. | `PaginasController.java`, `CabecerasSeguridadFilter.java` |
| `resources/templates/` | Páginas HTML (Thymeleaf). | `leccion.html`, `ficha.html` |
| `resources/lecciones/` | El contenido pedagógico. | `ecosistemas.json`, `geometria.json` |

## 6. Para el revisor adversarial: dónde mirar primero

- **Seguridad web:** `CabecerasSeguridadFilter` (CSP estricta: no hay scripts ni estilos dentro del HTML);
  escape de HTML en el generador (`escapaHtml` en los tests); límites de largo en `GeneradorPrompt`.
- **Sin límite de pedidos:** el generador no tiene control de frecuencia (rate limit). ¿Hace falta?
- **Enlace de WhatsApp:** se arma en `app.js` con `encodeURIComponent`.
- **Docker/Render:** `Dockerfile` (usuario sin privilegios, memoria para 512 MB) y `render.yaml`.
- **Accesibilidad:** salto de contenido, foco visible, tablas con `scope`, alto contraste, impresión.
- **Contenido pedagógico:** las etiquetas «Para revisar» de cada JSON señalan lo que una maestra debe comprobar
  (alineación con el programa de ANEP, definiciones, ejemplos locales, seguridad).
- **Pendiente:** el proyecto no se compiló en el entorno donde se escribió (sin acceso a Maven Central);
  `mvn test` es el primer paso para validarlo.

## 7. Autoría

Proyecto creado por **Laura Stirling (LST)**.

MIT License
