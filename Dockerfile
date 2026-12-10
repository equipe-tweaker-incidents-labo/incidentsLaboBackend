FROM eclipse-temurin:25-jre-alpine
RUN addgroup -S equipe07 && adduser -S equipe07 -G equipe07
WORKDIR /app
COPY target/*.jar app.jar
USER equipe07
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]