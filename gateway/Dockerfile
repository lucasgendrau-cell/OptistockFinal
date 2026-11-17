FROM eclipse-temurin:17-jdk-alpine AS build
WORKDIR /app
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw -q -B dependency:go-offline || true
COPY src ./src
RUN ./mvnw -q -B -DskipTests package

FROM eclipse-temurin:17-jre-alpine
RUN apk add --no-cache curl \
    && addgroup -S spring && adduser -S spring -G spring
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
RUN chown spring:spring app.jar
USER spring:spring
EXPOSE 8222
HEALTHCHECK --interval=15s --timeout=5s --start-period=40s --retries=8 \
    CMD curl -f http://localhost:8222/actuator/health || exit 1
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
