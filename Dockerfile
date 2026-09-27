#
# Copyright (c) 2026 Yiting Qiang
# SPDX-License-Identifier: MIT
#

FROM maven:3.9.16-eclipse-temurin-25 AS build

WORKDIR /build

COPY pom.xml ./
COPY .mvn ./.mvn/
COPY wxcount-iam-sdk/pom.xml wxcount-iam-sdk/pom.xml
COPY wxcount-iam-app/pom.xml wxcount-iam-app/pom.xml
COPY wxcount-iam-sdk/src wxcount-iam-sdk/src
COPY wxcount-iam-app/src wxcount-iam-app/src

RUN --mount=type=cache,target=/root/.m2 mvn -q -DskipTests package

FROM bellsoft/liberica-openjdk-debian:25

WORKDIR /app

COPY --from=build /build/wxcount-iam-app/target/*-exec.jar /app/app.jar

RUN groupadd --gid 1000 wxcount-iam \
    && useradd --uid 1000 --gid wxcount-iam --create-home --shell /usr/sbin/nologin wxcount-iam
USER wxcount-iam

EXPOSE 28080

ENV SERVER_PORT=28080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
