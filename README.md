# Loan Management System

JavaFX + JPA/Hibernate + PostgreSQL
(Software Engineering with Java, Lecture 3).

## Prerequisites

- JDK 21
- Maven
- Visual Studio Code or Apache NetBeans 22+
- PostgreSQL 16+
- Git

## Database setup

The project uses PostgreSQL on localhost, port 5433.

Create the database user `loan_app` and the databases:

- loan_management
- loan_management_test

Run `db/schema.sql` on both databases.
Run `db/sample-data.sql` on the main database only.

## Environment variables

Set DB_USER and DB_PASSWORD (see .env.example).
Tests use DB_URL configured in pom.xml.

Never commit real database passwords.

## Run the application

```bash
mvn javafx:run
```

## Run the tests

```bash
mvn clean test
```

## Features

- Client registration
- Client list display
- Input validation
- Duplicate email prevention
- Database error handling
- Database connection recovery

## Test results

7 automated tests passed with no failures or errors.