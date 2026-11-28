# Etapa 1: compilar y probar con JDK 21
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
COPY . .
# Quita saltos de línea de Windows y da permiso de ejecución a gradlew
RUN sed -i 's/\r$//' gradlew && chmod +x gradlew
RUN ./gradlew clean test classes --no-daemon

# Etapa 2: ejecutar solo con JRE 21
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/build/classes/java/main /app/classes
ENTRYPOINT ["java", "-cp", "/app/classes", "CentroControl"]