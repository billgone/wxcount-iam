#
# Copyright (c) 2026 Yiting Qiang
# SPDX-License-Identifier: MPL-2.0
#

FROM bellsoft/liberica-openjdk-debian:25

WORKDIR /app

COPY wxcount-iam-app/target/docker/app.jar /app/app.jar

RUN groupadd --gid 1000 wxcount-iam \
    && useradd --uid 1000 --gid wxcount-iam --create-home --shell /usr/sbin/nologin wxcount-iam

RUN mkdir -p /data/idp && chown wxcount-iam:wxcount-iam /data/idp
USER wxcount-iam

EXPOSE 28080

ENV SERVER_PORT=28080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
