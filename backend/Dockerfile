# ---- Etapa de compilación ----
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

COPY pom.xml .
RUN mvn -B -q -DskipTests dependency:go-offline

COPY src ./src
RUN mvn -B -q -DskipTests package

# ---- Etapa de ejecución ----
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

RUN addgroup -S taller && adduser -S taller -G taller
COPY --from=build /app/target/taller220-api-*.jar app.jar
RUN chown -R taller:taller /app
USER taller

EXPOSE 8080
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75 -XX:+UseSerialGC"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
