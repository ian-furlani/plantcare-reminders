FROM maven:3.9-eclipse-temurin-25 as build
WORKDIR /build

COPY openapi openapi
COPY pom.xml .
COPY plantcare-reminders-api/pom.xml plantcare-reminders-api/
COPY plantcare-reminders-services/pom.xml plantcare-reminders-services/
COPY plantcare-reminders-persistence/pom.xml plantcare-reminders-persistence/

COPY plantcare-reminders-api/src plantcare-reminders-api/src
COPY plantcare-reminders-services/src plantcare-reminders-services/src
COPY plantcare-reminders-persistence/src plantcare-reminders-persistence/src

# testi se izvajajo v CI, tu jih preskočimo
RUN mvn -B package -DskipTests

# samo JRE in zgrajena aplikacija
FROM eclipse-temurin:25-jre
WORKDIR /app

COPY --from=build /build/plantcare-reminders-api/target/quarkus-app/lib/ lib/
COPY --from=build /build/plantcare-reminders-api/target/quarkus-app/*.jar ./
COPY --from=build /build/plantcare-reminders-api/target/quarkus-app/app/ app/
COPY --from=build /build/plantcare-reminders-api/target/quarkus-app/quarkus/ quarkus/

USER 1000

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "quarkus-run.jar"]