FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build/backend/app
COPY ["backend/Spring Boot Project/pom.xml", "pom.xml"]
COPY ["backend/Spring Boot Project/src", "src"]
COPY ["frontend", "/build/frontend"]
RUN mvn -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /build/backend/app/target/ai-chat-application-*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
