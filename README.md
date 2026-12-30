# 13. Library Catalog, Membership and Lending System

[Project report (PDF)](docs/Project-Report.pdf) · [Test results](docs/Testing.md) · [Viva practice](#viva-practice)

**Stacks** is a local circulation desk for librarians and library assistants. Members are records. There is no sign-in. Manual registers make it difficult to distinguish an owned title from an available copy, identify late items and preserve queue order. The objective is to answer those questions from one persistent MySQL database.

Staff catalogue a title and author, add physical accessions and register members. They issue an available accession to an active member, record its return condition, and manage a title queue when stock is unavailable. Reports show stock per title and overdue items. E-books, payments, RFID and authentication are excluded. Use fictional data on a trusted local machine.

## Phase 1 · Structure and MySQL

Open the extracted **Library13** folder in your IDE. Use it as the starting directory for each new terminal. You need MySQL Server 8.0.16+ or 8.4, JDK 17 or 21, Maven 3.9, Node 22.14 with npm, Git and a browser. Use MySQL Workbench and Postman Desktop for your submission evidence. You can run all SQL from Terminal if Workbench is unavailable.

| Path | Contents |
|---|---|
| database/ | schema.sql, sample-data.sql and evidence.sql |
| backend/pom.xml | Spring Boot 3.4.5, web, validation, Spring Data JPA, MySQL Connector/J |
| backend/src/main/resources/application.properties | Local connection, schema validation and Jackson settings |
| backend/src/main/java/library/ | Application, five entities, five repositories, Requests, LibraryService, DeskController, ApiErrors |
| frontend/ | package.json, lock file, angular.json and tsconfig.json |
| frontend/src/ | index.html, main.ts and styles.css |
| frontend/src/app/ | app, routes, api, models, config, shared components, editor and desk page |
| docs/ | Project report, ER diagram, REST examples, test record, screenshots and optional report template |
| tests/ | Python input validation, concurrency and browser checks |
| Library13.postman_collection.json | Ordered Postman acceptance suite |

### 1. Check the tools

```sh
java -version
javac -version
mvn -version
node -v
npm -v
mysql --version
git --version
```

On an Intel Mac with the Oracle MySQL installer, if the shell cannot find mysql, run the following in each terminal that uses MySQL.

```sh
export PATH="/usr/local/mysql/bin:$PATH"
```

### 2. Create and seed the database once

Start MySQL Server. On macOS use the MySQL preference pane if installed. In Workbench open a local connection, select File → Open SQL Script and execute the complete schema script followed by the sample script. Alternatively run these commands in Terminal. Enter the local database password at each prompt.

```sh
mysql -u root -p < database/schema.sql
mysql -u root -p < database/sample-data.sql
mysql -u root -p < database/evidence.sql
```

Use a fresh schema named library13. The scripts intentionally do not drop tables or reset existing data. Stop on any SQL error and inspect the current schema before proceeding. The sample script supplies fictional records with dates relative to the MySQL server. Keep the JVM and MySQL on the same local calendar date. A clean import gives 3 titles, 5 copies, 4 members, 3 loans and 2 reservations. Two copies are available, two loans are open and one is overdue. No extra audit tables are used.

Open [the Mermaid ER diagram and relationship notes](docs/ER.md). Java uses camelCase and the SQL columns use snake_case. JPA stores scalar foreign key IDs. InnoDB enforces all five relationships. Optional attributes and return dates permit NULL.

## Phase 2 · Spring Boot API

1. Import backend/pom.xml as a Maven project in the IDE. For a terminal launch on your Mac, use these commands in zsh. Use an existing local MySQL account with SELECT, INSERT, UPDATE and DELETE privileges on library13. Enter the same account and password you use for that database. The password prompt hides input.

```zsh
cd backend
read "DB_USER?MySQL username: "
read -s "DB_PASSWORD?MySQL password: "
echo
export DB_USER DB_PASSWORD
mvn clean package
java -jar target/library-1.0.0.jar
```

For Bash replace the two read commands with the following.

```bash
read -r -p "MySQL username: " DB_USER
read -r -s -p "MySQL password: " DB_PASSWORD
```

2. Leave the API running. The default DB_URL is `jdbc:mysql://127.0.0.1:3306/library13`. For a different port export DB_URL before starting Java. You can also start with `mvn spring-boot:run` after exporting the variables. The schema is validated at startup and never recreated. To use the IDE set the same environment variables locally in the run configuration for library.Application.
3. From a new terminal run `curl -i http://127.0.0.1:8080/api/dashboard`. Expect HTTP 200 with live counts. If the server fails to start, check port 3306, the environment variables, JDK reported by Maven and whether both SQL scripts ran. An access-denied error usually means the database login or grants need attention.
4. Stop Java with Control+C. In that terminal use `unset DB_USER DB_PASSWORD DB_URL` when done. Restarting requires the environment variables again. Do not reimport sample data.

### Backend design and decisions

DeskController accepts validated request records. LibraryService checks state, takes row locks, changes linked records atomically and uses JpaRepository interfaces. ApiErrors maps invalid fields, missing IDs and conflicts to JSON. Date-only rules use the server's local day. The service derives late and expired states on reads and synchronizes stored statuses every minute while running. ISBN validation checks 10 or 13 character format, including a final X for ISBN-10, without checksum verification.

| Resource | Permitted changes | Hard DELETE |
|---|---|---|
| Book | Edit title, ISBN, author text, publisher, category and year | Only with no copies or reservation history |
| Member | Edit profile or change ACTIVE/INACTIVE. Return open loans and cancel active requests before deactivation. Join date is fixed after history exists. | Only with no loan or reservation history |
| BookCopy | Add AVAILABLE or MAINTENANCE. Edit accession, shelf and notes. Repair by switching MAINTENANCE to AVAILABLE. Title is fixed. ISSUED is controlled by loans. | Only without any loan history |
| Loan | Issue, update due date while open, return once. A damaged return sets MAINTENANCE. | Always 409 for existing records. Return closes a loan. |
| Reservation | Create today, edit active expiry, cancel or fulfill. Terminal states are CANCELLED, FULFILLED and EXPIRED. | Always 409 for existing records. Cancel preserves history. |

- An open loan has no return date. It is OVERDUE only after its due date. The dashboard activeLoans count includes overdue items. The ACTIVE status filter shows only open items still within their due date.
- Only active members can borrow or reserve. Issue dates cannot be future dates or precede membership. Due dates can equal issue dates. Returning uses today.
- No copy may be AVAILABLE when reserving. Zero-copy titles qualify. A member may have only one active request per title. Expiry is inclusive. New reservations use today to prevent backdating. Order is reservationDate followed by reservationId. When a copy is available only the first waiting member may borrow. A normal issue to that member also fulfills the request. Explicit fulfillment creates the loan and marks the request fulfilled atomically. A failed transaction leaves the request unchanged.
- The application locks the parent title and copy during stock changes. Member locks serialize status changes and borrowing. A second concurrent issue waits for the first transaction and then sees the changed status. Direct SQL changes outside this service can bypass workflow rules.
- This lab version loads the collections for local search and history joins. Each page load or saved change fetches fresh API data. Refresh to see another workstation's changes. Larger deployments would need pagination.

## Phase 3 · Angular

In a second terminal at the extracted project root run the following.

```sh
cd frontend
npm ci
npm start
```

Open [the dashboard](http://localhost:4200). The frontend uses Angular 19 standalone components, Bootstrap CSS, Angular Router, Reactive Forms and HttpClient. Keep both terminals open. The API listens on 127.0.0.1:8080. CORS allows localhost and 127.0.0.1 on port 4200. In DevTools → Network → Fetch/XHR inspect the dashboard, books, copies, members, loans and reservations calls. A blank dashboard is not expected. If requests fail, check the API URL and ports. Run `npm run build` for the production bundle in frontend/dist/desk/browser. A separate static server must redirect application routes back to index.html.

**Angular CLI creation reference.** The complete workspace is already supplied. To reproduce the initial scaffold separately in an empty parent directory use these commands. Do not run them over the extracted frontend. The supplied project contains the finished components and configuration.

```sh
npx --yes @angular/cli@19.2.14 new frontend --routing --style=css --standalone --skip-tests --skip-git --ssr=false --defaults
cd frontend
npm install bootstrap@5.3.3
```

## Phase 4 · API and verification

- [Endpoint table and 60 complete JSON examples](docs/API.md)
- [Postman collection](Library13.postman_collection.json)
- [UI and Postman scenarios, automated test commands and observed results](docs/Testing.md)

## Phase 5 · Submission

- [Completed project report](docs/Project-Report.pdf) with architecture and ER diagrams, API examples and screenshots from the running application
- [Optional capture guide](docs/Screenshots.md) and [template for a separate student cover sheet or local evidence](docs/Report-Template.md)
- [Evidence folder](docs/evidence/)

The commands below include the project PDF, which contains fictional records. Keep any personalised copy in a separate private folder. Review every staged file, including images, and keep personal details and credentials out of the repository.

```sh
git init
git add .gitignore README.md database backend frontend docs tests Library13.postman_collection.json
git add -f docs/Project-Report.pdf
git status --short
git diff --cached --stat
git diff --cached
git commit -m "Implement library circulation desk"
git branch -M main
```

When ready to submit, create an empty GitHub repository in your account. Copy its HTTPS or SSH URL from Code. In zsh run the following and enter the copied URL without embedded credentials. Use your normal Git credential manager.

```zsh
read "REMOTE_URL?GitHub repository URL: "
git remote add origin "$REMOTE_URL"
git push -u origin main
```

## Viva practice

Use the issue and return of one copy to explain how the parts fit together.

| Question | Where to look and what to explain |
|---|---|
| How does Angular open a particular book? | `routes.ts` maps `books/:id/edit` to `Desk`. In `desk.ts`, the route parameter subscription loads that ID and the current lists. The wildcard redirects unknown paths to the dashboard. |
| Why create the form in `ngOnInit`? | In `editor.ts`, Angular has supplied the inputs by then. The editor can select fields for the operation and populate the form with the saved values. |
| How does the form reach Java? | `Editor` emits a save event. `Desk` invokes `Api` in `api.ts`, which uses HttpClient. Issuing a copy sends POST to `/api/loans/issue`. Spring binds the JSON to `LoanInput` in `DeskController`. |
| Why validate twice? | Angular gives immediate feedback. A direct REST call can skip the form. Jackson checks types, `@Valid` checks the request constraints and `LibraryService` checks rules that depend on saved records. Compare an invalid date (400) with a second issue (409). |
| What prevents two loans for the same copy? | `LibraryService.issue` locks the member, book and copy, checks the queue and availability, and saves the loan in a transaction. The next request checks the updated copy after obtaining the lock. Demonstrate with `tests/race.py`. |
| Why keep a book separate from its copies? | Each accession tracks its own loan and repair history. A reservation references the title, so the first waiting reader can receive any eligible copy. |
| How do you demonstrate deletion? | Delete an unused member and check the list again. A linked member keeps their history. Use return or cancel to close a circulation record, then deactivate the member if needed. |

