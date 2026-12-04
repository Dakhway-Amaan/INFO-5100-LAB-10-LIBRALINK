# LibraLink – Test Report

**Date:** 3 December 2026  **Build:** NetBeans Ant (`ant jar`)  **Database:** MySQL 8.4 in Docker

## 1. Summary

| Suite | What it covers | Checks | Passed | Failed |
|---|---|---|---|---|
| Setup | Build, database scripts, driver | 3 | 3 | 0 |
| R-01 DAO regression | CRUD + all 4 work requests at the database level | 35 | 35 | 0 |
| R-02 New features | Fines, walk-in issue, distributor reject | 21 | 21 | 0 |
| Full UI + DB suite | Real screens: forms filled, rows selected, buttons clicked, database checked afterwards | 106 | 106 | 0 |
| **Total** | | **165** | **165** | **0** |

**By severity (full UI suite):** Critical 24/24 · High 47/47 · Medium 32/32 · Low 3/3

**Result: all tests pass and all 7 issues from the first run are fixed** (section 5), each one proven by a test.

### Test run history

| Run | Tests | Result | Notes |
|---|---|---|---|
| Run 1 | 153 | 153 passed | Code review found 7 open issues (2 Medium, 5 Low) |
| Run 2 (after fixes) | 165 | 164 passed, 1 failed | C-14 failed because **the test** used a 1-letter password; the app was right to reject it. Test data corrected |
| Run 3 | 165 | **165 passed** | Also checked on the real database: every user logs in and every page opens |

## 2. Severity levels

| Severity | Meaning if this test failed |
|---|---|
| **Critical** | App crashes, cannot log in, a core work request is broken, or data becomes wrong (e.g. negative stock) |
| **High** | A feature or CRUD operation does not work, or a business rule / security rule is not enforced |
| **Medium** | Wrong or missing validation / error message; a screen shows the wrong number |
| **Low** | Cosmetic or minor inconvenience |

## 3. How the tests were run

* Every suite ran on its **own fresh copy of the database** (separate Docker container on port 3310), so tests do not depend on each other and the real data on port 3307 was not touched.
* The full suite **drives the real Swing windows**: it types into the text fields, picks combo-box items, selects table rows and clicks the buttons. A helper answers the pop-up dialogs (Yes / OK / Cancel) and records their text.
* After each action the test **checks the database** (for example the book quantity or the request status), not only the message on the screen.

## 4. Test results

### Setup (3/3 passed)

| ID | Test | Severity | Result | What the app showed / checked |
|---|---|---|---|---|
| S-01 | Project builds with NetBeans Ant | **Critical** | ✅ Pass | `BUILD SUCCESSFUL`, no compiler warnings |
| S-02 | `schema.sql` and `seed.sql` load into a new MySQL | **Critical** | ✅ Pass | 0 SQL errors while loading |
| S-03 | MySQL JDBC driver is in `lib/` and on the classpath | **Critical** | ✅ Pass | `mysql-connector-j-9.1.0.jar` loaded, all connections worked |

### Full UI + DB suite (106/106 passed)

#### Login (9/9 passed)

| ID | Test | Severity | Result | What the app showed / checked |
|---|---|---|---|---|
| A-01 | Log in as admin opens the SystemAdminFrame | **Critical** | ✅ Pass | opened SystemAdminFrame |
| A-02 | Log in as libadmin opens the LibraryAdminFrame | **Critical** | ✅ Pass | opened LibraryAdminFrame |
| A-03 | Log in as distadmin opens the DistributorAdminFrame | **Critical** | ✅ Pass | opened DistributorAdminFrame |
| A-04 | Log in as librarian opens the LibrarianFrame | **Critical** | ✅ Pass | opened LibrarianFrame |
| A-05 | Log in as patron opens the PatronFrame | **Critical** | ✅ Pass | opened PatronFrame |
| A-06 | Wrong password is rejected with a message | **High** | ✅ Pass | Wrong username or password. |
| A-07 | Empty username/password is rejected | **Medium** | ✅ Pass | Wrong username or password. |
| A-08 | Account with no enterprise cannot log in (except System Admin) | **Medium** | ✅ Pass | This account is not linked to a library or distributor. |
| A-09 | Logout closes the window and shows the login screen | **Medium** | ✅ Pass | back at login |

#### System Admin CRUD (18/18 passed)

