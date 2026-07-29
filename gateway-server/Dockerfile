# Étape 1 : build avec Maven
FROM maven:3.9-eclipse-temurin-24-alpine AS build

WORKDIR /build
COPY . .
RUN mvn clean package -DskipTests

# Étape 2 : image finale minimaliste avec JRE uniquement
FROM eclipse-temurin:24-jre-alpine

RUN apk add --no-cache curl

WORKDIR /app

# Copier le jar compilé depuis l'étape de build
COPY --from=build /build/target/*.jar app.jar
# Copier du script de demarrage
COPY wait-for-dependencies.sh /wait-for-dependencies.sh
RUN chmod +x /wait-for-dependencies.sh

EXPOSE 8080

ENTRYPOINT ["/wait-for-dependencies.sh"]
