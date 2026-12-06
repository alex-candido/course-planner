# Estágio 1: compila o CSS (Tailwind) e copia o Alpine.js e o htmx para src/main/resources/static/
FROM node:22-alpine AS assets
WORKDIR /app
COPY package.json package-lock.json ./
RUN npm ci --no-audit --no-fund
COPY src/main/resources/assets ./src/main/resources/assets
COPY src/main/resources/templates ./src/main/resources/templates
RUN npm run build

# Estágio 2: compila a aplicação com Maven + JDK 21
FROM maven:3-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
COPY --from=assets /app/src/main/resources/static/css/app.css ./src/main/resources/static/css/app.css
COPY --from=assets /app/src/main/resources/static/js ./src/main/resources/static/js
RUN mvn -B -q package -DskipTests

# Estágio 3: roda só com o JRE 21
FROM eclipse-temurin:21-jre
RUN useradd --system --create-home app
WORKDIR /app
COPY --from=build /app/target/course-planner-*.jar /app/app.jar
USER app
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
