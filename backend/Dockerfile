FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -B -DskipTests package && \
    find target -maxdepth 1 -type f -name "*.jar" ! -name "*.jar.original" -exec cp {} /app/app.jar \;
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/app.jar ./app.jar
EXPOSE 8080
ENTRYPOINT ["sh", "-c", "java -Dserver.port=${PORT:-8080} -jar app.jar"]
