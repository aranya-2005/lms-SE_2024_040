# Library Management System (LMS)

A desktop library application written in Java (Swing + SQLite). It manages books, DVDs
and magazines, members, and loans, and keeps everything in a local database.

## Features
- Add items (Book, DVD, Magazine) and members, with validation and clear error dialogs
- Borrow and return items, with a per-member borrowing limit
- Search by title, id or author (case-insensitive)
- Loan Report and Loan History (JOIN over three tables)
- Data is saved in SQLite, so everything survives a restart
- Background import of sample books with a progress bar (the window never freezes)
- A daemon thread shows how many loans are overdue

## How to run
Requires Java 21 or newer.

```
java -jar target/lms.jar
```

To build the jar yourself: `mvn package`, or use the Maven tool window in IntelliJ
(Lifecycle > package). The database file `lms.db` is created next to where you start the app.

To see overdue loans immediately (demo): `java -Dlms.loan.days=0 -jar target/lms.jar`

## Screenshot
![LMS main window](docs/week12-app.png)

## Architecture
The project follows MVC. The window never touches the model directly.

| Layer | Package | Classes |
|---|---|---|
| View | `lms.ui` | `MainFrame`, `ImportWorker` |
| Controller | `lms.service` | `LibraryController`, `OverdueChecker` |
| Model | `lms.model`, `lms.service` | `LibraryItem`, `Book`, `DVD`, `Magazine`, `Member`, `Student`, `Staff`, `Library`, `Repository<T>` |
| Data access | `lms.dao` | `Database`, `ItemDAO`, `MemberDAO`, `LoanDAO` |
| Errors | `lms.exception` | `ItemNotAvailableException`, `MemberNotFoundException`, `DataAccessException` |

Entry point: `lms.GuiMain`.

## Author
Aranya Muralikaran, SE/2024/040