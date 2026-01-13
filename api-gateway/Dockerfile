FROM maven:3.9.8-eclipse-temurin-21 as builder

WORKDIR /build
COPY ../pom.xml .
COPY pom.xml api-gateway/
RUN mvn dependency:go-offline -DskipTests

COPY .. .
RUN mvn -pl api-gateway clean package -DskipTests

FROM eclipse-temurin:21

WORKDIR /app
COPY --from=builder /build/target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]

