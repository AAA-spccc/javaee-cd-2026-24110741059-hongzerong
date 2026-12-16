# 阶段一：使用 Maven 3.9 + JDK 11 编译打包 JavaEE 8 WAR
FROM maven:3.9-eclipse-temurin-11 AS builder
WORKDIR /build
COPY pom.xml .
RUN mvn dependency:go-offline -B
COPY src ./src
RUN mvn clean package -DskipTests -B

# 阶段二：使用 Tomcat 9 + JDK 11 运行（严格保持 javax.*，不使用 Tomcat 10+）
FROM tomcat:9.0-jdk11-temurin
ENV TZ=Asia/Shanghai
RUN rm -rf /usr/local/tomcat/webapps/*
COPY --from=builder /build/target/media-team-manager.war /usr/local/tomcat/webapps/media-team-manager.war
EXPOSE 8080
HEALTHCHECK --interval=15s --timeout=5s --start-period=25s --retries=3 \
  CMD curl -fsS http://localhost:8080/media-team-manager/health || exit 1
CMD ["catalina.sh", "run"]
