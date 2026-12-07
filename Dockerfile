# syntax=docker/dockerfile:1

# ---- build stage: compile the WAR with Maven ----
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build

# download dependencies first so they are cached between source changes
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

COPY src ./src
RUN mvn -B -q package -DskipTests

# ---- runtime stage: Tomcat 9 (javax.servlet / Servlet 4.0) ----
FROM tomcat:9.0-jre17-temurin

# the app writes uploaded images (and reads the SMTP password) under
# ${user.home}/iti-store, so run as a non-root user with a real home folder
RUN groupadd --system app \
    && useradd --system --gid app --create-home --home-dir /home/app app \
    && mkdir -p /home/app/iti-store/images \
    && rm -rf /usr/local/tomcat/webapps/* \
    && chown -R app:app /home/app /usr/local/tomcat

# deployed as /iti-store: the app has that context path hard-coded in links
COPY --from=build --chown=app:app /build/target/iti-store.war /usr/local/tomcat/webapps/iti-store.war

USER app
VOLUME ["/home/app/iti-store"]
EXPOSE 8080

CMD ["catalina.sh", "run"]
