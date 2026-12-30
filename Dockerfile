FROM maven:3.9.9-eclipse-temurin-21 AS builder

WORKDIR /workspace

COPY pom.xml .
COPY infrastructure infrastructure
COPY services services
COPY shared shared

ARG MODULE_PATH
ARG ARTIFACT_ID
ARG SPRING_BOOT_VERSION=3.5.14

RUN mvn -B -DskipTests install
RUN mvn -B -pl "${MODULE_PATH}" -DskipTests package org.springframework.boot:spring-boot-maven-plugin:${SPRING_BOOT_VERSION}:repackage
RUN mkdir -p /app && cp "${MODULE_PATH}/target/${ARTIFACT_ID}-1.0-SNAPSHOT.jar" /app/app.jar

FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

RUN addgroup -S kanban && adduser -S kanban -G kanban
USER kanban

COPY --from=builder /app/app.jar /app/app.jar

ENV JAVA_OPTS=""

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/app.jar"]