| ID | Test | Severity | Result | What the app showed / checked |
|---|---|---|---|---|
| C-01 | Create network | **High** | ✅ Pass | Network added. |
| C-02 | Update network | **High** | ✅ Pass | Network updated. |
| C-03 | Delete network (after confirming) | **High** | ✅ Pass | Delete this network? / Network deleted. |
| C-04 | Network with empty name is rejected | **Medium** | ✅ Pass | Name is required. |
| C-05 | Duplicate network name is rejected | **Medium** | ✅ Pass | This value already exists. Please use a different one. |
| C-06 | Network that has enterprises cannot be deleted | **High** | ✅ Pass | Delete this network? / This record is used by other records, so it cannot be deleted or changed. |
| C-07 | Create enterprise | **High** | ✅ Pass | Enterprise added. |
| C-08 | Update enterprise | **High** | ✅ Pass | Enterprise updated. |
| C-09 | Delete enterprise | **High** | ✅ Pass | Delete this enterprise? / Enterprise deleted. |
| C-10 | Enterprise that has users/books cannot be deleted | **High** | ✅ Pass | Delete this enterprise? / This record is used by other records, so it cannot be deleted or changed. |
| C-11 | Create user account | **High** | ✅ Pass | User added. |
| C-12 | Update user with an empty password box keeps the old password | **High** | ✅ Pass | User updated. |
| C-13 | Delete user account | **High** | ✅ Pass | Delete this user? / User deleted. |
| C-14 | Duplicate username is rejected | **Medium** | ✅ Pass | This value already exists. Please use a different one. |
| C-15 | Librarian cannot be put in a distributor | **Medium** | ✅ Pass | A Librarian must belong to a library. |
| C-16 | System Admin cannot belong to an enterprise | **Medium** | ✅ Pass | A System Admin must have enterprise 'None'. |
| C-17 | Admin cannot delete their own account | **High** | ✅ Pass | You cannot delete your own account. |
| C-18 | Update/Delete with no row selected shows a message | **Medium** | ✅ Pass | Please select a row in the table first. |

#### Security (4/4 passed)

| ID | Test | Severity | Result | What the app showed / checked |
|---|---|---|---|---|
| C-20 | Passwords are stored as SHA-256 hashes, not plain text | **High** | ✅ Pass | stored e6c3da5b2066... (64 chars) |
| C-21 | Typing a new password changes it (old one stops working) | **Medium** | ✅ Pass | User updated. |
| C-22 | Password boxes hide what is typed | **Low** | ✅ Pass | masked |
| C-23 | New user without a password is rejected | **Medium** | ✅ Pass | Password is required. |

#### System Admin (1/1 passed)

| ID | Test | Severity | Result | What the app showed / checked |
|---|---|---|---|---|
| C-19 | Home cards show correct counts | **Medium** | ✅ Pass | networks=1, users=8 |

#### Library Admin CRUD (10/10 passed)

| ID | Test | Severity | Result | What the app showed / checked |
|---|---|---|---|---|
| L-01 | Add book | **High** | ✅ Pass | Book added. |
| L-02 | Update book | **High** | ✅ Pass | Book updated. |
| L-03 | Delete book | **High** | ✅ Pass | Delete this book? / Book deleted. |
| L-04 | Negative quantity is rejected | **Medium** | ✅ Pass | Quantity cannot be negative. |
| L-05 | Price that is not a number is rejected | **Medium** | ✅ Pass | Price must be a number, e.g. 12.99 |
| L-06 | Same ISBN twice in one library is rejected | **Medium** | ✅ Pass | This value already exists. Please use a different one. |
| L-07 | Book that has loans cannot be deleted | **High** | ✅ Pass | Delete this book? / This record is used by other records, so it cannot be deleted or changed. |
| L-08 | Add librarian | **High** | ✅ Pass | Person added. |
| L-09 | Update librarian/patron | **High** | ✅ Pass | Person updated. |
| L-10 | Delete librarian/patron | **High** | ✅ Pass | Delete this person? / Person deleted. |

#### Purchase Order (11/11 passed)

