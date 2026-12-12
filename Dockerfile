FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY pom.xml mvnw ./
COPY .mvn .mvn
RUN chmod +x mvnw
COPY src src
RUN ./mvnw -B -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app
RUN groupadd --system ordearly && useradd --system --gid ordearly --home-dir /app ordearly
COPY --from=build --chown=ordearly:ordearly /workspace/target/ordearly-0.0.1-SNAPSHOT.jar /app/ordearly.jar
USER ordearly
EXPOSE 8081
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=70.0 -XX:+UseContainerSupport"
ENTRYPOINT ["java", "-jar", "/app/ordearly.jar"]