# Phase 4 · Test walkthrough and results

Use a disposable database with fictional records. These tests write real rows and retain circulation history. Before testing, start MySQL, Spring Boot and Angular as described in the [setup guide](../README.md). On a newly seeded system confirm two available copies, two open loans and one overdue loan.

## Run Postman

1. Start Postman Desktop and choose Import → Files → Library13.postman_collection.json. Use the desktop agent if using Postman Web against localhost. Leave the environment set to No Environment to avoid variable collisions.
2. Open the collection, select Run collection, select all 60 requests in order, choose one iteration and run. The first dashboard request stores the server date and a run-specific suffix. Create responses supply IDs to later requests. Use the collection runner for repeat runs. Sending isolated dependent requests without running earlier requests leaves variables unresolved.
3. Inspect Tests or Test Results for each response. Deliberate 400, 404 and 409 responses pass when the expected rejection is received. The collection creates a new title and readers per run. Record counts grow across runs.
4. To inspect a request manually, use the concrete samples in [API.md](API.md) with the actual IDs and dates from your database. In DevTools use Network → Fetch/XHR → Headers, Payload and Response to compare Angular calls.
5. The command-line equivalent from the project root is `npx --yes newman@6.2.1 run Library13.postman_collection.json`. Expect 60 requests and 97 passing assertions.

## Five scenarios

Use the UI sequence below as a separate run. The Postman request numbers refer to the ordered collection, which generates its own identifiers. Use fresh ISBN, accession, membership, email and loan numbers if repeating manually.

### 1. Create and read

1. Open Catalogue → Add book. Enter The Pragmatic Programmer, Andrew Hunt and David Thomas, ISBN 9780135957059, publisher Addison-Wesley, category Computing and year 2019. Save and note the record ID.
2. In Inventory → Add copy select the book, enter LAB-A, shelf C3 and AVAILABLE. Repeat for LAB-B. Open Catalogue, search by author and click View. Confirm both accessions.
3. Open Members → Register member. Enter LAB-M1, Test Borrower, borrower@example.org, today and ACTIVE. Repeat with LAB-M2, Test Reader and reader@example.org for the later reservation. Phone is optional.
4. Postman requests 2–15 create and read records, update the book and shelf, and reject duplicate ISBN and invalid email. Verify POST gives 201 and GET gives 200.

### 2. Issue

1. Go to Loans → Issue copy. Choose LAB-M1 and LAB-A, use loan number LAB-L1, issue today and select a due date fourteen days later. Save.
2. In Inventory search LAB-A and check ISSUED. In Members open Test Borrower and verify the loan. Refresh the dashboard and compare stock and open totals.
3. Postman requests 22–23 issue and read the copy. Requests 27–30 change the due date and retrieve loan reports. In Loans → Overdue loans verify the seeded overdue item LN-001.

### 3. Reject repeat issue

1. Reopen the issue form. LAB-A is excluded because its status is ISSUED. To exercise the server directly, submit a second issue in Postman with the same copy ID, an active member and a different loan number.
2. Request 24 expects 409. Request 25 attempts to change the stock flag through PUT and also expects 409. Check the borrower profile for exactly one open loan on that copy.
3. For simultaneous requests run the optional concurrency test below. It creates its own book, two members and a copy.

### 4. Normal and damaged returns

1. Open Loans, find LAB-L1, click View → Return copy and leave Damaged unchecked. Confirm. Inventory should show AVAILABLE. The loan has today's return date and RETURNED.
2. Issue LAB-A again with LAB-L2. Return it with Damaged selected. Confirm MAINTENANCE in Inventory. Leave it there for scenario 5.
3. Postman requests 31–37 verify normal return, repeated return rejection, history retention and damage handling.

### 5. Queue a reservation and check both histories

