# Phase 1 · Data model

```mermaid
erDiagram
    Book {
        bigint bookId PK
        varchar isbn UK
        varchar title
        varchar authorName
        varchar publisher "optional"
        varchar category "optional"
        int publicationYear "optional"
    }
    Member {
        bigint memberId PK
        varchar membershipNumber UK
        varchar fullName
        varchar email UK
        varchar phone "optional"
        date joinDate
        varchar memberStatus
    }
    BookCopy {
        bigint copyId PK
        bigint bookId FK
        varchar accessionNumber UK
        varchar shelfLocation "optional"
        varchar copyStatus
        varchar conditionNotes "optional"
    }
    Loan {
        bigint loanId PK
        varchar loanNumber UK
        bigint copyId FK
        bigint memberId FK
        date issueDate
        date dueDate
        date returnDate "optional"
        varchar loanStatus
    }
    Reservation {
        bigint reservationId PK
        bigint bookId FK
        bigint memberId FK
        date reservationDate
        date expiryDate
        varchar reservationStatus
    }
    Book ||--o{ BookCopy : owns
    Book ||--o{ Reservation : queues
    Member ||--o{ Reservation : requests
    Member ||--o{ Loan : borrows
    BookCopy ||--o{ Loan : circulates
```

Each parent may have zero or many children. Each child must have exactly one parent per foreign key.

- Book to BookCopy tracks the physical inventory, even for titles with no copies yet.
- Book to Reservation queues requests for the title, independent of accession.
- Member to Reservation preserves each reader's requests.
- Member to Loan records all borrowing history.
- BookCopy to Loan preserves circulation history. Only one loan per copy can be open.
- A null returnDate means the loan remains open. Other nullable fields are marked optional.
