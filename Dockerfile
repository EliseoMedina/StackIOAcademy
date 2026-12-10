# =============================================================================
# Etapa 1: Compilación y empaquetado del WAR con Maven y Java 17
# =============================================================================
FROM maven:3.9.9-eclipse-temurin-17 AS builder
WORKDIR /app

COPY pom.xml .
RUN mvn -B dependency:go-offline

COPY src ./src
RUN mvn -B clean package -DskipTests

# =============================================================================
# Etapa 2: Ejecución en Apache Tomcat 10.1 compatible con Google Cloud Run
# =============================================================================
FROM tomcat:10.1-jdk17-temurin

# Eliminar aplicaciones por defecto de Tomcat
RUN rm -rf /usr/local/tomcat/webapps/*

# Desplegar el WAR en la raíz (/)
COPY --from=builder /app/target/stackio-academy.war /usr/local/tomcat/webapps/ROOT.war

# Cloud Run inyecta la variable de entorno PORT (por defecto 8080)
ENV PORT=8080
EXPOSE 8080

# Ajustar dinámicamente el puerto HTTP de Tomcat antes de iniciar
CMD ["sh", "-c", "sed -i \"s/port=\\\"8080\\\"/port=\\\"${PORT}\\\"/g\" /usr/local/tomcat/conf/server.xml && catalina.sh run"]
