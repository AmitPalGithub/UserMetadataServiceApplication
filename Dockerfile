FROM openjdk:21

WORKDIR /app

COPY target/User-Management-System-0.0.1-SNAPSHOT.jar User-Management-System-0.0.1-SNAPSHOT.jar

EXPOSE 8080

ENTRYPOINT ["java","-jar","/User-Management-System-0.0.1-SNAPSHOT.jar"]

# Runtime stage
FROM openjdk:21

WORKDIR /app

COPY target/UserMetadataService-0.0.1-SNAPSHOT.jar UserMetadataService-0.0.1-SNAPSHOT.jar

# Expose port
EXPOSE 8080

ENTRYPOINT ["java","-jar","/UserMetadataService-0.0.1-SNAPSHOT.jar"]

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=40s --retries=3 \
  CMD wget --no-verbose --tries=1 --spider http://localhost:8080/actuator/health || exit 1