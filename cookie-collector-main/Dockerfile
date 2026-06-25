FROM docker.io/library/eclipse-temurin:25-jre-alpine

# JAR ins Image kopieren
COPY target/Webserver-1.0.0-SNAPSHOT-fat.jar /app/Webserver.jar

# Arbeitsverzeichnis setzen
WORKDIR /app

# Port dokumentieren (optional)
EXPOSE 8888

# JAR beim Container-Start ausführen
CMD ["java", "-jar", "Webserver.jar"]
