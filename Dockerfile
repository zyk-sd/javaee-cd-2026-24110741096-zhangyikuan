FROM tomcat:9.0-jdk11-temurin
ENV TZ=Asia/Shanghai \
    JAVA_OPTS="-Duser.timezone=Asia/Shanghai -Dfile.encoding=UTF-8"
RUN rm -rf /usr/local/tomcat/webapps/*
COPY target/gamepal.war /usr/local/tomcat/webapps/ROOT.war
EXPOSE 8080
CMD ["catalina.sh", "run"]