| ID | Test | Severity | Result | What the app showed / checked |
|---|---|---|---|---|
| L-11 | Library Admin approves a pending order | **Critical** | ✅ Pass | Order approved. The distributor can now ship it. |
| L-12 | Approving an already approved order is blocked | **High** | ✅ Pass | This request is 'Approved'. This action only works when it is 'Pending Approval'. |
| L-13 | Library Admin rejects a pending order | **High** | ✅ Pass | Order rejected. |
| D-04 | Distributor only sees approved / shipped / rejected-by-distributor orders | **High** | ✅ Pass | 1 order(s) visible |
| D-05 | Shipping more than the warehouse has is blocked and nothing changes | **Critical** | ✅ Pass | Not enough copies available. |
| D-06 | Ship order moves stock from warehouse to library | **Critical** | ✅ Pass | Order shipped. The books were added to the library's stock. |
| D-07 | Distributor rejects an order with a reason | **High** | ✅ Pass | Why are you rejecting this order? (the library will see this) / Order rejected. The library can see your reason. |
| D-08 | Pressing Cancel in the reject box changes nothing | **Medium** | ✅ Pass | Why are you rejecting this order? (the library will see this) |
| B-13 | Librarian sends a purchase order | **High** | ✅ Pass | Order sent. Your Library Admin must approve it first. |
| B-14 | Librarian deletes an order still pending approval | **Medium** | ✅ Pass | Delete this order? / Order deleted. |
| B-15 | An order that is already shipped cannot be deleted | **Medium** | ✅ Pass | Only orders that are still 'Pending Approval' can be deleted. |

#### Library Admin (1/1 passed)

| ID | Test | Severity | Result | What the app showed / checked |
|---|---|---|---|---|
| L-14 | Home cards show correct counts | **Medium** | ✅ Pass | titles=5, fines=$3.00 |

#### Distributor Admin CRUD (3/3 passed)

| ID | Test | Severity | Result | What the app showed / checked |
|---|---|---|---|---|
| D-01 | Add inventory book | **High** | ✅ Pass | Book added. |
| D-02 | Update inventory book | **High** | ✅ Pass | Book updated. |
| D-03 | Delete inventory book | **High** | ✅ Pass | Delete this book? / Book deleted. |

#### Damaged Return (4/4 passed)

| ID | Test | Severity | Result | What the app showed / checked |
|---|---|---|---|---|
| D-09 | Send replacement for a damaged book | **High** | ✅ Pass | Replacement copies sent to the library. |
| D-10 | Replacement for a title the warehouse does not stock shows a message | **Medium** | ✅ Pass | The warehouse does not stock this book. Add it to the inventory first. |
| B-16 | Report damaged copies: they leave the shelf | **High** | ✅ Pass | Damaged copies removed from the shelf and reported to the distributor. |
| B-17 | Reporting more copies than on the shelf is blocked and nothing is saved | **Critical** | ✅ Pass | Not enough copies available. |

#### Distributor Admin (1/1 passed)

| ID | Test | Severity | Result | What the app showed / checked |
|---|---|---|---|---|
| D-11 | Home cards show correct counts | **Medium** | ✅ Pass | to ship=1, damaged=1 |

#### Hold (8/8 passed)

| ID | Test | Severity | Result | What the app showed / checked |
|---|---|---|---|---|
| B-01 | Issue a patron's hold: loan created, one copy leaves the shelf | **Critical** | ✅ Pass | Book issued. It is due back in 14 days. |
| B-02 | Issuing the same hold twice is blocked | **Critical** | ✅ Pass | This request is 'Issued'. This action only works when it is 'Pending'. |
| B-03 | Reject a pending hold | **High** | ✅ Pass | Hold rejected. |
| B-22 | Returning a held book closes its hold (status Returned) | **Medium** | ✅ Pass | hold #1 is now Returned |
| P-03 | Patron places a hold | **High** | ✅ Pass | Hold placed. The librarian will issue the book to you. |
| P-09 | A second hold on the same book is blocked | **Low** | ✅ Pass | You already have a hold waiting for this book. |
| P-04 | Patron cancels a pending hold | **Medium** | ✅ Pass | Cancel this hold? / Hold cancelled. |
| P-05 | A hold that is no longer pending cannot be cancelled | **Medium** | ✅ Pass | Cancel this hold? / This request is 'Returned'. This action only works when it is 'Pending'. |

#### Loans (4/4 passed)

| ID | Test | Severity | Result | What the app showed / checked |
|---|---|---|---|---|
| B-04 | Walk-in issue at the desk | **High** | ✅ Pass | Book issued. It is due back in 14 days. |
| B-06 | Issue when no copies are left is blocked | **High** | ✅ Pass | Not enough copies available. |
| B-07 | Return on time: no fine, copy back on shelf | **High** | ✅ Pass | Book returned on time and put back on the shelf. |
| B-09 | Returning the same loan twice is blocked | **High** | ✅ Pass | This book has already been returned. |

