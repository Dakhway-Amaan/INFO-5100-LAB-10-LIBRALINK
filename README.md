# LibraLink – Library & Book Supply Network

A simple Java Swing + MySQL (JDBC) application, built as a NetBeans **Java with Ant** project.

## Problem

Libraries and book distributors each use separate systems. Restocking is done by email,
unsold stock sits on library shelves, and damaged books are never tracked from start to finish.
**LibraLink connects them through work requests.**

## Enterprises (in the Boston network)

| Enterprise | Type | Why it is needed |
|---|---|---|
| City Public Library | Library | Serves patrons; orders new books; reports damaged books; returns unsold stock |
| BookHub Distributor | Distributor | Sells new books, replaces damaged ones and takes back unsold stock |

## Roles and logins (4 roles: 2 admin, 2 normal)

Every account belongs to one library or distributor. Networks, enterprises and the admin accounts
are created by `database/seed.sql`.

| Role | Type | Login (password) | Can do |
|---|---|---|---|
| Library Admin | Admin | `libadmin` (`1234`) | CRUD books, librarians & patrons; approve purchase orders; send stock returns; chart |
| Distributor Admin | Admin | `distadmin` (`1234`) | CRUD warehouse inventory; ship or reject orders; replace damaged books; accept or reject stock returns; chart |
| Librarian | Normal | `librarian`, `mthompson` (`1234`) | Issue books (for holds or walk-ins), take returns; send purchase orders and damaged reports |
| Patron | Normal | `patron`, `patron2` (`1234`) | Search books, place/cancel holds, see loans, pay fines |

**Demo data:** City Public Library has 21 titles, BookHub Distributor has 24 titles in its warehouse, and
there are 12 patrons, 40 loans over the last six months (some returned late with fines, 9 still out,
3 of them overdue) and 15 work requests covering every type and status. Every account's password is `1234`;
the other patrons are `jlee`, `arahman`, `cmendes`, `echen`, `mjohnson`, `srossi`, `dkim`, `goneill`, `nwilliams`, `fali`.
Dates are relative to the day the database is created, so the data always looks current.

Every role opens on a **Home** page with cards showing what needs attention (e.g. "Holds waiting", "Orders to ship").

**Fines:** books are lent for 14 days. A late return creates a fine of **$0.50 per day**, and a patron
with an unpaid fine cannot borrow again until they pay it (demo: `patron2` and `arahman` each start with a $3.00 unpaid fine).

**Passwords** are stored as SHA-256 hashes, never as plain text. When an admin edits a user, the
password box stays empty: leave it empty to keep the current password, or type a new one (at least 4 characters).

## Work requests (4 in total, 3 between enterprises)

| Request | From → To | Steps | What changes in the database |
|---|---|---|---|
| Hold | Patron → Librarian (same library) | Pending → Issued → Returned (or Rejected) | Issue creates a loan and takes 1 copy off the shelf; returning the book closes the hold |
| Purchase Order | Library → Distributor | Pending Approval → Approved (Library Admin) → Shipped or Rejected by Distributor (with a reason) | Shipping: warehouse stock goes down, library stock goes up |
| Damaged Return | Library → Distributor | Reported → Replaced | Damaged copies leave the shelf; the distributor sends new ones |
| Stock Return | Library Admin → Distributor Admin | Requested → Accepted (or Rejected) | Accepting moves the unsold copies from the library shelf back into the warehouse |

## Database (6 tables)

`network`, `enterprise`, `user_account`, `book`, `loan` (including `fine_amount`, `fine_paid`), `work_request` – see [database/schema.sql](database/schema.sql).

## Code structure (21 files)

```
src/libralink
├── Main.java                 starts the app
├── model/                    plain data classes
│   └── Enterprise, User, Book, Loan, WorkRequest
├── db/                       database code (JDBC)
│   ├── DB.java               interface: getAll, insert, update, delete
│   ├── DBConnection.java     connects to MySQL
│   └── EnterpriseDB, UserDB, BookDB, LoanDB, WorkRequestDB
└── ui/                       Swing screens
    ├── LoginFrame.java       login, opens the right window for the role
    ├── BaseFrame.java        abstract parent of every role window (sidebar menu + pages)
    ├── LibraryAdminFrame, DistributorAdminFrame, LibrarianFrame, PatronFrame
    ├── BookPanel.java        book CRUD screen (shared by both admins)
    └── UI.java               small helpers (tables, forms, messages, bar chart)
```

**OOP used:** interface (`DB<T>` implemented by 5 database classes), abstract class + inheritance
(`BaseFrame` → 4 role windows), polymorphism (`LoginFrame.createFrame()` returns a `BaseFrame`,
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

1. **patron** → Search Books → select *Dune* → Place Hold (her hold on *The Great Gatsby* is already waiting).
2. **librarian** → Holds → Issue Book. Then Loans → Return Book.
   On Loans, return the **OVERDUE** book to create a fine; try issuing a walk-in book to Peter/`patron2`
   (blocked because of his unpaid fine), then log in as **patron2** → My Loans → Pay Fine.
3. **libadmin** → Stock Returns → send 1 × *The Hobbit* back to BookHub (copies stay on the shelf).
   **distadmin** → Stock Returns → Accept Return (library −1, warehouse +1) or Reject.
4. **librarian** → Purchase Orders → order 3 × *Introduction to Algorithms*.
   **libadmin** → Purchase Orders → Approve. **distadmin** → Purchase Orders → Ship Order
   (or Reject with a reason, which the library then sees in red).
5. **librarian** → Damaged Books → report 1 × *1984*. **distadmin** → Damaged Returns → Send Replacement.
6. Any admin → Reports tab.

## Testing

146 automated checks (all passing), including 89 that drive the real screens: they fill in forms,
click the buttons and then check the database. Every suite runs on a fresh copy of the database.

## Screenshots

App screenshots: [`screenshots/app`](screenshots/app). MySQL Workbench CRUD screenshots: [`screenshots/db`](screenshots/db).
