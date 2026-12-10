# Smart Queue API

A simple queue management REST API for a small service center. Customers join the queue, staff call the next customer, finish serving them, and anyone can check a customer's position in the queue.

## Technologies

- Java 21
- Spring Boot 4 (Web MVC, Data JPA, Validation)
- PostgreSQL
- Flyway (database migrations)
- MapStruct, Lombok
- Maven
- Docker Compose (local database)

## Customer model

| Field         | Type      | Description                                          |
|---------------|-----------|------------------------------------------------------|
| `id`          | UUID      | Generated identifier                                 |
| `name`        | String    | 2–50 characters                                      |
| `createdAt`   | Instant   | Time the customer joined the queue                   |
| `status`      | Enum      | `WAITING`, `SERVING`, `COMPLETED`                    |
| `position`    | Integer   | Current place in the waiting queue, starting at 1 (`null` if not waiting) |

Status flow: `WAITING` → (`POST /next`) → `SERVING` → (`PUT /{id}/complete`) → `COMPLETED`.
Several customers can be `SERVING` at the same time (e.g. multiple service desks).

`position` is not a fixed ticket number: it is the customer's current place in the line. It decreases when someone ahead of them is called with `/next` or removed from the queue.

## API endpoints

Base path: `/api/queue`

| Method | Path               | Description                                                     | Success |
|--------|--------------------|-----------------------------------------------------------------|---------|
| POST   | `/api/queue`               | Add a new customer to the queue. Body: `{"name": "John"}` | 201 |
| GET    | `/api/queue`               | List all **waiting** customers, in queue order, with their position | 200 |
| GET    | `/api/queue/all`           | List all customers (any status), oldest first; waiting customers include their position | 200 |
| GET    | `/api/queue/{id}`          | Customer details and their position in the queue       | 200 |
| POST   | `/api/queue/next`          | Call the next waiting customer (status → `SERVING`)    | 200 |
| PUT    | `/api/queue/{id}/complete` | Finish serving a customer (status → `COMPLETED`)       | 204 |
| DELETE | `/api/queue/{id}`          | Remove a waiting customer from the queue               | 204 |

### Rules and errors

- Only `WAITING` customers can be removed from the queue. Deleting a `SERVING` or `COMPLETED` customer returns `400`.
- Only `SERVING` customers can be completed; otherwise `400`.
- The number of waiting customers is limited by `max_waiting_customer_count` in `application.properties` (500 by default); adding more returns `400`.
- `POST /next` on an empty queue returns `404`.
- Unknown customer id returns `404`. Invalid request body returns `400` with field errors.

Error response format:

```json
{
  "timestamp": "2026-12-10T10:00:00Z",
  "status": 404,
  "error": "Not Found",
  "description": "Customer not found"
}
```

## Database

PostgreSQL, schema managed by Flyway (`src/main/resources/db/migration`):

- `customers` — the customers and their status, with an index on `(status, created_at, id)` for queue queries.
- `queue_lock` — a single-row table used as a lock for queue-changing operations (see below).

## How to run

### Requirements

- Java 21
- Docker (for the database), or a local PostgreSQL installation

### 1. Set the database credentials

The application and the Docker database both read the credentials from environment variables. `DB_USERNAME` and `DB_PASSWORD` are required:

```bash
export DB_USERNAME=admin
export DB_PASSWORD=your_password
```

`DB_URL` is optional and defaults to `jdbc:postgresql://localhost:5432/smart_queue_system_db`.

### 2. Start the database

With Docker Compose (creates the `smart_queue_system_db` database automatically):

```bash
docker compose up -d
```

Or, with a local PostgreSQL installation, create the database yourself:

```sql
CREATE DATABASE smart_queue_system_db;
```

### 3. Run the application

```bash
./mvnw spring-boot:run
```

Flyway creates the tables on startup. The API is available at `http://localhost:8080/api/queue`.

To stop the database: `docker compose down` (the data is kept in a Docker volume).

### Building

The test suite starts the full application, so the database must be running for `./mvnw package`. To build without it:

```bash
./mvnw package -DskipTests
```

## Concurrency: how `/next` avoids calling the same customer twice

If two staff members call `POST /api/queue/next` at the same moment, both requests could read the same "first waiting customer" and both mark them as `SERVING`.

To prevent this, every operation that changes the queue (`POST /next`, adding and removing a customer) runs in a database transaction that first locks a single row:

```sql
SELECT id FROM queue_lock WHERE id = 1 FOR UPDATE;
```

PostgreSQL lets only one transaction hold this row lock at a time. The second `/next` request waits until the first one commits. By then the first customer is already `SERVING`, so the second request picks the next `WAITING` customer. The same customer can never be called twice.

The same lock also makes sure that:

- the queue size limit cannot be exceeded by simultaneous `POST` requests, and
- a customer cannot be deleted at the same moment they are being called by `/next`.

Because the lock lives in the database (not in Java memory), it also works when several instances of the application run against the same database.

## Design decisions

- **Calling and completing are separate steps.** `POST /next` only calls the next customer; finishing service is a separate call (`PUT /{id}/complete`). This allows several service desks to serve customers at the same time.
- **Only waiting customers can be removed.** `DELETE /{id}` means "leave the queue". A customer who is being served or has been served is no longer in the queue, so they cannot be removed.
- **Completed customers are kept as history.** They do not affect the queue (lists, positions and `/next` only use `WAITING` customers) and can be used for statistics such as customers served per day.
