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
RUN useradd --system --uid 10001 app && mkdir /data && chown app /data
WORKDIR /app
COPY --from=build /src/target/rental-tracker-*.jar app.jar
COPY --from=build /src/target/lib lib
COPY data/sample.db seed/sample.db
USER app
# The database and app.log live here. Mount a volume so they survive container restarts and rebuilds.
VOLUME /data
# First start on an empty volume copies the seeded demo database; later starts keep the existing data.
CMD ["sh", "-c", "[ -f /data/rental-tracker.db ] || cp seed/sample.db /data/rental-tracker.db; exec java --enable-native-access=ALL-UNNAMED -cp 'app.jar:lib/*' dev.rentaltracker.RentalTrackerApplication /data/rental-tracker.db"]
