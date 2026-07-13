# Car Rental Service

A command-line car-rental management system built with Java 11, JDBC, and MySQL. It supports customer registration and login, vehicle discovery and booking, booking extensions/cancellation, complaints, and administrator operations.

## Features

- Customer and administrator authentication with BCrypt password hashes
- Vehicle catalogue, atomic booking, extension, and cancellation
- Booking receipts and price calculation
- Customer complaints, offers, booking history, and overdue-customer reporting
- MySQL schema with primary keys, foreign keys, checks, and indexes

## Requirements

- Java 11 or later
- Maven 3.9 or later
- MySQL 8.0 or later

## Setup

1. Create a MySQL application user with a strong password and permission to access `car_rental`.
2. Run [schema.sql](src/main/resources/db/schema.sql) in MySQL.
3. Set environment variables. Do not commit their values:

   ```powershell
   $env:DB_URL="jdbc:mysql://localhost:3306/car_rental"
   $env:DB_USERNAME="car_rental_app"
   $env:DB_PASSWORD="use-a-strong-password"
   $env:ADMIN_USERNAME="admin"
   $env:ADMIN_PASSWORD="choose-a-strong-admin-password"
   ```

   `ADMIN_USERNAME` and `ADMIN_PASSWORD` are only used to create the first administrator when the `admins` table is empty. Remove them from your shell after setup.

4. Run the application:

   ```bash
   mvn clean compile exec:java
   ```

5. Run the automated tests:

   ```bash
   mvn test
   ```

## Project layout

```text
src/main/java/com/srini/carrental
├── config/       # environment-based database configuration
├── model/        # domain objects
├── service/      # authentication, customer, and admin use cases
├── ui/           # command-line input/output
└── CarRentalApplication.java
src/main/resources/db/schema.sql
src/test/java/    # unit tests
```

## Security notes

- Database credentials are read only from environment variables; see [.env.example](.env.example) for names.
- `.env` files are ignored by Git.
- User passwords are salted and hashed with BCrypt. Plain-text passwords must never be inserted into the database.

## Future improvements

- Add integration tests using Testcontainers/MySQL.
- Add booking-date overlap handling when a vehicle supports multiple future reservations.
- Add a JavaFX or web interface while retaining these service classes.

## License

This project is available under the MIT License. See [LICENSE](LICENSE).
