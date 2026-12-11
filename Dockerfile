# ---------- Etapa 1: compilar ----------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
# Primero el pom, así Docker guarda las dependencias en caché
COPY pom.xml .
RUN mvn -q -B dependency:go-offline
COPY src ./src
RUN mvn -q -B -DskipTests package

# ---------- Etapa 2: ejecutar (imagen liviana) ----------
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/k12-docentes.jar app.jar

# Memoria ajustada al plan gratuito de Render (512 MB)
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=65 -XX:+UseSerialGC -Xss512k"

# Usuario sin privilegios (buena práctica de seguridad)
RUN useradd --system --no-create-home appuser \
    && mkdir -p /app/datos/lecciones && chown -R appuser /app/datos
USER appuser

# Sin usuarios ni contraseñas, en el sitio público no se permite guardar clases.
# Ojo al activarlo: el plan gratuito de Render borra /app/datos en cada reinicio.
ENV K12_GUARDADO=false

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
