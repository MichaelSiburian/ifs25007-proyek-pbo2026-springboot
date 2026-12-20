
# Build aplikasi menggunakan Java 25
FROM maven:3.9-eclipse-temurin-25 AS build

WORKDIR /app

COPY . .

RUN chmod +x mvnw
RUN ./mvnw -Pproduction clean package -DskipTests

# Jalankan aplikasi menggunakan Java 25
FROM eclipse-temurin:25-jre

WORKDIR /app

COPY --from=build /app/target/ifs25007-proyek-pbo2026-springboot-delshare-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
