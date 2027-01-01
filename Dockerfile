# Stage 1: build the React app
FROM node:22-alpine AS frontend
WORKDIR /app/frontend
# Copy the dependency lists first, so Docker can reuse npm ci when only the code changed
COPY frontend/package.json frontend/package-lock.json ./
RUN npm ci
COPY frontend/ ./
RUN npm run build

# Stage 2: build the jar, with the React app inside it
FROM eclipse-temurin:21-jdk AS backend
WORKDIR /app/backend
COPY backend/ ./
COPY --from=frontend /app/frontend/dist /app/frontend/dist
# Tests need a database, so run them before building the image: ./mvnw test
RUN ./mvnw -B -q package -Prelease -DskipTests

# Stage 3: the final image, with only Java and the jar
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=backend /app/backend/target/helpdesk-backend-*.jar app.jar
# Don't run the app as root
RUN useradd --system helpdesk
USER helpdesk
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
