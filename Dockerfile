FROM maven:3-eclipse-temurin-21 AS build
WORKDIR /build
COPY pom.xml .
COPY src ./src
RUN mvn -B -DskipTests package dependency:copy-dependencies -DincludeScope=runtime

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /build/target/reciclo-0.1.0-SNAPSHOT.jar ./reciclo.jar
COPY --from=build /build/target/dependency ./lib
ENTRYPOINT ["java", "-cp", "/app/reciclo.jar:/app/lib/*", "br.educacao.senai.fatesg.reciclo.RecicloApplication"]
