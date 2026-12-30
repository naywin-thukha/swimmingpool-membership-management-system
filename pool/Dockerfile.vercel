FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /app
COPY . .
RUN mvn -q -B clean package -DskipTests

FROM eclipse-temurin:25-jre
COPY --from=build /app/target/*.jar app.jar
ENTRYPOINT ["java", "-Duser.timezone=Asia/Yangon", "-jar", "app.jar"]