# pitas-fs24
For details we refer to the [official presentation](/docs/Pitas_Final_Presentation.pptx)

![Alt text](docs/SystemArch.png)

## Project Structure
This project is structured as follows:
* [pitas-jobs](pitas-jobs): standalone project for the PITAS-Jobs micro-service (Spring Boot project)
    * [pitas-jobs/README.md](pitas-jobs/README.md): README file for the PITAS Jobs service with more details.
    * [pitas-jobs/src](pitas-jobs/src): source code of the project (following the Hexagonal Architecture)
    * [pitas-jobs/pom.xml](pitas-jobs/pom.xml): Maven pom-file
* [pitas-auction-house](pitas-auction-house): standalone project for the PITAS-Auction-House micro-service (Spring Boot project)
    * [pitas-auction-house/README.md](pitas-auction-house/README.md): README file for the PITAS-Auction-House service with more details.
    * [pitas-auction-house/src](pitas-auction-house/src): source code of the project (following the Hexagonal Architecture)
    * [pitas-auction-house/pom.xml](pitas-auction-house/pom.xml): Maven pom-file
* [app](app): a very simple web service developed using Spring Boot.
* [docker-compose.yml](docker-compose.yml): Docker Compose configuration file for all services
* [docker-compose-local.yml](docker-compose-local.yml): Docker Compose configuration file to run all services on local Docker
* [.github/workflows/build-and-deploy.yml](.github/workflows/build-and-deploy.yml): GitHub actions script (CI/CD workflow)

### How to Run the PITAS Jobs Service Locally
You can run your micro-services on your local machine just like a regular Maven project:
* Run from IntelliJ:
    * Reload *pom.xml* if necessary
    * Note that the pitas-jobs service relies on a MongoDB as repository, which needs to be started before running the service:
        * Start a local instance of MongoDB in Docker with the following command and then run the PitasJobsApplication.java file with
      ```-Dspring.profiles.active=local-mongo``` as VM argument:
```shell
docker compose -f docker-compose-local-mongo.yml up
```

* Use Maven to run from the command line:
```shell
mvn spring-boot:run -D"Spring-boot.run.profiles=local"
```
* Run everything with local Docker:
```shell
docker compose -f docker-compose-local.yml up --build
```

![Alt text](docs/LocalExec.png)
![Alt text](docs/OtherGroupExec.png)

## Architecture Decision Records
We saved all the architecture decisions in the folfer [adr](/adr). 