#### Fines (4/4 passed)

| ID | Test | Severity | Result | What the app showed / checked |
|---|---|---|---|---|
| B-05 | Walk-in issue to a patron with an unpaid fine is blocked | **High** | ✅ Pass | This patron has an unpaid fine. They must pay it before borrowing again. |
| B-08 | Late return creates a fine of $0.50 per day | **High** | ✅ Pass | Book returned late. A fine of $5.50 was added to the patron's account. |
| P-06 | Patron pays a fine | **High** | ✅ Pass | Pay the fine of $5.50? / Fine paid. Thank you! |
| P-07 | Paying a loan that has no fine shows a message | **Medium** | ✅ Pass | This loan has no unpaid fine. |

#### Inter-Library Loan (9/9 passed)

| ID | Test | Severity | Result | What the app showed / checked |
|---|---|---|---|---|
| B-10 | Send an inter-library loan request | **High** | ✅ Pass | Request sent to the other library. |
| B-11 | Requesting library cannot approve its own request | **High** | ✅ Pass | Only University Library can answer this request. |
| B-12 | Quantity that is not a number / zero is rejected | **Medium** | ✅ Pass | Quantity must be a whole number. / Quantity must be at least 1. |
| B-19 | Lending library approves: copies move to the borrowing library | **Critical** | ✅ Pass | Approved. The books were moved to City Public Library. |
| B-23 | Only the borrowing library can return the books | **High** | ✅ Pass | Only City Public Library (the borrowing library) can return these books. |
| B-20 | Lending more than available is blocked and rolled back | **Critical** | ✅ Pass | Not enough copies available. |
| B-21 | Lending library rejects a request | **High** | ✅ Pass | Request rejected. |
| B-24 | Return to Lender: copies go back to the lending library | **Critical** | ✅ Pass | Books returned to University Library. |
| B-25 | Returning the same loan twice is blocked | **High** | ✅ Pass | This request is 'Returned'. This action only works when it is 'Approved'. |

#### Librarian (1/1 passed)

| ID | Test | Severity | Result | What the app showed / checked |
|---|---|---|---|---|
| B-18 | Home cards show correct counts | **Medium** | ✅ Pass | holds=0, on loan=3, overdue=0 |

#### Patron (3/3 passed)

| ID | Test | Severity | Result | What the app showed / checked |
|---|---|---|---|---|
| P-01 | Search filters the book list | **Medium** | ✅ Pass | 1 result: The Hobbit |
| P-02 | Place Hold without choosing a book shows a message | **Medium** | ✅ Pass | Please select a row in the table first. |
| P-08 | Home cards show correct counts | **Medium** | ✅ Pass | books=2, fines=$0.00 |

#### Data integrity (3/3 passed)

| ID | Test | Severity | Result | What the app showed / checked |
|---|---|---|---|---|
| I-01 | No book quantity is negative after all tests | **Critical** | ✅ Pass | 0 negative rows |
| I-02 | Every issued hold has a matching loan | **Critical** | ✅ Pass | 0 issued holds, all have loans |
| I-15 | Database date matches the app's date (fines are counted correctly) | **Medium** | ✅ Pass | both 2026-12-03 |

#### Error handling (4/4 passed)

| ID | Test | Severity | Result | What the app showed / checked |
|---|---|---|---|---|
| I-03 | Lost database connection shows 'Is MySQL running?' | **High** | ✅ Pass | Cannot connect to the database.  Is MySQL running? (docker compose up -d) |
| I-13 | A value that is too long shows a clear message | **Medium** | ✅ Pass | One of the values is too long. Please make it shorter. |
| I-14 | Other database errors do not show the misleading MySQL hint | **Low** | ✅ Pass | Database error: Unknown column |
| I-04 | Unexpected error shows a message instead of crashing | **High** | ✅ Pass | Unexpected error: java.lang.NullPointerException: boom |

#### UI sweep (8/8 passed)

