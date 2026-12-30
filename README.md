# Stacks — Library Catalog, Membership and Lending System

**Stacks** is a local circulation desk application for librarians and library assistants built with **Angular 19**, **Spring Boot 3.4.5**, and **MySQL 8**. It tracks titles, physical copies, member records, loans, and title reservations from one persistent database.

[Project report (PDF)](docs/Project-Report.pdf) · [API reference](docs/API.md) · [ER diagram](docs/ER.md) · [Test results](docs/Testing.md) · [Postman collection](Library13.postman_collection.json)

## Features

- **Dashboard & reports** — Live available copy counts, open/overdue loan totals, copy and loan status breakdowns, availability by title, and a dedicated overdue report view (`/loans/overdue`).
- **Book catalogue** — Full CRUD with search across title, author, ISBN, category, and publisher.
- **Open Library ISBN auto-fill** — Look up metadata directly from the **Add/Edit book** form via `GET /api/books/lookup/{isbn}` (powered by the public [Open Library Books API](https://openlibrary.org/developers/api), no API key required). Maps title, authors, publisher, category, and publication year for review before saving.
- **Copy-level inventory** — Track physical accessions, shelf locations, condition notes, and statuses (`AVAILABLE`, `ISSUED`, `MAINTENANCE`).
- **Membership management** — Register members, edit profiles, deactivate accounts once active obligations are closed, and inspect loan/reservation history.
- **Loans & returns** — Issue available copies to active members, extend due dates, and return copies (marking damaged returns as `MAINTENANCE`).
- **Reservations queue** — FIFO title queue when no copy is available, with atomic fulfillment (`PUT /api/reservations/{id}/fulfill`), expiry updates, and cancellation.
- **Automatic status sync** — Scheduled background job refreshes `OVERDUE` loans and `EXPIRED` reservations every minute; reads also compute those states immediately at date boundaries.

> **Out of scope:** E-book hosting, fine payment gateways, RFID, and authentication/sign-in.

## Tech Stack

| Layer | Technology |
|---|---|
| Frontend | Angular 19 (standalone components, Router, Reactive Forms, HttpClient), Bootstrap 5.3.3 |
| Backend | Java 17+, Spring Boot 3.4.5 (Web, Validation, Spring Data JPA, `RestClient`), Maven |
| Database | MySQL 8.0.16+ / 8.4 (InnoDB, 5 core tables) |
| External API | Open Library Books API (`https://openlibrary.org/api/books`) |
| Tests | Postman/Newman collection, Python validation, concurrency, and browser tests |

## Project Structure

| Path | Contents |
|---|---|
| `database/` | `schema.sql`, `sample-data.sql`, and `evidence.sql` |
| `backend/pom.xml` | Maven build (Spring Boot 3.4.5, web, validation, JPA, MySQL Connector/J) |
| `backend/src/main/resources/application.properties` | Database URL, JPA validation, Jackson strictness, and Open Library base URL |
| `backend/src/main/java/library/` | `Application`, 5 entities, 5 repositories, `Requests`, `LibraryService`, `OpenLibraryService`, `DeskController`, `ApiErrors` |
| `frontend/src/app/` | Routes, typed `Api` service, models, config, shared components, editor, and desk view |
| `docs/` | Project report PDF, ER diagram, API examples, test records, and evidence screenshots |
| `tests/` | Python input validation, concurrency race, and browser checks |
| `Library13.postman_collection.json` | Ordered Postman acceptance suite |

## Prerequisites & Configuration

- **MySQL 8.0.16+ / 8.4**, **JDK 17+**, **Maven 3.9+**, **Node 22+ / npm**
- Database scripts in `database/` create schema `library13` with 5 InnoDB tables (`books`, `members`, `book_copies`, `loans`, `reservations`) and fictional sample data (3 titles, 5 copies, 4 members, 3 loans, 2 reservations). Schema is validated at startup (`ddl-auto=validate`) and never auto-dropped.

| Environment variable | Required | Default | Purpose |
|---|---|---|---|
| `DB_USER` | Yes | — | MySQL username with CRUD privileges on `library13` |
| `DB_PASSWORD` | Yes | — | MySQL password |
| `DB_URL` | No | `jdbc:mysql://127.0.0.1:3306/library13` | JDBC connection URL |
| `OPEN_LIBRARY_BASE_URL` | No | `https://openlibrary.org` | Open Library API base URL |

## Running Locally

### Database (one-time)

Run `database/schema.sql`, `database/sample-data.sql`, and optionally `database/evidence.sql` against MySQL.

### Backend (`http://127.0.0.1:8080`)

Set `DB_USER` and `DB_PASSWORD` in your environment, then:

```sh
cd backend
mvn clean package
java -jar target/library-1.0.0.jar
```

### Frontend (`http://localhost:4200`)

```sh
cd frontend
npm ci
npm start
```

Production build output is written to `frontend/dist/desk/browser` via `npm run build`. CORS allows `localhost:4200` and `127.0.0.1:4200`.

## API Overview

Base URL: `http://127.0.0.1:8080/api`. See [docs/API.md](docs/API.md) for full request/response examples.

| Resource | Endpoints |
|---|---|
| Dashboard | `GET /dashboard` |
| Books | `GET/POST /books`, `GET/PUT/DELETE /books/{id}`, `GET /books/lookup/{isbn}` |
| Members | `GET/POST /members`, `GET/PUT/DELETE /members/{id}` |
| Book copies | `GET/POST /book-copies`, `GET/PUT/DELETE /book-copies/{id}` |
| Loans | `GET/POST /loans`, `POST /loans/issue`, `GET/PUT/DELETE /loans/{id}`, `GET /loans/overdue`, `PUT /loans/{id}/return` |
| Reservations | `GET/POST /reservations`, `GET/PUT/DELETE /reservations/{id}`, `PUT /reservations/{id}/cancel`, `PUT /reservations/{id}/fulfill` |

## Business Rules & Data Integrity

| Resource | Permitted changes | Hard `DELETE` |
|---|---|---|
| `Book` | Edit title, ISBN, author text, publisher, category, and year | Only with no copies or reservation history |
| `Member` | Edit profile or switch `ACTIVE`/`INACTIVE` (close open loans and active requests first; join date is fixed once history exists) | Only with no loan or reservation history |
| `BookCopy` | Add as `AVAILABLE`/`MAINTENANCE`; edit accession, shelf, and notes; repair `MAINTENANCE` → `AVAILABLE` (`ISSUED` is controlled by loans; title is fixed) | Only without any loan history |
| `Loan` | Issue, update due date while open, return once (damaged return sets `MAINTENANCE`) | Always `409` (history retained) |
| `Reservation` | Create for today, edit active expiry, cancel, or fulfill | Always `409` (history retained) |

- An open loan has `returnDate = null` and is `OVERDUE` only after `dueDate`. Dashboard `activeLoans` includes overdue loans; the `ACTIVE` filter shows only non-overdue open loans.
- Only `ACTIVE` members may borrow or reserve. Issue dates cannot be in the future or precede membership; due dates must be on or after the issue date; returns use the server date.
- Reservations are allowed only when no copy of the title is `AVAILABLE` (including zero-copy titles), with at most one active request per member per title. Queue order is `(reservationDate, reservationId)`. When a copy becomes available, only the first waiting member may borrow it.
- `LibraryService` uses `PESSIMISTIC_WRITE` row locks on parent titles, copies, and members under `READ_COMMITTED` isolation to prevent concurrent double-issues.
- Strict Jackson deserialization rejects unknown fields, floats-as-ints, and implicit type coercions; `ApiErrors` returns consistent JSON error bodies with HTTP `400`, `404`, `409`, and `502`.
- Keep the JVM and MySQL on the same local calendar date. Use fictional data only; never commit passwords or secrets.
