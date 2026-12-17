
# Etapa 1 BUILD: construir la aplicación

# Descarga una imagen con Maven y Java 21, dentro del sistema de archivos de la imagen docker
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Copia el código fuente.
COPY pom.xml .
COPY src ./src

# Compila el proyecto y genera el JAR.
RUN mvn -B clean package -Dmaven.test.skip=true



# Etapa 2 RUNTIME: ejecutar la aplicación

# Utiliza una imagen más liviana que solamente necesita Java 21.
FROM eclipse-temurin:21-jre-noble
RUN apt-get update && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/*
WORKDIR /app

# Copia el JAR generado.
COPY --from=build /app/target/*.jar app.jar

# Expone el puerto 8080.
EXPOSE 8081

# Ejecuta nuestra aplicación.
ENTRYPOINT ["java", "-jar", "app.jar"]

# El parámetro -t asigna nombre y versión a la imagen. El punto final indica que el contexto de construcción es la carpeta actual.
# docker build -t user-service:1.0 .
# docker images