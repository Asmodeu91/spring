FROM maven:3.9.8-eclipse-temurin-21 as builder

WORKDIR /build
COPY ../pom.xml .
COPY pom.xml eureka-server/
RUN mvn -f eureka-server/pom.xml dependency:go-offline

COPY . eureka-server/
RUN mvn -f eureka-server/pom.xml clean package -DskipTests

FROM eclipse-temurin:21

WORKDIR /app
COPY --from=builder /build/target/*.jar app.jar

EXPOSE 8761

ENTRYPOINT ["java", "-jar", "app.jar"]
