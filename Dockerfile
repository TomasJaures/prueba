# ---------- Etapa 1: compilar el .jar con Maven + JDK 21 ----------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Primero solo el pom para cachear las dependencias entre builds
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

COPY src ./src
RUN mvn -B -q package -DskipTests

# ---------- Etapa 2: imagen final solo con el JRE ----------
FROM eclipse-temurin:21-jre
WORKDIR /app

ENV APP_ENV=production

# Usuario sin privilegios para ejecutar la aplicación
RUN groupadd --system appgroup && useradd --system --gid appgroup --no-create-home appuser

COPY --from=build --chown=appuser:appgroup /app/target/*.jar app.jar

USER appuser

EXPOSE 3001

ENTRYPOINT ["java", "-jar", "app.jar"]
