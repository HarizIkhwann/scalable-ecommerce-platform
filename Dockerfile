# Builds any one service: --build-arg SERVICE=catalog
# /data is where a service may keep files on a volume.
FROM maven:3.9-eclipse-temurin-21 AS build
ARG SERVICE
WORKDIR /workspace
COPY pom.xml .
COPY services services
RUN --mount=type=cache,target=/root/.m2 mvn -B -ntp -q -DskipTests -pl services/${SERVICE} -am package

FROM eclipse-temurin:21-jre-alpine
ARG SERVICE
RUN adduser -D -H app && mkdir /data && chown app /data
COPY --from=build /workspace/services/${SERVICE}/target/app.jar /app.jar
USER app
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=70"
ENTRYPOINT ["java", "-jar", "/app.jar"]
