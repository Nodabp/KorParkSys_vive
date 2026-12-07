FROM gradle:8.8-jdk17 AS build
WORKDIR /workspace
COPY build.gradle settings.gradle ./
COPY src ./src
RUN printf 'db.url=jdbc:mysql://db:3306/korpark?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Seoul\ndb.username=korpark\nREMOVED_CREDENTIAL=baseline-local-only\n' > src/main/resources/setting.properties
RUN gradle war --no-daemon

FROM tomcat:11.0-jdk17-temurin
COPY --from=build /workspace/build/libs/*.war /usr/local/tomcat/webapps/ROOT.war
