FROM eclipse-temurin:17-jdk-jammy
ARG JAR_FILE=build/libs/product-catalog-0.1.0.jar
WORKDIR /app
ENV JAVA_TOOL_OPTIONS -agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=*:5005
COPY ${JAR_FILE} app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","/app/app.jar"]