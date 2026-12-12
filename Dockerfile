# Build stage: compile WAR using Maven with JDK 21
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -B
COPY src ./src
RUN mvn clean package -DskipTests -B

# Runtime stage: Apache Tomcat 9 with JDK 21 (required for javax.servlet 4.0)
FROM tomcat:9.0-jdk21-temurin
RUN rm -rf /usr/local/tomcat/webapps/*
COPY --from=build /app/target/gymnastics-centre.war /usr/local/tomcat/webapps/ROOT.war

# Support dynamic PORT injected by cloud hosts (Render, Railway, Koyeb, etc.)
EXPOSE 8080
CMD ["sh", "-c", "sed -i 's/port=\"8080\"/port=\"'\"${PORT:-8080}\"'\"/; s/port=\"8005\"/port=\"-1\"/' /usr/local/tomcat/conf/server.xml && catalina.sh run"]
