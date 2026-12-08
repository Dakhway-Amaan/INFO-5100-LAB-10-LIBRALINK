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
| Distributor Admin | Admin | `distadmin` (`1234`) | CRUD warehouse inventory; ship or reject orders; replace damaged books; chart |
| Librarian | Normal | `librarian`, `unilibrarian` (`1234`) | Issue books (for holds or walk-ins), take returns; send inter-library loans, purchase orders, damaged reports |
| Patron | Normal | `patron`, `patron2` (`1234`) | Search books, place/cancel holds, see loans, pay fines |

Every role opens on a **Home** page with cards showing what needs attention (e.g. "Holds waiting", "Orders to ship").

**Fines:** books are lent for 14 days. A late return creates a fine of **$0.50 per day**, and a patron
with an unpaid fine cannot borrow again until they pay it (demo: `patron2` starts with a $3.00 fine).

**Passwords** are stored as SHA-256 hashes, never as plain text. When an admin edits a user, the
password box stays empty: leave it empty to keep the current password, or type a new one (at least 4 characters).

## Work requests (4 in total, 3 between enterprises)

| Request | From → To | Steps | What changes in the database |
|---|---|---|---|
| Hold | Patron → Librarian (same library) | Pending → Issued → Returned (or Rejected) | Issue creates a loan and takes 1 copy off the shelf; returning the book closes the hold |
| Inter-Library Loan | Library → other Library | Requested → Approved → Returned (or Rejected) | Approve: copies move to the borrowing library. Return to Lender: they go back |
| Purchase Order | Library → Distributor | Pending Approval → Approved (Library Admin) → Shipped or Rejected by Distributor (with a reason) | Shipping: warehouse stock goes down, library stock goes up |
| Damaged Return | Library → Distributor | Reported → Replaced | Damaged copies leave the shelf; the distributor sends new ones |

## Database (6 tables)

`network`, `enterprise`, `user_account`, `book`, `loan` (including `fine_amount`, `fine_paid`), `work_request` – see [database/schema.sql](database/schema.sql).

## Code structure (24 files)

```
src/libralink
├── Main.java                 starts the app
├── model/                    plain data classes
│   └── Network, Enterprise, User, Book, Loan, WorkRequest
├── db/                       database code (JDBC)
│   ├── DB.java               interface: getAll, insert, update, delete
│   ├── DBConnection.java     connects to MySQL
│   └── NetworkDB, EnterpriseDB, UserDB, BookDB, LoanDB, WorkRequestDB
└── ui/                       Swing screens
    ├── LoginFrame.java       login, opens the right window for the role
    ├── BaseFrame.java        abstract parent of every role window (sidebar menu + pages)
    ├── SystemAdminFrame, LibraryAdminFrame, DistributorAdminFrame, LibrarianFrame, PatronFrame
    ├── BookPanel.java        book CRUD screen (shared by both admins)
    └── UI.java               small helpers (tables, forms, messages, bar chart)
```

**OOP used:** interface (`DB<T>` implemented by 6 database classes), abstract class + inheritance
(`BaseFrame` → 5 role windows), polymorphism (`LoginFrame.createFrame()` returns a `BaseFrame`,
each subclass has its own `addTabs()` / `loadData()`), encapsulation (private fields + getters).

## How to run

1. Start MySQL in Docker (from the project folder):
   ```powershell
   docker compose up -d
   ```
   MySQL runs on port **3307**; tables and demo data are created automatically the first time.
   The container uses the `America/New_York` time zone so that "days late" matches the app's clock;
   change `TZ` in `docker-compose.yml` if you are in another time zone.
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
   On Loans, return the **OVERDUE** book to create a fine; try issuing a walk-in book to Peter/`patron2`
   (blocked because of his unpaid fine), then log in as **patron2** → My Loans → Pay Fine.
3. **librarian** → Inter-Library Loans → borrow *Design Patterns* from University Library.
   **unilibrarian** → Inter-Library Loans → Approve. Later **librarian** → Return to Lender.
4. **librarian** → Purchase Orders → order 3 × *Introduction to Algorithms*.
   **libadmin** → Purchase Orders → Approve. **distadmin** → Purchase Orders → Ship Order
   (or Reject with a reason, which the library then sees in red).
5. **librarian** → Damaged Books → report 1 × *1984*. **distadmin** → Damaged Returns → Send Replacement.
6. Any admin → Reports tab.

## Testing

165 automated checks (all passing), including 106 that drive the real screens. See
[docs/TEST_REPORT.md](docs/TEST_REPORT.md) for every test with its severity and result.

## Screenshots

App screenshots: [`screenshots/app`](screenshots/app). MySQL Workbench CRUD screenshots: [`screenshots/db`](screenshots/db).
