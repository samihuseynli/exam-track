# Development

## Running the Application

First, make sure you have Docker and JDK (version 21) installed. The application uses PostgreSQL as the database, which is provided in the `docker-compose.yml` file. Start the Docker Compose project to start the database. Then, execute the `bootJar` Gradle task to start the application itself. For example:

```shell
$ docker compose up -d
$ ./gradlew bootRun
```

Then open http://localhost:8080/ in your web browser.

## Technology Stack

The application is written in Java and the [Spring Boot](https://spring.io/projects/spring-boot) framework. It targets Java 21 and Spring Boot 3.4.

It uses [Spring Data JPA](https://spring.io/projects/spring-data-jpa) for data persistence, data are stored in a PostgreSQL database. Database schema migrations are handled by [Liquibase](https://www.liquibase.com/). The project is also using [Lombok](https://projectlombok.org/) to make writing database entities easier.

Server-side templating engine is [Thymeleaf](https://www.thymeleaf.org/). For the user interface, the project is using [Bulma](https://bulma.io/documentation/) CSS framework.

## Creating Database Entities

When you create a new database entity, you must specify the primary key. Additionally, to create an “auto-incrementing” column, you must specify a “generation strategy”. In this project, use the `IDENTITY` strategy:

```java
@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
private Long id;
```

## Database Migrations

Database migrations are handled by Liquibase. The “changelog” is stored in `src/main/resources/db/changelog/db.changelog-main.xml`. Every time the application starts, it will automatically apply all new changes on the database.

Do not modify the database manually. Always modify the Java entities so the Java code and the database schema do not go out of sync.

After you modify an entity, you must generate a new “changeset” and save it to the changelog. To generate the changeset, execute the `diffChangelog` Gradle task. Look in the changelog file to see what changes were detected. Then, execute the `update` Gradle task to apply the generated changeset to your database.

**Caution:** The `diffChangelog` task looks at the difference of your database and your Java code. It does not take into consideration changesets in the changelog file. That means that if you run `diffChangelog` twice, two same changeset will be appended to the changelog file. Similarly, if you don’t run `update` after you pull changes made by some other team member, the produced changelog will be incorrect.

## Database population

You can use scripts from scripts directory to populate the database

Alternatively, you can apply the sql from the sql directory directly

You can also use a clear script to reset all the data

**Caution:** The clear commend the **WHOLE** database which can, and will, erase all the data added by you as well!
