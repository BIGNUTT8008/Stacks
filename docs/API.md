# Phase 4 · REST reference

Use `http://127.0.0.1:8080/api` as the base URL. Send JSON with Content-Type application/json. Dates are YYYY-MM-DD. IDs are numeric. Text searches use case-insensitive substring matching. Status names are uppercase. An omitted filter includes all values. Lists are JSON arrays. A missing resource returns 404. Malformed bodies and invalid inputs return 400. Conflicts return 409. A successful hard delete has an empty body.

In request bodies, send text fields (including ISBN and phone) as strings, IDs as positive JSON integers, dates as calendar date strings and `damaged` as `true` or `false`. The publication year also accepts digits sent as text by the Angular form. A value such as `{"damaged": 2}` returns HTTP 400 with a correction in `fields.damaged`.

Each row links to a full request and response recorded in the Newman run. The links use concrete test IDs and dates. Run the collection in order to generate fresh values.

| Method | Path | Purpose | Request JSON | Response JSON | Possible errors |
|---|---|---|---|---|---|
|GET|`/dashboard`|Get stock, open and overdue totals, breakdowns and reports|None|[200](#example-1)|400|
|POST|`/books`|Create title|[Body](#example-2)|[201](#example-2)|400, 409|
|GET|`/books`|List and filter books|None|[200](#example-4)|400|
|PUT|`/books/{id}`|Replace editable fields|[Body](#example-5)|[200](#example-5)|400, 404, 409|
|GET|`/books/{id}`|Read one record|None|[200](#example-6)|400, 404|
|POST|`/members`|Register borrower|[Body](#example-7)|[201](#example-7)|400, 409|
|GET|`/members`|List and filter members|None|[200](#example-10)|400|
|GET|`/members/{id}`|Read one record|None|[200](#example-11)|400, 404|
|POST|`/book-copies`|Add first copy|[Body](#example-12)|[201](#example-12)|400, 404, 409|
|GET|`/book-copies`|List and filter book-copies|None|[200](#example-14)|400|
|PUT|`/book-copies/{id}`|Replace editable fields|[Body](#example-15)|[200](#example-15)|400, 404, 409|
|PUT|`/members/{id}`|Replace editable fields|[Body](#example-19)|[200](#example-19)|400, 404, 409|
|POST|`/loans/issue`|Issue a copy|[Body](#example-22)|[201](#example-22)|400, 404, 409|
|GET|`/book-copies/{id}`|Read one record|None|[200](#example-23)|400, 404|
|PUT|`/loans/{id}`|Extend due date|[Body](#example-27)|[200](#example-27)|400, 404, 409|
|GET|`/loans/{id}`|Read one record|None|[200](#example-28)|400, 404|
|GET|`/loans`|List and filter loans|None|[200](#example-29)|400|
|GET|`/loans/overdue`|Overdue report|None|[200](#example-30)|400|
|PUT|`/loans/{id}/return`|Normal return|[Body](#example-31)|[200](#example-31)|400, 404, 409|
|DELETE|`/loans/{id}`|Reject removal to retain history|None|[409](#example-34)|400, 404, 409|
|POST|`/loans`|Issue a copy|[Body](#example-35)|[201](#example-35)|400, 404, 409|
|POST|`/reservations`|Reserve unavailable title|[Body](#example-40)|[201](#example-40)|400, 404, 409|
|GET|`/reservations`|List and filter reservations|None|[200](#example-42)|400|
|PUT|`/reservations/{id}`|Extend expiry|[Body](#example-44)|[200](#example-44)|400, 404, 409|
|PUT|`/reservations/{id}/fulfill`|Fulfill first request|[Body](#example-48)|[200](#example-48)|400, 404, 409|
|GET|`/reservations/{id}`|Read one record|None|[200](#example-49)|400, 404|
|PUT|`/reservations/{id}/cancel`|Cancel second request|[Body](#example-50)|[200](#example-50)|400, 404, 409|
|DELETE|`/reservations/{id}`|Reject removal to retain history|None|[409](#example-51)|400, 404, 409|
|DELETE|`/book-copies/{id}`|Delete unused copy|None|[204](#example-55)|400, 404, 409|
|DELETE|`/members/{id}`|Delete unused member|None|[204](#example-57)|400, 404, 409|
|DELETE|`/books/{id}`|Delete unused title|None|[204](#example-59)|400, 404, 409|

## Collection filters

| Route | Query parameters |
|---|---|
| /books | q matches title, authorName, isbn, category or publisher |
| /members | q matches name, number, email or phone. status filters membership |
| /book-copies | q matches accession, shelf or notes. status and bookId filter stock |
| /loans | q matches loan number. status, copyId and memberId restrict history |
| /reservations | q matches numeric request, book or member IDs. status, memberId and bookId combine with AND |

For example, `GET /api/reservations?bookId=2&memberId=2&status=ACTIVE` lists that member's current requests for that title. Use `GET /api/loans/overdue` for all late items. Loan and reservation PUT edits only change dueDate or expiryDate. Issue also fulfills an eligible first reservation. Explicit fulfillment returns the created loan. Returns use the server date.

## Recorded examples


## Example 1

**Start run and read dashboard** · `GET /api/dashboard`

No request body.

HTTP 200

```json
{
  "today": "2026-12-17",
  "availableCopies": 3,
  "activeLoans": 3,
  "overdueLoans": 1,
  "copyStatuses": {
    "AVAILABLE": 3,
    "MAINTENANCE": 2,
    "ISSUED": 3
  },
  "loanStatuses": {
    "ACTIVE": 2,
    "RETURNED": 5,
    "OVERDUE": 1
  },
  "availability": [
    {
      "bookId": 1,
      "title": "Pride and Prejudice",
      "total": 2,
      "available": 2
    },
    {
      "bookId": 2,
      "title": "Clean Code",
      "total": 2,
      "available": 0
    },
    {
      "bookId": 3,
      "title": "Introduction to Algorithms",
      "total": 1,
      "available": 0
    },
    {
      "bookId": 4,
      "title": "Database Design II",
      "total": 2,
      "available": 0
    },
    {
      "bookId": 7,
      "title": "Concurrency Lab",
      "total": 1,
      "available": 1
    }
  ],
  "overdue": [
    {
      "loanId": 1,
      "loanNumber": "LN-001",
      "copyId": 3,
      "memberId": 1,
      "issueDate": "2026-11-26",
      "dueDate": "2026-12-10",
      "returnDate": null,
      "loanStatus": "OVERDUE"
    }
  ]
}
```

## Example 2

**Create title** · `POST /api/books`

Request

```json
{
  "isbn": "9780516083712",
  "title": "Database Design",
  "authorName": "Neha Rao",
  "publisher": "Campus Press",
  "category": "Computing",
  "publicationYear": 2022
}
```

HTTP 201

```json
{
  "bookId": 8,
  "isbn": "9780516083712",
  "title": "Database Design",
  "authorName": "Neha Rao",
  "publisher": "Campus Press",
  "category": "Computing",
  "publicationYear": 2022
}
```

## Example 3

**Duplicate ISBN** · `POST /api/books`

Request

```json
{
  "isbn": "9780516083712",
  "title": "Database Design",
  "authorName": "Neha Rao",
  "publisher": "Campus Press",
  "category": "Computing",
  "publicationYear": 2022
}
```

HTTP 409

```json
{
  "status": 409,
  "message": "isbn already exists.",
  "fields": {
    "isbn": "Already in use"
  }
}
```

## Example 4

**Find by author** · `GET /api/books?q=Neha`

No request body.

HTTP 200

```json
[
  {
    "bookId": 4,
    "isbn": "9780515977243",
    "title": "Database Design II",
    "authorName": "Neha Rao",
    "publisher": "Campus Press",
    "category": "Computing",
    "publicationYear": 2022
  },
  {
    "bookId": 8,
    "isbn": "9780516083712",
    "title": "Database Design",
    "authorName": "Neha Rao",
    "publisher": "Campus Press",
    "category": "Computing",
    "publicationYear": 2022
  }
]
```

## Example 5

**Edit title** · `PUT /api/books/8`

Request

```json
{
  "isbn": "9780516083712",
  "title": "Database Design II",
  "authorName": "Neha Rao",
  "publisher": "Campus Press",
  "category": "Computing",
  "publicationYear": 2022
}
```

HTTP 200

```json
{
  "bookId": 8,
  "isbn": "9780516083712",
  "title": "Database Design II",
  "authorName": "Neha Rao",
  "publisher": "Campus Press",
  "category": "Computing",
  "publicationYear": 2022
}
```

## Example 6

**Read updated title** · `GET /api/books/8`

No request body.

HTTP 200

```json
{
  "bookId": 8,
  "isbn": "9780516083712",
  "title": "Database Design II",
  "authorName": "Neha Rao",
  "publisher": "Campus Press",
  "category": "Computing",
  "publicationYear": 2022
}
```

## Example 7

**Register borrower** · `POST /api/members`

Request

```json
{
  "fullName": "Sam Das",
  "email": "sam516083712@example.org",
  "membershipNumber": "M516083712",
  "phone": "+919000000001",
  "joinDate": "2026-12-17",
  "memberStatus": "ACTIVE"
}
```

HTTP 201

```json
{
  "memberId": 10,
  "membershipNumber": "M516083712",
  "fullName": "Sam Das",
  "email": "sam516083712@example.org",
  "phone": "+919000000001",
  "joinDate": "2026-12-17",
  "memberStatus": "ACTIVE"
}
```

## Example 8

**Register waiting reader** · `POST /api/members`

Request

```json
{
  "fullName": "Lee Roy",
  "email": "reader516083712@example.org",
  "membershipNumber": "R516083712",
  "phone": "+919000000001",
  "joinDate": "2026-12-17",
  "memberStatus": "ACTIVE"
}
```

HTTP 201

```json
{
  "memberId": 11,
  "membershipNumber": "R516083712",
  "fullName": "Lee Roy",
  "email": "reader516083712@example.org",
  "phone": "+919000000001",
  "joinDate": "2026-12-17",
  "memberStatus": "ACTIVE"
}
```

## Example 9

**Invalid email** · `POST /api/members`

Request

```json
{
  "fullName": "Sam Das",
  "email": "abc",
  "membershipNumber": "M516083712",
  "phone": "+919000000001",
  "joinDate": "2026-12-17",
  "memberStatus": "ACTIVE"
}
```

HTTP 400

```json
{
  "status": 400,
  "message": "Check the highlighted fields.",
  "fields": {
    "email": "Enter a valid email"
  }
}
```

## Example 10

**Search members** · `GET /api/members?status=ACTIVE&q=516083712`

No request body.

HTTP 200

```json
[
  {
    "memberId": 10,
    "membershipNumber": "M516083712",
    "fullName": "Sam Das",
    "email": "sam516083712@example.org",
    "phone": "+919000000001",
    "joinDate": "2026-12-17",
    "memberStatus": "ACTIVE"
  },
  {
    "memberId": 11,
    "membershipNumber": "R516083712",
    "fullName": "Lee Roy",
    "email": "reader516083712@example.org",
    "phone": "+919000000001",
    "joinDate": "2026-12-17",
    "memberStatus": "ACTIVE"
  }
]
```

## Example 11

**Read borrower** · `GET /api/members/10`

No request body.

HTTP 200

```json
{
  "memberId": 10,
  "membershipNumber": "M516083712",
  "fullName": "Sam Das",
  "email": "sam516083712@example.org",
  "phone": "+919000000001",
  "joinDate": "2026-12-17",
  "memberStatus": "ACTIVE"
}
```

## Example 12

**Add first copy** · `POST /api/book-copies`

Request

```json
{
  "bookId": 8,
  "accessionNumber": "A516083712",
  "shelfLocation": "S1",
  "copyStatus": "AVAILABLE",
  "conditionNotes": null
}
```

HTTP 201

```json
{
  "copyId": 10,
  "bookId": 8,
  "accessionNumber": "A516083712",
  "shelfLocation": "S1",
  "copyStatus": "AVAILABLE",
  "conditionNotes": null
}
```

## Example 13

**Add second copy** · `POST /api/book-copies`

Request

```json
{
  "bookId": 8,
  "accessionNumber": "B516083712",
  "shelfLocation": "S1",
  "copyStatus": "AVAILABLE",
  "conditionNotes": null
}
```

HTTP 201

```json
{
  "copyId": 11,
  "bookId": 8,
  "accessionNumber": "B516083712",
  "shelfLocation": "S1",
  "copyStatus": "AVAILABLE",
  "conditionNotes": null
}
```

## Example 14

**List inventory** · `GET /api/book-copies?bookId=8`

No request body.

HTTP 200

```json
[
  {
    "copyId": 10,
    "bookId": 8,
    "accessionNumber": "A516083712",
    "shelfLocation": "S1",
    "copyStatus": "AVAILABLE",
    "conditionNotes": null
  },
  {
    "copyId": 11,
    "bookId": 8,
    "accessionNumber": "B516083712",
    "shelfLocation": "S1",
    "copyStatus": "AVAILABLE",
    "conditionNotes": null
  }
]
```

## Example 15

**Change shelf** · `PUT /api/book-copies/10`

Request

```json
{
  "bookId": 8,
  "accessionNumber": "A516083712",
  "shelfLocation": "S2",
  "copyStatus": "AVAILABLE",
  "conditionNotes": null
}
```

HTTP 200

```json
{
  "copyId": 10,
  "bookId": 8,
  "accessionNumber": "A516083712",
  "shelfLocation": "S2",
  "copyStatus": "AVAILABLE",
  "conditionNotes": null
}
```

## Example 16

**Reject linked title deletion** · `DELETE /api/books/8`

No request body.

HTTP 409

```json
{
  "status": 409,
  "message": "Title has copies or reservation history.",
  "fields": {}
}
```

## Example 17

**Available title cannot be reserved** · `POST /api/reservations`

Request

```json
{
  "bookId": 8,
  "memberId": 11,
  "reservationDate": "2026-12-17",
  "expiryDate": "2026-12-31"
}
```

HTTP 409

```json
{
  "status": 409,
  "message": "An available copy exists.",
  "fields": {}
}
```

## Example 18

**Reject early due date** · `POST /api/loans`

Request

```json
{
  "loanNumber": "L516083712",
  "copyId": 10,
  "memberId": 10,
  "issueDate": "2026-12-17",
  "dueDate": "2026-12-16"
}
```

HTTP 400

```json
{
  "status": 400,
  "message": "Due date must be on or after issue.",
  "fields": {
    "dueDate": "Due date must be on or after issue."
  }
}
```

## Example 19

**Deactivate borrower** · `PUT /api/members/10`

Request

```json
{
  "fullName": "Sam Das",
  "email": "sam516083712@example.org",
  "membershipNumber": "M516083712",
  "phone": "+919000000001",
  "joinDate": "2026-12-17",
  "memberStatus": "INACTIVE"
}
```

HTTP 200

```json
{
  "memberId": 10,
  "membershipNumber": "M516083712",
  "fullName": "Sam Das",
  "email": "sam516083712@example.org",
  "phone": "+919000000001",
  "joinDate": "2026-12-17",
  "memberStatus": "INACTIVE"
}
```

## Example 20

**Reject inactive borrower** · `POST /api/loans`

Request

```json
{
  "loanNumber": "L516083712",
  "copyId": 10,
  "memberId": 10,
  "issueDate": "2026-12-17",
  "dueDate": "2026-12-31"
}
```

HTTP 409

```json
{
  "status": 409,
  "message": "Member is inactive.",
  "fields": {}
}
```

## Example 21

**Reactivate borrower** · `PUT /api/members/10`

Request

```json
{
  "fullName": "Sam Das",
  "email": "sam516083712@example.org",
  "membershipNumber": "M516083712",
  "phone": "+919000000001",
  "joinDate": "2026-12-17",
  "memberStatus": "ACTIVE"
}
```

HTTP 200

```json
{
  "memberId": 10,
  "membershipNumber": "M516083712",
  "fullName": "Sam Das",
  "email": "sam516083712@example.org",
  "phone": "+919000000001",
  "joinDate": "2026-12-17",
  "memberStatus": "ACTIVE"
}
```

## Example 22

**Issue first copy** · `POST /api/loans/issue`

Request

```json
{
  "loanNumber": "L516083712",
  "copyId": 10,
  "memberId": 10,
  "issueDate": "2026-12-17",
  "dueDate": "2026-12-31"
}
```

HTTP 201

```json
{
  "loanId": 9,
  "loanNumber": "L516083712",
  "copyId": 10,
  "memberId": 10,
  "issueDate": "2026-12-17",
  "dueDate": "2026-12-31",
  "returnDate": null,
  "loanStatus": "ACTIVE"
}
```

## Example 23

**Verify issued copy** · `GET /api/book-copies/10`

No request body.

HTTP 200

```json
{
  "copyId": 10,
  "bookId": 8,
  "accessionNumber": "A516083712",
  "shelfLocation": "S2",
  "copyStatus": "ISSUED",
  "conditionNotes": null
}
```

## Example 24

**Prevent repeat issue** · `POST /api/loans/issue`

Request

```json
{
  "loanNumber": "X516083712",
  "copyId": 10,
  "memberId": 10,
  "issueDate": "2026-12-17",
  "dueDate": "2026-12-31"
}
```

HTTP 409

```json
{
  "status": 409,
  "message": "Copy is not available.",
  "fields": {}
}
```

## Example 25

**Prevent status bypass** · `PUT /api/book-copies/10`

Request

```json
{
  "bookId": 8,
  "accessionNumber": "A516083712",
  "shelfLocation": "S1",
  "copyStatus": "AVAILABLE",
  "conditionNotes": null
}
```

HTTP 409

```json
{
  "status": 409,
  "message": "Use issue or return to change lending status.",
  "fields": {}
}
```

## Example 26

**Reject deactivation while open** · `PUT /api/members/10`

Request

```json
{
  "fullName": "Sam Das",
  "email": "sam516083712@example.org",
  "membershipNumber": "M516083712",
  "phone": "+919000000001",
  "joinDate": "2026-12-17",
  "memberStatus": "INACTIVE"
}
```

HTTP 409

```json
{
  "status": 409,
  "message": "Return outstanding loans first.",
  "fields": {}
}
```

## Example 27

**Extend due date** · `PUT /api/loans/9`

Request

```json
{
  "dueDate": "2027-01-07"
}
```

HTTP 200

```json
{
  "loanId": 9,
  "loanNumber": "L516083712",
  "copyId": 10,
  "memberId": 10,
  "issueDate": "2026-12-17",
  "dueDate": "2027-01-07",
  "returnDate": null,
  "loanStatus": "ACTIVE"
}
```

## Example 28

**Read loan** · `GET /api/loans/9`

No request body.

HTTP 200

```json
{
  "loanId": 9,
  "loanNumber": "L516083712",
  "copyId": 10,
  "memberId": 10,
  "issueDate": "2026-12-17",
  "dueDate": "2027-01-07",
  "returnDate": null,
  "loanStatus": "ACTIVE"
}
```

## Example 29

**List member loans** · `GET /api/loans?memberId=10`

No request body.

HTTP 200

```json
[
  {
    "loanId": 9,
    "loanNumber": "L516083712",
    "copyId": 10,
    "memberId": 10,
    "issueDate": "2026-12-17",
    "dueDate": "2027-01-07",
    "returnDate": null,
    "loanStatus": "ACTIVE"
  }
]
```

## Example 30

**Overdue report** · `GET /api/loans/overdue`

No request body.

HTTP 200

```json
[
  {
    "loanId": 1,
    "loanNumber": "LN-001",
    "copyId": 3,
    "memberId": 1,
    "issueDate": "2026-11-26",
    "dueDate": "2026-12-10",
    "returnDate": null,
    "loanStatus": "OVERDUE"
  }
]
```

## Example 31

**Normal return** · `PUT /api/loans/9/return`

Request

```json
{
  "damaged": false
}
```

HTTP 200

```json
{
  "loanId": 9,
  "loanNumber": "L516083712",
  "copyId": 10,
  "memberId": 10,
  "issueDate": "2026-12-17",
  "dueDate": "2027-01-07",
  "returnDate": "2026-12-17",
  "loanStatus": "RETURNED"
}
```

## Example 32

**Available after return** · `GET /api/book-copies/10`

No request body.

HTTP 200

```json
{
  "copyId": 10,
  "bookId": 8,
  "accessionNumber": "A516083712",
  "shelfLocation": "S2",
  "copyStatus": "AVAILABLE",
  "conditionNotes": null
}
```

## Example 33

**Reject second return** · `PUT /api/loans/9/return`

Request

```json
{
  "damaged": false
}
```

HTTP 409

```json
{
  "status": 409,
  "message": "Already returned.",
  "fields": {}
}
```

## Example 34

**Retain loan history** · `DELETE /api/loans/9`

No request body.

HTTP 409

```json
{
  "status": 409,
  "message": "Loan history is retained. Use return.",
  "fields": {}
}
```

## Example 35

**Issue again** · `POST /api/loans`

Request

```json
{
  "loanNumber": "Z516083712",
  "copyId": 10,
  "memberId": 10,
  "issueDate": "2026-12-17",
  "dueDate": "2026-12-31"
}
```

HTTP 201

```json
{
  "loanId": 10,
  "loanNumber": "Z516083712",
  "copyId": 10,
  "memberId": 10,
  "issueDate": "2026-12-17",
  "dueDate": "2026-12-31",
  "returnDate": null,
  "loanStatus": "ACTIVE"
}
```

## Example 36

**Damaged return** · `PUT /api/loans/10/return`

Request

```json
{
  "damaged": true
}
```

HTTP 200

```json
{
  "loanId": 10,
  "loanNumber": "Z516083712",
  "copyId": 10,
  "memberId": 10,
  "issueDate": "2026-12-17",
  "dueDate": "2026-12-31",
  "returnDate": "2026-12-17",
  "loanStatus": "RETURNED"
}
```

## Example 37

**Verify maintenance** · `GET /api/book-copies/10`

No request body.

HTTP 200

```json
{
  "copyId": 10,
  "bookId": 8,
  "accessionNumber": "A516083712",
  "shelfLocation": "S2",
  "copyStatus": "MAINTENANCE",
  "conditionNotes": null
}
```

## Example 38

**Issue remaining copy** · `POST /api/loans`

Request

```json
{
  "loanNumber": "K516083712",
  "copyId": 11,
  "memberId": 10,
  "issueDate": "2026-12-17",
  "dueDate": "2026-12-31"
}
```

HTTP 201

```json
{
  "loanId": 11,
  "loanNumber": "K516083712",
  "copyId": 11,
  "memberId": 10,
  "issueDate": "2026-12-17",
  "dueDate": "2026-12-31",
  "returnDate": null,
  "loanStatus": "ACTIVE"
}
```

## Example 39

**Reject invalid expiry** · `POST /api/reservations`

Request

```json
{
  "bookId": 8,
  "memberId": 11,
  "reservationDate": "2026-12-17",
  "expiryDate": "2026-12-16"
}
```

HTTP 400

```json
{
  "status": 400,
  "message": "Cannot precede reservation.",
  "fields": {
    "expiryDate": "Cannot precede reservation."
  }
}
```

## Example 40

**Reserve unavailable title** · `POST /api/reservations`

Request

```json
{
  "bookId": 8,
  "memberId": 11,
  "reservationDate": "2026-12-17",
  "expiryDate": "2026-12-31"
}
```

HTTP 201

```json
{
  "reservationId": 5,
  "bookId": 8,
  "memberId": 11,
  "reservationDate": "2026-12-17",
  "expiryDate": "2026-12-31",
  "reservationStatus": "ACTIVE"
}
```

## Example 41

**Reject duplicate request** · `POST /api/reservations`

Request

```json
{
  "bookId": 8,
  "memberId": 11,
  "reservationDate": "2026-12-17",
  "expiryDate": "2026-12-31"
}
```

HTTP 409

```json
{
  "status": 409,
  "message": "Already reserved by this member.",
  "fields": {}
}
```

## Example 42

**Member history** · `GET /api/reservations?memberId=11`

No request body.

HTTP 200

```json
[
  {
    "reservationId": 5,
    "bookId": 8,
    "memberId": 11,
    "reservationDate": "2026-12-17",
    "expiryDate": "2026-12-31",
    "reservationStatus": "ACTIVE"
  }
]
```

## Example 43

**Title history** · `GET /api/reservations?bookId=8`

No request body.

HTTP 200

```json
[
  {
    "reservationId": 5,
    "bookId": 8,
    "memberId": 11,
    "reservationDate": "2026-12-17",
    "expiryDate": "2026-12-31",
    "reservationStatus": "ACTIVE"
  }
]
```

## Example 44

**Extend expiry** · `PUT /api/reservations/5`

Request

```json
{
  "expiryDate": "2027-01-07"
}
```

HTTP 200

```json
{
  "reservationId": 5,
  "bookId": 8,
  "memberId": 11,
  "reservationDate": "2026-12-17",
  "expiryDate": "2027-01-07",
  "reservationStatus": "ACTIVE"
}
```

## Example 45

**Queue second reader** · `POST /api/reservations`

Request

```json
{
  "bookId": 8,
  "memberId": 10,
  "reservationDate": "2026-12-17",
  "expiryDate": "2026-12-31"
}
```

HTTP 201

```json
{
  "reservationId": 6,
  "bookId": 8,
  "memberId": 10,
  "reservationDate": "2026-12-17",
  "expiryDate": "2026-12-31",
  "reservationStatus": "ACTIVE"
}
```

## Example 46

**Free second copy** · `PUT /api/loans/11/return`

Request

```json
{
  "damaged": false
}
```

HTTP 200

```json
{
  "loanId": 11,
  "loanNumber": "K516083712",
  "copyId": 11,
  "memberId": 10,
  "issueDate": "2026-12-17",
  "dueDate": "2026-12-31",
  "returnDate": "2026-12-17",
  "loanStatus": "RETURNED"
}
```

## Example 47

**Reject queue jumping** · `PUT /api/reservations/6/fulfill`

Request

```json
{
  "loanNumber": "F516083712",
  "copyId": 11,
  "dueDate": "2026-12-31"
}
```

HTTP 409

```json
{
  "status": 409,
  "message": "Only the first active reservation can be fulfilled with a matching copy.",
  "fields": {}
}
```

## Example 48

**Fulfill first request** · `PUT /api/reservations/5/fulfill`

Request

```json
{
  "loanNumber": "F516083712",
  "copyId": 11,
  "dueDate": "2026-12-31"
}
```

HTTP 200

```json
{
  "loanId": 12,
  "loanNumber": "F516083712",
  "copyId": 11,
  "memberId": 11,
  "issueDate": "2026-12-17",
  "dueDate": "2026-12-31",
  "returnDate": null,
  "loanStatus": "ACTIVE"
}
```

## Example 49

**Read fulfilled request** · `GET /api/reservations/5`

No request body.

HTTP 200

```json
{
  "reservationId": 5,
  "bookId": 8,
  "memberId": 11,
  "reservationDate": "2026-12-17",
  "expiryDate": "2027-01-07",
  "reservationStatus": "FULFILLED"
}
```

## Example 50

**Cancel second request** · `PUT /api/reservations/6/cancel`

Request

```json
{}
```

HTTP 200

```json
{
  "reservationId": 6,
  "bookId": 8,
  "memberId": 10,
  "reservationDate": "2026-12-17",
  "expiryDate": "2026-12-31",
  "reservationStatus": "CANCELLED"
}
```

## Example 51

**Retain reservation history** · `DELETE /api/reservations/5`

No request body.

HTTP 409

```json
{
  "status": 409,
  "message": "Reservation history is retained. Use cancel.",
  "fields": {}
}
```

## Example 52

**Retain copy history** · `DELETE /api/book-copies/10`

No request body.

HTTP 409

```json
{
  "status": 409,
  "message": "Copy has loan history.",
  "fields": {}
}
```

## Example 53

**Retain member history** · `DELETE /api/members/10`

No request body.

HTTP 409

```json
{
  "status": 409,
  "message": "History exists. Deactivate instead.",
  "fields": {}
}
```

## Example 54

**Add unused copy** · `POST /api/book-copies`

Request

```json
{
  "bookId": 8,
  "accessionNumber": "T516083712",
  "shelfLocation": "S1",
  "copyStatus": "AVAILABLE",
  "conditionNotes": null
}
```

HTTP 201

```json
{
  "copyId": 12,
  "bookId": 8,
  "accessionNumber": "T516083712",
  "shelfLocation": "S1",
  "copyStatus": "AVAILABLE",
  "conditionNotes": null
}
```

## Example 55

**Delete unused copy** · `DELETE /api/book-copies/12`

No request body.

HTTP 204

Empty response.

## Example 56

**Add unused member** · `POST /api/members`

Request

```json
{
  "fullName": "Sam Das",
  "email": "tmp516083712@example.org",
  "membershipNumber": "T516083712",
  "phone": "+919000000001",
  "joinDate": "2026-12-17",
  "memberStatus": "ACTIVE"
}
```

HTTP 201

```json
{
  "memberId": 12,
  "membershipNumber": "T516083712",
  "fullName": "Sam Das",
  "email": "tmp516083712@example.org",
  "phone": "+919000000001",
  "joinDate": "2026-12-17",
  "memberStatus": "ACTIVE"
}
```

## Example 57

**Delete unused member** · `DELETE /api/members/12`

No request body.

HTTP 204

Empty response.

## Example 58

**Add unused title** · `POST /api/books`

Request

```json
{
  "isbn": "9781516083712",
  "title": "Database Design",
  "authorName": "Neha Rao",
  "publisher": "Campus Press",
  "category": "Computing",
  "publicationYear": 2022
}
```

HTTP 201

```json
{
  "bookId": 10,
  "isbn": "9781516083712",
  "title": "Database Design",
  "authorName": "Neha Rao",
  "publisher": "Campus Press",
  "category": "Computing",
  "publicationYear": 2022
}
```

## Example 59

**Delete unused title** · `DELETE /api/books/10`

No request body.

HTTP 204

Empty response.

## Example 60

**Verify removed title** · `GET /api/books/10`

No request body.

HTTP 404

```json
{
  "status": 404,
  "message": "Book not found.",
  "fields": {}
}
```
