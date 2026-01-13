FROM maven:3.9.8-eclipse-temurin-21 as builder

WORKDIR /build
COPY pom.xml .
COPY pom.xml booking-service/
RUN mvn dependency:go-offline

COPY . booking-service/
RUN mvn -pl booking-service clean package -DskipTests

FROM eclipse-temurin:21

WORKDIR /app
COPY --from=builder /build/target/*.jar app.jar

EXPOSE 8081

ENTRYPOINT ["java", "-jar", "app.jar"]

