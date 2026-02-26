FROM eclipse-temurin:25-jre

WORKDIR /app

COPY target/ms-books-search-0.0.1-SNAPSHOT.jar /app/ms-books-search.jar

EXPOSE 8086

ENTRYPOINT ["java", "-jar", "ms-books-search.jar"]
