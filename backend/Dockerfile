FROM maven:3.9.6-eclipse-temurin-21-alpine AS build
WORKDIR /app

COPY pom.xml ./
COPY src ./src

RUN mvn clean package -DskipTests

FROM eclipse-temurin:21-jre-alpine
RUN addgroup -S lysandri && adduser -S lysandri -G lysandri
WORKDIR /app
COPY --from=build /app/target/lysandri-backend-1.0.0-SNAPSHOT.jar app.jar

USER lysandri:lysandri
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
