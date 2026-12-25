FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY pom.xml .
COPY src ./src
COPY reports ./reports
ARG MAVEN_PROFILES=
RUN if [ -n "$MAVEN_PROFILES" ]; then mvn -B -DskipTests -P"$MAVEN_PROFILES" package; else mvn -B -DskipTests package; fi

FROM eclipse-temurin:17-jre
WORKDIR /app
RUN useradd --system --uid 10001 --create-home clinic && mkdir -p /var/lib/smart-clinic/private-uploads && chown -R clinic:clinic /var/lib/smart-clinic
COPY --from=build --chown=clinic:clinic /workspace/target/*.jar /app/app.jar
COPY --from=build --chown=clinic:clinic /workspace/reports /app/reports
USER clinic
EXPOSE 8080
ENTRYPOINT ["java","-XX:MaxRAMPercentage=75.0","-jar","/app/app.jar"]
