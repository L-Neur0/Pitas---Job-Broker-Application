FROM maven AS build

COPY . /app

RUN mvn -f app/pom.xml --batch-mode --update-snapshots verify -DskipTests

FROM openjdk:21

COPY --from=build /app/target/pitas-workers-0.0.1.jar ./pitas-workers-0.0.1.jar

CMD java -jar pitas-workers-0.0.1.jar
