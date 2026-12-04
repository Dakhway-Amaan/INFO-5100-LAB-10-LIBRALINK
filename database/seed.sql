-- LibraLink demo data
USE libralink;

INSERT INTO network (id, name, city) VALUES
 (1, 'Boston', 'Boston, MA');

INSERT INTO enterprise (id, name, type, network_id) VALUES
 (1, 'City Public Library', 'Library',     1),
 (2, 'University Library',  'Library',     1),
 (3, 'BookHub Distributor', 'Distributor', 1);

-- Passwords are stored as SHA-256 hashes (admin / admin, everyone else / 1234)
INSERT INTO user_account (id, username, password, full_name, role, enterprise_id) VALUES
 (1, 'admin',        SHA2('admin', 256), 'Sam System',  'System Admin',      NULL),
 (2, 'libadmin',     SHA2('1234', 256),  'Lena Lopez',  'Library Admin',     1),
 (3, 'uniadmin',     SHA2('1234', 256),  'Umar Khan',   'Library Admin',     2),
 (4, 'distadmin',    SHA2('1234', 256),  'Dana Brooks', 'Distributor Admin', 3),
 (5, 'librarian',    SHA2('1234', 256),  'Liam Carter', 'Librarian',         1),
 (6, 'unilibrarian', SHA2('1234', 256),  'Uma Patel',   'Librarian',         2),
 (7, 'patron',       SHA2('1234', 256),  'Priya Nair',  'Patron',            1),
 (8, 'patron2',      SHA2('1234', 256),  'Peter Smith', 'Patron',            1);

INSERT INTO book (id, isbn, title, author, price, quantity, enterprise_id) VALUES
 -- City Public Library
 (1,  '978-0061120084', 'To Kill a Mockingbird',      'Harper Lee',          14.99, 4, 1),
 (2,  '978-0451524935', '1984',                       'George Orwell',       12.50, 3, 1),
 (3,  '978-0743273565', 'The Great Gatsby',           'F. Scott Fitzgerald', 10.99, 3, 1),
 (4,  '978-0132350884', 'Clean Code',                 'Robert C. Martin',    39.99, 1, 1),
 (5,  '978-0547928227', 'The Hobbit',                 'J.R.R. Tolkien',      13.99, 4, 1),
 -- University Library
 (6,  '978-0262033848', 'Introduction to Algorithms', 'Thomas H. Cormen',    89.99, 6, 2),
 (7,  '978-0201633610', 'Design Patterns',            'Erich Gamma',         54.99, 2, 2),
 (8,  '978-0132350884', 'Clean Code',                 'Robert C. Martin',    39.99, 3, 2),
 -- BookHub Distributor warehouse
 (9,  '978-0061120084', 'To Kill a Mockingbird',      'Harper Lee',          10.49, 50, 3),
 (10, '978-0451524935', '1984',                       'George Orwell',        8.75, 40, 3),
 (11, '978-0743273565', 'The Great Gatsby',           'F. Scott Fitzgerald',  7.69, 35, 3),
 (12, '978-0262033848', 'Introduction to Algorithms', 'Thomas H. Cormen',    62.99, 20, 3),
 (13, '978-0132350884', 'Clean Code',                 'Robert C. Martin',    27.99, 25, 3),
 (14, '978-0201633610', 'Design Patterns',            'Erich Gamma',         38.49, 15, 3),
 (15, '978-0141439518', 'Pride and Prejudice',        'Jane Austen',          6.99, 30, 3),
 (16, '978-0547928227', 'The Hobbit',                 'J.R.R. Tolkien',       9.79, 45, 3);

-- Loans (dates are relative to today so the charts always look current)
INSERT INTO loan (book_id, patron_id, issue_date, due_date, return_date) VALUES
 (1, 7, CURDATE() - INTERVAL 150 DAY, CURDATE() - INTERVAL 136 DAY, CURDATE() - INTERVAL 140 DAY),
 (2, 7, CURDATE() - INTERVAL 120 DAY, CURDATE() - INTERVAL 106 DAY, CURDATE() - INTERVAL 110 DAY),
 (1, 8, CURDATE() - INTERVAL 95 DAY,  CURDATE() - INTERVAL 81 DAY,  CURDATE() - INTERVAL 85 DAY),
 (5, 7, CURDATE() - INTERVAL 70 DAY,  CURDATE() - INTERVAL 56 DAY,  CURDATE() - INTERVAL 60 DAY),
 (2, 8, CURDATE() - INTERVAL 50 DAY,  CURDATE() - INTERVAL 36 DAY,  CURDATE() - INTERVAL 30 DAY),
 (1, 8, CURDATE() - INTERVAL 40 DAY,  CURDATE() - INTERVAL 26 DAY,  CURDATE() - INTERVAL 33 DAY),
 (1, 7, CURDATE() - INTERVAL 5 DAY,   CURDATE() + INTERVAL 9 DAY,   NULL),
 (2, 8, CURDATE() - INTERVAL 10 DAY,  CURDATE() + INTERVAL 4 DAY,   NULL),
 (4, 7, CURDATE() - INTERVAL 25 DAY,  CURDATE() - INTERVAL 11 DAY,  NULL);

-- Loan 5 came back 6 days late: $3.00 fine, not paid yet
UPDATE loan SET fine_amount = 3.00 WHERE id = 5;

-- One open request of each kind, ready for the demo
INSERT INTO work_request (type, status, sender_id, from_enterprise_id, to_enterprise_id, book_id, quantity, message) VALUES
 ('Hold',               'Pending',          7, 1, 1, 3,  1, 'Will pick up on Saturday'),
 ('Inter-Library Loan', 'Requested',        5, 1, 2, 7,  1, 'Patron needs it for a course'),
 ('Purchase Order',     'Pending Approval', 5, 1, 3, 12, 3, 'High demand from students');
