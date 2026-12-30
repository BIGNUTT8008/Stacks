# 13. Library Catalog, Membership and Lending System

## Section 1 · Student & Project Details

| Field | Details |
|---|---|
| Group/Team/Batch Name | |
| Student Name | |
| Student ID / Register Number | |
| Project Title | 13. Library Catalog, Membership and Lending System |
| Course / Lab / Batch | |
| Submission Date [DD-MM-YYYY] | |

## Section 2 · Problem and objective

Manual registers can show that the library owns a title while leaving staff unsure which copy is available. Staff also need a reliable record of overdue items and the order of pending requests. The objective is to let librarians and library assistants manage physical circulation through one local application. Members are maintained as records.

## Section 3 · Scope and workflow

Staff catalogue a title, enter each accession and register a reader. Issue links a specific copy to an active reader. Return restores availability or places damaged stock in maintenance. When all copies are unavailable, readers can join a title queue. The dashboard reports overdue loans and remaining stock. Authentication, RFID, e-book hosting and payment processing are outside scope.

## Section 4 · Design

Angular Router displays the dashboard, lists, editors and detail pages. Reactive Forms collect input and HttpClient exchanges JSON with Spring Boot. The controller validates requests, the service enforces policies within transactions and Spring Data JPA persists records in MySQL InnoDB. Include the diagram from [ER.md](ER.md) and the status table from the [README](../README.md).

## Section 5 · Implementation and verification

Attach the [API reference](API.md) and [test record](Testing.md). Record the local versions and dates used for your own demonstration.

| Environment | Version or date |
|---|---|
| JDK and Maven | |
| Node and Angular CLI | |
| MySQL and Workbench | |
| Browser and Postman | |
| Local test date | |

## Section 6 · Evidence

Follow [the screenshot guide](Screenshots.md). Insert your captures and record the matching identifiers.

| Figure | Caption | Evidence file and observed result |
|---|---|---|
| 1 | Project structure and configuration | |
| 2 | Live dashboard | |
| 3 | Creation and new record | |
| 4 | Search results and detail | |
| 5 | Edit and reload | |
| 6 | Status transition or permitted deletion | |
| 7 | REST requests and responses | |
| 8 | Persistent tables and relationships | |

## Section 7 · Conclusion

The workflow tracks circulation at accession level and keeps member and title histories intact. The local version uses in-memory list filters over persisted data. For larger collections, a future version could introduce server-side pagination and indexed search.
