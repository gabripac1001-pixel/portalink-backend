# ---------- Etapa 1: construir el .jar ----------
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

# Primero solo el pom, para aprovechar la cache de dependencias.
COPY pom.xml .
RUN mvn -q -B dependency:go-offline

# Ahora el codigo y se compila.
COPY src ./src
RUN mvn -q -B clean package -DskipTests

# ---------- Etapa 2: imagen final, solo para ejecutar ----------
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/portalink-backend-*.jar app.jar

# La plataforma de despliegue define el puerto en la variable PORT.
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
