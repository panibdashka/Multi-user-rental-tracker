# Build stage: compile and collect runtime dependencies, so the host needs only Docker.
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /src
COPY pom.xml .
RUN mvn -q -B dependency:go-offline
COPY src ./src
RUN mvn -q -B -DskipTests package dependency:copy-dependencies \
        -DincludeScope=runtime -DoutputDirectory=target/lib

# Run stage: JRE only. Debian-based on purpose: the SQLite driver's native library needs glibc.
FROM eclipse-temurin:21-jre
# The directories exist and belong to the app user, so a new named volume mounted on them is writable.
RUN useradd --system --uid 10001 app && mkdir -p /data/db /data/logs && chown -R app /data
WORKDIR /app
COPY --from=build /src/target/rental-tracker-*.jar app.jar
COPY --from=build /src/target/lib lib
COPY data/sample.db seed/sample.db
USER app
ENV RENTAL_DB_PATH=/data/db/rental-tracker.db \
    RENTAL_LOG_PATH=/data/logs/app.log
VOLUME ["/data/db", "/data/logs"]
# First start on an empty volume copies the seeded demo database; later starts keep the existing data.
CMD ["sh", "-c", "[ -f \"$RENTAL_DB_PATH\" ] || cp seed/sample.db \"$RENTAL_DB_PATH\"; exec java --enable-native-access=ALL-UNNAMED -cp 'app.jar:lib/*' dev.rentaltracker.RentalTrackerApplication"]
