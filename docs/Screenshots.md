# Phase 5 · Capture checklist

Use the same fictional record across figures 3–5. Keep the address bar, labels, result and identifier legible. Use A and B panels for before and after. On macOS press Shift+Command+4 to select a region. Do not capture passwords, unrelated tabs or real member data. The evidence folder contains actual Chromium examples for figures 2–6. Figures 1, 7 and 8 require your local desktop tools.

| Figure | Capture instructions | Evidence to show |
|---|---|---|
| 1 · Setup | Open Library13 in the IDE. Expand backend/src/main/java/library, backend/src/main/resources, database and frontend/src/app. Split the editor between pom.xml and package.json and keep angular.json and application.properties visible in the tree. | Both frameworks, SQL scripts, service and configuration files. Use environment references only. |
| 2 · Home | Open http://localhost:4200/dashboard after importing the seed. Show navigation, available copies, open loans, overdue count, availability and status tables. Scroll for the overdue list or use full-page capture. | Live data. A fresh seed shows 2 available, 2 open and 1 overdue. |
| 3 · Create | Open Catalogue → Add book. Fill the valid values from scenario 1. Capture before submission. Save and capture the generated record ID and success banner. | Form plus saved result. |
| 4 · Read | Open Catalogue, enter the ISBN or author in Search, capture the filtered row, click View and capture the book detail with its copies and reservation history. | Matching title and record ID. |
| 5 · Update | On that record click Edit, change Publisher, capture the edited input, click Save changes, then refresh the browser and capture the same ID and new publisher. | Persistence after reload. |
| 6 · Delete/status | Register an extra fictional member without loans or requests. Click Deactivate and confirm. Capture INACTIVE. Then delete and confirm. Search by the removed number and capture the empty list and success message. | Status change, confirmation and permitted removal. |
| 7 · API | Import the collection in Postman Desktop. Run in order. Open requests 2 (POST), 5 (PUT), 6 (GET) and 59 (DELETE unused title) from the run results. Capture method, resolved URL, body if present, status and response in four panels. | HTTP 201, 200, 200 and 204. A 204 response has no body. Include test results. |
| 8 · Database | In Workbench refresh Schemas → library13 → Tables. Run database/evidence.sql and capture the five table names, result grid of sample rows and the five FK mappings. Optionally use Database → Reverse Engineer, select library13 and open the EER diagram. | InnoDB, keys, matching IDs and persistent circulation data. |

## Final submission review

| # | Check | Verification |
|---|---|---|
| 1 | Problem, objective, users, scope and workflow | Included in README and report template |
| 2 | Routed Angular, components, Reactive Forms and HttpClient | Built and exercised in Chromium |
| 3 | Spring Boot layers | Maven package passed. Requests reached controller, service and JPA repositories |
| 4 | MySQL keys and ER diagram | Five InnoDB tables and five foreign keys verified. Mermaid diagram included |
| 5 | CRUD and retention policies | Five resource APIs tested. Loan and reservation history protected by 409 responses |
| 6 | Postman and Angular integration | Collection passed through Newman with 97 assertions. Angular exercised the live API. Postman Desktop capture remains local |
| 7 | Screenshots | Examples 2–6 included. Capture IDE, Postman Desktop and Workbench locally for figures 1, 7 and 8. Command-line evidence included for the API and database |

Fill Section 1 in the report, attach the matching captures and follow your course's submission naming requirements.
