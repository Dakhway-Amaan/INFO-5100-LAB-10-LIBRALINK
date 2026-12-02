# LibraLink – Library & Book Supply Network

A simple Java Swing + MySQL (JDBC) application, built as a NetBeans **Java with Ant** project.

## Problem

Public libraries, university libraries and book distributors each use separate systems.
Patrons wait for books another library already owns, restocking is done by email, and
damaged books are never tracked. **LibraLink connects them through work requests.**

## Enterprises (in the Boston network)

| Enterprise | Type | Why it is needed |
|---|---|---|
| City Public Library | Library | Serves patrons; orders new books; reports damaged books |
| University Library | Library | Lends books the City library does not have (inter-library loan) |
| BookHub Distributor | Distributor | Sells new books and replaces damaged ones |

## Roles and logins

| Role | Type | Login (password) | Can do |
|---|---|---|---|
| System Admin | Admin | `admin` (`admin`) | CRUD networks, enterprises, users; chart |
| Library Admin | Admin | `libadmin`, `uniadmin` (`1234`) | CRUD books, librarians & patrons; approve purchase orders; chart |
| Distributor Admin | Admin | `distadmin` (`1234`) | CRUD warehouse inventory; ship orders; replace damaged books; chart |
| Librarian | Normal | `librarian`, `unilibrarian` (`1234`) | Issue/return books; send inter-library loans, purchase orders, damaged reports |
| Patron | Normal | `patron`, `patron2` (`1234`) | Search books, place/cancel holds, see loans |

## Work requests (4 in total, 3 between enterprises)

| Request | From → To | Steps | What changes in the database |
|---|---|---|---|
| Hold | Patron → Librarian (same library) | Pending → Issued / Rejected | Issue creates a loan and takes 1 copy off the shelf |
| Inter-Library Loan | Library → other Library | Requested → Approved / Rejected | Copies move from the lending library to the borrowing library |
| Purchase Order | Library → Distributor | Pending Approval → Approved (Library Admin) → Shipped (Distributor) | Warehouse stock goes down, library stock goes up |
| Damaged Return | Library → Distributor | Reported → Replaced | Damaged copies leave the shelf; the distributor sends new ones |

## Database (6 tables)

`network`, `enterprise`, `user_account`, `book`, `loan`, `work_request` – see [database/schema.sql](database/schema.sql).

## Code structure (24 files)

```
src/libralink
├── Main.java                 starts the app
├── model/                    plain data classes
│   └── Network, Enterprise, User, Book, Loan, WorkRequest
├── dao/                      database code (JDBC)
│   ├── DAO.java              interface: getAll, insert, update, delete
│   ├── DBConnection.java     connects to MySQL
│   └── NetworkDAO, EnterpriseDAO, UserDAO, BookDAO, LoanDAO, WorkRequestDAO
└── ui/                       Swing screens
    ├── LoginFrame.java       login, opens the right window for the role
    ├── BaseFrame.java        abstract parent of every role window (sidebar menu + pages)
    ├── SystemAdminFrame, LibraryAdminFrame, DistributorAdminFrame, LibrarianFrame, PatronFrame
    ├── BookPanel.java        book CRUD screen (shared by both admins)
    └── UI.java               small helpers (tables, forms, messages, bar chart)
```

**OOP used:** interface (`DAO<T>` implemented by 6 DAOs), abstract class + inheritance
(`BaseFrame` → 5 role windows), polymorphism (`LoginFrame.createFrame()` returns a `BaseFrame`,
each subclass has its own `addTabs()` / `loadData()`), encapsulation (private fields + getters).

## How to run

1. Start MySQL in Docker (from the project folder):
   ```powershell
   docker compose up -d
   ```
   MySQL runs on port **3307**; tables and demo data are created automatically the first time.
2. Open NetBeans → **File → Open Project** → select the `LibraLink` folder.
3. Press **F6** (Run). The MySQL driver is already in `lib/`.

Reset the database to the demo data:
```powershell
docker compose down -v
```
```powershell
docker compose up -d
```

**MySQL Workbench:** host `127.0.0.1`, port `3307`, user `libralink`, password `libralink123`.

## Demo script

1. **patron** → Search Books → select *The Great Gatsby* → Place Hold.
2. **librarian** → Holds → Issue Book. Then Loans → Return Book.
3. **librarian** → Inter-Library Loans → borrow *Design Patterns* from University Library.
   **unilibrarian** → Inter-Library Loans → Approve.
4. **librarian** → Purchase Orders → order 3 × *Introduction to Algorithms*.
   **libadmin** → Purchase Orders → Approve. **distadmin** → Purchase Orders → Ship Order.
5. **librarian** → Damaged Books → report 1 × *1984*. **distadmin** → Damaged Returns → Send Replacement.
6. Any admin → Reports tab.

## Screenshots

App screenshots: [`screenshots/app`](screenshots/app). MySQL Workbench CRUD screenshots: [`screenshots/db`](screenshots/db).
