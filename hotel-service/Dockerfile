FROM maven:3.9.8-eclipse-temurin-21 as builder

WORKDIR /build
COPY pom.xml .
COPY pom.xml hotel-service/
RUN mvn dependency:go-offline

COPY . hotel-service/
RUN mvn -pl hotel-service clean package -DskipTests

FROM eclipse-temurin:21

WORKDIR /app
COPY --from=builder /build/target/*.jar app.jar

EXPOSE 8082

ENTRYPOINT ["java", "-jar", "app.jar"]

