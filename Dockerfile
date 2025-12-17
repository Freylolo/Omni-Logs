# Etapa 1: Compilar la aplicación con Maven
FROM maven:3.8-openjdk-8 AS builder

WORKDIR /build

# Copiar archivos de Maven
COPY pom.xml ./

# Descargar dependencias (sin -B para ver progreso)
# Se ignoran los errores si algunas dependencias no están disponibles en repos públicos
RUN mvn dependency:resolve dependency:resolve-plugins || true

# Copiar código fuente
COPY src ./src

# Compilar la aplicación (esto descargará cualquier dependencia faltante)
RUN mvn clean package -DskipTests

# Etapa 2: Imagen final
FROM eclipse-temurin:8-jre-alpine

# Add Maintainer Info
LABEL maintainer="steven.alvarado@sasf.net"

# Add a volume pointing to /tmp
VOLUME /omapi

WORKDIR /app

# Copiar el JAR compilado desde la etapa anterior
COPY --from=builder /build/target/*.jar app.jar

# Copiar reportes de Jasper
COPY --from=builder /build/src/main/resources/reports/reporteLaboratorio.jasper /reports/reporteLaboratorio.jasper
COPY --from=builder /build/src/main/resources/reports/reporteImagenes.jasper /reports/reporteImagenes.jasper
COPY --from=builder /build/src/main/resources/reports/reporte_detalles.jasper /reports/reporte_detalles.jasper
COPY --from=builder /build/src/main/resources/reports/detallePago.jasper /reports/detallePago.jasper
COPY --from=builder /build/src/main/resources/reports/detallePago.jrxml /reports/detallePago.jrxml
COPY --from=builder /build/src/main/resources/reports/pieReporteExamenes.jpg /reports/pieReporteExamenes.jpg
COPY --from=builder /build/src/main/resources/reports/cabeceraReporteExamenes.jpg /reports/cabeceraReporteExamenes.jpg

# Descargar el agente de OpenTelemetry
ADD https://github.com/open-telemetry/opentelemetry-java-instrumentation/releases/download/v1.32.0/opentelemetry-javaagent.jar \
    /app/opentelemetry-javaagent.jar

RUN chmod 644 /app/opentelemetry-javaagent.jar

# Ensure basic networking tools (curl + wget) for healthchecks
RUN apk add --no-cache curl wget

# Run the jar file con OpenTelemetry
ENTRYPOINT ["java", \
    "-javaagent:/app/opentelemetry-javaagent.jar", \
    "-Djava.security.egd=file:/dev/./urandom", \
    "-jar", "/app/app.jar"]