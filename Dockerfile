FROM --platform=$BUILDPLATFORM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build
COPY pom.xml .
COPY src ./src
RUN --mount=type=cache,target=/root/.m2 mvn -B -ntp clean verify

FROM eclipse-temurin:17-jre AS runtime
WORKDIR /app
COPY --from=build /build/target/study-blocks.jar ./study-blocks.jar
USER 10001:10001
ENTRYPOINT ["java", "-jar", "/app/study-blocks.jar"]
EXPOSE 8080
CMD ["serve"]
