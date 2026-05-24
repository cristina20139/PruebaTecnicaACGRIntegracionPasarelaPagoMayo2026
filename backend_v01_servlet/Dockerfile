FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /workspace

COPY pom.xml .
COPY src ./src

RUN mvn -B -DskipTests clean package

FROM tomcat:9.0-jdk21-temurin

ENV CATALINA_HOME=/usr/local/tomcat

WORKDIR ${CATALINA_HOME}

RUN rm -rf ${CATALINA_HOME}/webapps/*

COPY docker/render-entrypoint.sh /usr/local/bin/render-entrypoint.sh
RUN chmod +x /usr/local/bin/render-entrypoint.sh

COPY --from=build /workspace/target/acgr-predial.war ${CATALINA_HOME}/webapps/ROOT.war

EXPOSE 10000

ENTRYPOINT ["/usr/local/bin/render-entrypoint.sh"]
