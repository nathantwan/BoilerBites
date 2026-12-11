# Boiler Bites

Purdue student food-review app built with Spring Boot, React, and MySQL 8.4.

## Prerequisites

- Java 21
- Maven
- MySQL 8.4
- Node.js and npm

## Database setup

1. Start MySQL 8.4 locally.
2. Create the database:

```sql
CREATE DATABASE IF NOT EXISTS boilerbites;
```

3. The backend uses `backend/src/main/resources/schema.sql` and `data.sql` when Spring starts. They are loaded because `spring.sql.init.mode=always` is enabled.
4. `schema.sql` drops and recreates the application tables on every startup, then `data.sql` reseeds them.

## Database environment variables

The backend has local defaults in `application.properties`:

- `DB_URL`: JDBC URL (default: `jdbc:mysql://localhost:3306/boilerbites?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC`)
- `DB_USERNAME`: MySQL user (default: `root`)
- `DB_PASSWORD`: MySQL password (default: empty)

Override them from a shell. For example:

```bash
export DB_URL='jdbc:mysql://localhost:3306/boilerbites?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC'
export DB_USERNAME='root'
export DB_PASSWORD='your-local-password'
```

Do not commit a real password. The `.env` file and secret environment files are ignored.

## Run the backend

```bash
cd backend
mvn spring-boot:run
```

The API is available at `http://localhost:8080`.

## Run the frontend

```bash
cd frontend
npm install
npm run dev
```

The frontend is available at `http://localhost:5173`.

## Notes

- The seed data uses real Purdue dining names with fictional users and ratings.
- Verify venue names, areas, and Dining Dollars values before presenting.
