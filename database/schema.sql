-- LibraLink database (runs automatically the first time Docker starts MySQL)
CREATE DATABASE IF NOT EXISTS libralink;
USE libralink;

-- A city network, e.g. Boston
CREATE TABLE network (
    id    INT AUTO_INCREMENT PRIMARY KEY,
    name  VARCHAR(100) NOT NULL UNIQUE,
    city  VARCHAR(100) NOT NULL
);

-- Libraries and distributors
CREATE TABLE enterprise (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    type        VARCHAR(20)  NOT NULL,          -- 'Library' or 'Distributor'
    network_id  INT NOT NULL,
    FOREIGN KEY (network_id) REFERENCES network(id)
);

-- Everyone who can log in
CREATE TABLE user_account (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    username       VARCHAR(50)  NOT NULL UNIQUE,
    password       CHAR(64)     NOT NULL,       -- SHA-256 hash, never the plain password
    full_name      VARCHAR(100) NOT NULL,
    role           VARCHAR(30)  NOT NULL,       -- System Admin, Library Admin, Distributor Admin, Librarian, Patron
    enterprise_id  INT NULL,                    -- NULL only for the System Admin
    FOREIGN KEY (enterprise_id) REFERENCES enterprise(id)
);

-- Books owned by a library or stocked by a distributor.
-- quantity = copies currently on the shelf / in the warehouse
CREATE TABLE book (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    isbn           VARCHAR(20)  NOT NULL,
    title          VARCHAR(200) NOT NULL,
    author         VARCHAR(100) NOT NULL,
    price          DECIMAL(8,2) NOT NULL DEFAULT 0,
    quantity       INT NOT NULL DEFAULT 0,
    enterprise_id  INT NOT NULL,
    UNIQUE KEY uq_isbn_enterprise (isbn, enterprise_id),
    FOREIGN KEY (enterprise_id) REFERENCES enterprise(id)
);

-- A book lent to a patron
CREATE TABLE loan (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    book_id      INT  NOT NULL,
    patron_id    INT  NOT NULL,
    issue_date   DATE NOT NULL,
    due_date     DATE NOT NULL,
    return_date  DATE NULL,
    fine_amount  DECIMAL(8,2) NOT NULL DEFAULT 0,   -- $0.50 per day late, set when the book is returned
    fine_paid    BOOLEAN NOT NULL DEFAULT FALSE,
    FOREIGN KEY (book_id)   REFERENCES book(id),
    FOREIGN KEY (patron_id) REFERENCES user_account(id)
);

-- Work requests between people and enterprises
CREATE TABLE work_request (
    id                  INT AUTO_INCREMENT PRIMARY KEY,
    type                VARCHAR(30) NOT NULL,   -- Hold, Inter-Library Loan, Purchase Order, Damaged Return
    status              VARCHAR(30) NOT NULL,
    sender_id           INT NOT NULL,
    from_enterprise_id  INT NOT NULL,
    to_enterprise_id    INT NOT NULL,
    book_id             INT NOT NULL,
    quantity            INT NOT NULL DEFAULT 1,
    message             VARCHAR(255),
    request_date        DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (sender_id)          REFERENCES user_account(id),
    FOREIGN KEY (from_enterprise_id) REFERENCES enterprise(id),
    FOREIGN KEY (to_enterprise_id)   REFERENCES enterprise(id),
    FOREIGN KEY (book_id)            REFERENCES book(id)
);