1. Issue LAB-B to LAB-M1 as LAB-L3. With LAB-A in maintenance, the title now has zero available copies.
2. Open Reservations → Reserve title. Choose the book and LAB-M2. Keep today's request date, select an expiry fourteen days later and save. Open both the book and LAB-M2 profile. Verify the same active reservation ID.
3. Submit the same request again. Expect 409. Return LAB-B normally. Open the first reservation → Fulfill, select LAB-B, enter LAB-L4 and a due date, and save. Confirm a new loan for LAB-M2 and FULFILLED in both histories.
4. Requests 38–50 cover this sequence, invalid expiry, duplicate rejection, history filters, queue priority, fulfillment and cancellation. Request 17 independently checks that a title with available copies cannot be reserved.
5. For a permitted deletion use an unused member. Open View → Deactivate → Confirm, then Delete → Confirm. An existing member with circulation history cannot be removed. Requests 51–60 cover history protection and permitted deletions.

## Reproduce automated checks

Use a local test API on port 8080. Run the concurrency script from the project root. For the optional browser test stop ng serve to free port 4200. Build Angular first. Python 3.10+ and Playwright with Chromium are needed for the browser check.

```sh
python3 tests/validation.py
python3 tests/race.py
(cd frontend && npm run build)
python3 -m venv .venv
source .venv/bin/activate
python -m pip install playwright
python -m playwright install chromium
python tests/browser.py
deactivate
```

The browser script serves the compiled Angular bundle on port 4200 for the test. It leaves its test records in MySQL. The Python test server is only a static file host. All API calls go to the real Java service.

## Verification on 30 December 2026

The production Angular build and Maven package passed with Node 24.24, Angular 19.2.14, OpenJDK 21 and Maven 3.9.9. The API used MySQL 8.4.9 with the supplied schema and seed. Chromium 138 ran the browser checks. The [project report](Project-Report.pdf) includes screenshots from this run.

| Check | Result |
|---|---|
| JSON types and dates | All 10 cases in `tests/validation.py` returned 400 with a message for the affected field. The tests target ID 0 so that a request which incorrectly reaches the lookup would return 404 on the test database. |
| Postman collection | Newman executed 60 requests and passed all 97 assertions. |
| Concurrent lending | One issue returned 201 and the other returned 409. Exactly one loan opened. Returning it restored availability. |
| Browser and routing | The browser suite passed, including mobile search and both return paths. An additional unknown URL redirected to the dashboard. The preflight for PUT from localhost:4200 returned 200 and allowed that origin. |
| Persistence | The publisher for book 4 was Addison-Wesley after a page reload, in MySQL and after restarting Spring Boot. Searching for TEMP-016 after deletion returned no results. |

## Earlier test results and archived evidence

The verification environment used OpenJDK 21, Maven 3.9.9, MySQL 8.4.13, Angular 19.2.14, Node 24.24 and Chromium. The README suggests Node 22 for local setup. The production build, backend package and both ordered Newman runs passed. No manual Postman Desktop or Workbench session is claimed.

| Category | Expected | Observed | Result |
|---|---|---|---|
| Create/read | 201, then 200 and correct relationships | Books, copies, members, loans and reservations returned saved IDs. Both histories showed the request. | Pass |
| Update | Edit persists after page reload and server restart | Browser retained Updated Press after reload. GET /api/books/4 returned Database Design II after restarting the Java process. | Pass |
| Delete/status | 204 for unused master data, 404 on subsequent lookup, 409 for history | Requests 51–60 passed. Browser confirmed INACTIVE and then removed the unused member. | Pass |
| Invalid input | 400 with field errors | Invalid email, early due date and invalid expiry rejected. Browser blocked malformed ISBN. | Pass |
| Business rule | 409 for repeat issue, inactive member, manual status bypass, available-title reservation, duplicate request or queue jumping | All corresponding Newman checks passed. Both return paths produced the required stock state. | Pass |
| Concurrency | Exactly one loan for two competing requests | One 201, one 409 and one open loan. Returned copy became AVAILABLE. | Pass |
| Reporting | Clean seed gives 2 available, 2 open, 1 overdue | Live dashboard returned 2, 2 and 1. Browser rendered status and stock reports. | Pass |
| Mobile | Search remains usable at 390 px | One matching title and no document-level horizontal overflow. | Pass |

Review [Newman results](evidence/Newman.md), [browser output](evidence/Browser.txt), [concurrency output](evidence/Concurrency.txt) and [MySQL output](evidence/MySQL.txt). Screenshots and later runs include additional fictional test records.
