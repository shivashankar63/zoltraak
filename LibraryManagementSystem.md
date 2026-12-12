# LLD 1 — Library Management System

## Problem
Design a library system that stores book titles and their physical copies, registers members, lets members borrow and return copies, and tracks availability.

## Main design decision
A **Book** and a **BookCopy** are different concepts. `Book` represents a title/edition (identified here by ISBN). `BookCopy` represents one physical item with its own barcode and availability. For example, a library can own five copies of *Effective Java*, while each copy can have a different loan status.

## Classes and responsibilities

| Class | Responsibility |
|---|---|
| `Book` | Stores ISBN, title and author. |
| `BookCopy` | Represents one physical copy and controls its availability state. |
| `Member` | Stores library member information. |
| `Loan` | Records which member borrowed which copy, issue date, due date and return date. |
| `LibraryService` | Implements add, search, issue, return and availability use cases. |

## Relationships

- One `Book` can be associated with many `BookCopy` objects.
- One `Member` can have many `Loan` records over time.
- One `Loan` refers to exactly one `Member` and one `BookCopy`.
- A copy can have multiple loans over its lifetime, but only one active loan at a time.

## Important methods

- `addBook(Book)` — adds a title to the catalogue.
- `addBookCopy(BookCopy)` — registers a physical copy for an existing title.
- `registerMember(Member)` — registers a member.
- `searchByTitle(String)` / `searchByAuthor(String)` — searches the catalogue.
- `issueBook(memberId, barcode, loanDays)` — validates the member, copy availability and borrowing limit; then creates a loan.
- `returnBook(loanId)` — closes the loan and makes the physical copy available again.
- `findAvailableCopies(isbn)` — returns available copies for a title.

## Business rules represented

1. ISBN values and copy barcodes are unique in this in-memory model.
2. A physical copy must be available before it can be issued.
3. A member cannot exceed the configured active-loan limit.
4. A returned loan cannot be returned again.
5. A copy becomes available only after its active loan is closed.

## Why `synchronized` is used

The issue and return methods are synchronized to protect shared in-memory state from overlapping calls in this small demonstration. This is not sufficient for a multi-server application. In a database-backed system, use a transaction and enforce the availability/uniqueness rules with row locking, conditional updates and database constraints.

## Run it

Requires Java 17 or newer. Keep the `.java` file in a directory and run:

```bash
javac LibraryManagementSystem.java
java LibraryManagementSystem
```

The `main` method demonstrates adding books and copies, registering a member, searching, issuing a copy, checking availability, and returning it.

## What is intentionally simplified

This is an LLD interview implementation, not a production library platform. It uses in-memory `HashMap` collections instead of a database. It does not implement reservations/waitlists, fines, multiple library branches, authentication, persistence, audit logging or REST APIs. Those can be added as further requirements and would influence the design.