| ID | Test | Severity | Result | What the app showed / checked |
|---|---|---|---|---|
| I-05 | Every page opens without errors as admin | **Critical** | ✅ Pass | 5 pages: Home, Networks, Enterprises, Users, Reports |
| I-06 | Every page opens without errors as libadmin | **Critical** | ✅ Pass | 5 pages: Home, Books, Librarians & Patrons, Purchase Orders, Reports |
| I-07 | Every page opens without errors as uniadmin | **Critical** | ✅ Pass | 5 pages: Home, Books, Librarians & Patrons, Purchase Orders, Reports |
| I-08 | Every page opens without errors as distadmin | **Critical** | ✅ Pass | 5 pages: Home, Inventory, Purchase Orders, Damaged Returns, Reports |
| I-09 | Every page opens without errors as librarian | **Critical** | ✅ Pass | 6 pages: Home, Holds, Loans, Inter-Library Loans, Purchase Orders, Damaged Books |
| I-10 | Every page opens without errors as unilibrarian | **Critical** | ✅ Pass | 6 pages: Home, Holds, Loans, Inter-Library Loans, Purchase Orders, Damaged Books |
| I-11 | Every page opens without errors as patron | **Critical** | ✅ Pass | 4 pages: Home, Search Books, My Holds, My Loans |
| I-12 | Every page opens without errors as patron2 | **Critical** | ✅ Pass | 4 pages: Home, Search Books, My Holds, My Loans |


## 5. Issues found in run 1 – all fixed

| # | Issue | Severity | Fix | Proven by |
|---|---|---|---|---|
| OI-1 | Passwords were stored as plain text and shown in the admin's password box | **Medium** | Passwords are stored as SHA-256 hashes; password boxes are masked and empty when editing (empty = keep the current password, at least 4 characters for a new one) | C-12, C-20, C-21, C-22, C-23, A-01…A-06 |
| OI-2 | An inter-library loan moved the books for good; no return step | **Medium** | New **Return to Lender** button: *Approved → Returned*, copies go back to the lending library; only the borrowing library can do it | B-23, B-24, B-25 |
| OI-3 | Any unusual database error showed the misleading "Is MySQL running?" | **Low** | Messages by cause: connection lost → "Cannot connect… Is MySQL running?"; text too long → "One of the values is too long"; anything else → "Database error: …" | I-03, I-13, I-14 |
| OI-4 | A patron could place the same hold twice | **Low** | Second *Pending* hold for the same book is blocked. Holds on books with 0 copies stay allowed on purpose (waiting for a book is what a hold is for) | P-09 |
| OI-5 | A hold stayed *Issued* after its book was returned | **Low** | Returning the book sets its hold to *Returned* | B-22, P-05 |
| OI-6 | The distributor's reject reason replaced the librarian's note | **Low** | Reason is added after the note: *note* \| Rejected: *reason* | D-07, R-02 |
| OI-7 | MySQL used UTC while the app used local time, so "days late" could be off by one | **Low** | MySQL container runs on the same time zone as the app (`TZ` in `docker-compose.yml`), UTC conversion removed from the connection | I-15 |

**Migration of the existing database:** before the fixes the database was backed up; then the password column was changed to `CHAR(64)`, existing passwords were hashed (every user keeps the same password), and stored request times were moved from UTC to local time. All loans, fines and requests were kept.

**Environment notes (not app bugs):** Docker Desktop must be running before the app starts; `ant clean` was sometimes blocked because OneDrive was syncing the `build/` folder (a normal build works).

## 6. Course requirements checklist

| Requirement | Status |
|---|---|
| Java Swing application, NetBeans Ant project | ✅ Done |
| MySQL through JDBC, database in Docker | ✅ Done (port 3307) |
| At least 2 enterprises | ✅ 3 (City Public Library, University Library, BookHub Distributor) |
| 2 normal + 2 admin roles | ✅ 2 normal (Librarian, Patron) + 3 admin |
| At least 4 work requests, 2 between enterprises | ✅ 4 (Hold, Inter-Library Loan, Purchase Order, Damaged Return), 3 between enterprises |
| CRUD on the database | ✅ Networks, enterprises, users, books, inventory, loans, requests |
| Data visualisation | ✅ Bar charts + Home dashboard cards |
| No errors / no crashes | ✅ 165/165 checks, every page opened for every user |
| App screenshots in the repo | ✅ `screenshots/app` (32 images) |
| MySQL Workbench CRUD screenshots in the repo | ⏳ **To do** – `screenshots/db` is empty |
| Class diagram and use case diagram | ⏳ **To do** |
| GitHub: several commits on several branches | ⏳ **To do** – 2 commits on `main` only, and `build/` is committed |
