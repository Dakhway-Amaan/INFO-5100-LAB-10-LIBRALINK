-- =============================================================
-- LibraLink demo data
-- One network (Boston), one library and one distributor.
-- Dates are relative to today, so loans, due dates and charts always look current.
-- Every account's password is 1234 (stored as a SHA-256 hash).
-- =============================================================
USE libralink;

INSERT INTO network (id, name, city) VALUES
 (1, 'Boston', 'Boston, MA');

INSERT INTO enterprise (id, name, type, network_id) VALUES
 (1, 'City Public Library', 'Library',     1),
 (3, 'BookHub Distributor', 'Distributor', 1);

-- ---------------------------------------------------------- people
INSERT INTO user_account (id, username, password, full_name, role, enterprise_id) VALUES
 -- staff
 (2,  'libadmin',   SHA2('1234', 256), 'Lena Lopez',     'Library Admin',     1),
 (4,  'distadmin',  SHA2('1234', 256), 'Dana Brooks',    'Distributor Admin', 3),
 (5,  'librarian',  SHA2('1234', 256), 'Liam Carter',    'Librarian',         1),
 (9,  'mthompson',  SHA2('1234', 256), 'Maya Thompson',  'Librarian',         1),
 -- patrons
 (7,  'patron',     SHA2('1234', 256), 'Priya Nair',     'Patron',            1),
 (8,  'patron2',    SHA2('1234', 256), 'Peter Smith',    'Patron',            1),
 (10, 'jlee',       SHA2('1234', 256), 'Jordan Lee',     'Patron',            1),
 (11, 'arahman',    SHA2('1234', 256), 'Aisha Rahman',   'Patron',            1),
 (12, 'cmendes',    SHA2('1234', 256), 'Carlos Mendes',  'Patron',            1),
 (13, 'echen',      SHA2('1234', 256), 'Emily Chen',     'Patron',            1),
 (14, 'mjohnson',   SHA2('1234', 256), 'Marcus Johnson', 'Patron',            1),
 (15, 'srossi',     SHA2('1234', 256), 'Sofia Rossi',    'Patron',            1),
 (16, 'dkim',       SHA2('1234', 256), 'Daniel Kim',     'Patron',            1),
 (17, 'goneill',    SHA2('1234', 256), 'Grace O''Neill', 'Patron',            1),
 (18, 'nwilliams',  SHA2('1234', 256), 'Noah Williams',  'Patron',            1),
 (19, 'fali',       SHA2('1234', 256), 'Fatima Ali',     'Patron',            1);

-- ---------------------------------------------------------- books
-- quantity = copies on the shelf right now (copies out on loan are not counted)
INSERT INTO book (id, isbn, title, author, price, quantity, enterprise_id) VALUES
 -- City Public Library
 (1,  '978-0061120084', 'To Kill a Mockingbird',                 'Harper Lee',          14.99, 4, 1),
 (2,  '978-0451524935', '1984',                                  'George Orwell',       12.50, 3, 1),
 (3,  '978-0743273565', 'The Great Gatsby',                      'F. Scott Fitzgerald', 10.99, 3, 1),
 (4,  '978-0132350884', 'Clean Code',                            'Robert C. Martin',    39.99, 1, 1),
 (5,  '978-0547928227', 'The Hobbit',                            'J.R.R. Tolkien',      13.99, 4, 1),
 (17, '978-0735219090', 'Where the Crawdads Sing',               'Delia Owens',         18.00, 4, 1),
 (18, '978-0525559474', 'The Midnight Library',                  'Matt Haig',           26.00, 3, 1),
 (19, '978-0735211292', 'Atomic Habits',                         'James Clear',         27.00, 3, 1),
 (20, '978-0062316097', 'Sapiens',                               'Yuval Noah Harari',   24.99, 2, 1),
 (21, '978-0399590504', 'Educated',                              'Tara Westover',       18.00, 3, 1),
 (22, '978-0062315007', 'The Alchemist',                         'Paulo Coelho',        16.99, 4, 1),
 (23, '978-1524763138', 'Becoming',                              'Michelle Obama',      32.50, 1, 1),
 (24, '978-0441172719', 'Dune',                                  'Frank Herbert',       18.99, 3, 1),
 (25, '978-0439023481', 'The Hunger Games',                      'Suzanne Collins',     12.99, 4, 1),
 (26, '978-0590353427', 'Harry Potter and the Sorcerer''s Stone', 'J.K. Rowling',        10.99, 5, 1),
 (27, '978-0316769488', 'The Catcher in the Rye',                'J.D. Salinger',        9.99, 1, 1),
 (28, '978-0374533557', 'Thinking, Fast and Slow',               'Daniel Kahneman',     20.00, 2, 1),
 (29, '978-0375842207', 'The Book Thief',                        'Markus Zusak',        14.99, 3, 1),
 (30, '978-0593135204', 'Project Hail Mary',                     'Andy Weir',           28.99, 3, 1),
 (31, '978-0147514011', 'Little Women',                          'Louisa May Alcott',    8.99, 2, 1),
 (32, '978-1594631931', 'The Kite Runner',                       'Khaled Hosseini',     17.00, 3, 1),
 -- BookHub Distributor warehouse (wholesale prices)
 (9,  '978-0061120084', 'To Kill a Mockingbird',                 'Harper Lee',          10.49, 50, 3),
 (10, '978-0451524935', '1984',                                  'George Orwell',        8.75, 40, 3),
 (11, '978-0743273565', 'The Great Gatsby',                      'F. Scott Fitzgerald',  7.69, 35, 3),
 (12, '978-0262033848', 'Introduction to Algorithms',            'Thomas H. Cormen',    62.99, 20, 3),
 (13, '978-0132350884', 'Clean Code',                            'Robert C. Martin',    27.99, 25, 3),
 (14, '978-0201633610', 'Design Patterns',                       'Erich Gamma',         38.49, 15, 3),
 (15, '978-0141439518', 'Pride and Prejudice',                   'Jane Austen',          6.99, 30, 3),
 (16, '978-0547928227', 'The Hobbit',                            'J.R.R. Tolkien',       9.79, 45, 3),
 (33, '978-0735219090', 'Where the Crawdads Sing',               'Delia Owens',         11.70, 60, 3),
 (34, '978-0525559474', 'The Midnight Library',                  'Matt Haig',           16.90, 35, 3),
 (35, '978-0735211292', 'Atomic Habits',                         'James Clear',         17.55, 80, 3),
 (36, '978-0062316097', 'Sapiens',                               'Yuval Noah Harari',   16.25, 40, 3),
 (37, '978-0399590504', 'Educated',                              'Tara Westover',       11.70, 30, 3),
 (38, '978-0062315007', 'The Alchemist',                         'Paulo Coelho',        11.05, 55, 3),
 (39, '978-1524763138', 'Becoming',                              'Michelle Obama',      21.10, 25, 3),
 (40, '978-0441172719', 'Dune',                                  'Frank Herbert',       12.35, 45, 3),
 (41, '978-0439023481', 'The Hunger Games',                      'Suzanne Collins',      8.45, 70, 3),
 (42, '978-0590353427', 'Harry Potter and the Sorcerer''s Stone', 'J.K. Rowling',         7.15, 90, 3),
 (43, '978-0316769488', 'The Catcher in the Rye',                'J.D. Salinger',        6.50, 40, 3),
 (44, '978-0374533557', 'Thinking, Fast and Slow',               'Daniel Kahneman',     13.00, 20, 3),
 (45, '978-0375842207', 'The Book Thief',                        'Markus Zusak',         9.75, 30, 3),
 (46, '978-0593135204', 'Project Hail Mary',                     'Andy Weir',           18.85, 50, 3),
 (47, '978-0147514011', 'Little Women',                          'Louisa May Alcott',    5.85, 25, 3),
 (48, '978-1594631931', 'The Kite Runner',                       'Khaled Hosseini',     11.05, 35, 3);

-- ---------------------------------------------------------- loans
-- (book, patron, issued, due = issued + 14 days, returned, fine, fine paid)
INSERT INTO loan (id, book_id, patron_id, issue_date, due_date, return_date, fine_amount, fine_paid) VALUES
 -- Priya Nair (patron) and Peter Smith (patron2)
 (1,  1,  7,  CURDATE() - INTERVAL 150 DAY, CURDATE() - INTERVAL 136 DAY, CURDATE() - INTERVAL 140 DAY, 0,    0),
 (2,  2,  7,  CURDATE() - INTERVAL 120 DAY, CURDATE() - INTERVAL 106 DAY, CURDATE() - INTERVAL 110 DAY, 0,    0),
 (3,  1,  8,  CURDATE() - INTERVAL 95 DAY,  CURDATE() - INTERVAL 81 DAY,  CURDATE() - INTERVAL 85 DAY,  0,    0),
 (4,  5,  7,  CURDATE() - INTERVAL 70 DAY,  CURDATE() - INTERVAL 56 DAY,  CURDATE() - INTERVAL 60 DAY,  0,    0),
 (5,  2,  8,  CURDATE() - INTERVAL 50 DAY,  CURDATE() - INTERVAL 36 DAY,  CURDATE() - INTERVAL 30 DAY,  3.00, 0),
 (6,  1,  8,  CURDATE() - INTERVAL 40 DAY,  CURDATE() - INTERVAL 26 DAY,  CURDATE() - INTERVAL 33 DAY,  0,    0),
 (7,  1,  7,  CURDATE() - INTERVAL 5 DAY,   CURDATE() + INTERVAL 9 DAY,   NULL,                          0,    0),
 (8,  2,  8,  CURDATE() - INTERVAL 10 DAY,  CURDATE() + INTERVAL 4 DAY,   NULL,                          0,    0),
 (9,  4,  7,  CURDATE() - INTERVAL 25 DAY,  CURDATE() - INTERVAL 11 DAY,  NULL,                          0,    0),
 -- other patrons: six months of history
 (10, 17, 10, CURDATE() - INTERVAL 170 DAY, CURDATE() - INTERVAL 156 DAY, CURDATE() - INTERVAL 158 DAY, 0,    0),
 (11, 19, 11, CURDATE() - INTERVAL 165 DAY, CURDATE() - INTERVAL 151 DAY, CURDATE() - INTERVAL 150 DAY, 0.50, 1),
 (12, 24, 12, CURDATE() - INTERVAL 160 DAY, CURDATE() - INTERVAL 146 DAY, CURDATE() - INTERVAL 146 DAY, 0,    0),
 (13, 18, 13, CURDATE() - INTERVAL 150 DAY, CURDATE() - INTERVAL 136 DAY, CURDATE() - INTERVAL 138 DAY, 0,    0),
 (14, 22, 14, CURDATE() - INTERVAL 142 DAY, CURDATE() - INTERVAL 128 DAY, CURDATE() - INTERVAL 120 DAY, 4.00, 1),
 (15, 25, 15, CURDATE() - INTERVAL 135 DAY, CURDATE() - INTERVAL 121 DAY, CURDATE() - INTERVAL 125 DAY, 0,    0),
 (16, 17, 16, CURDATE() - INTERVAL 128 DAY, CURDATE() - INTERVAL 114 DAY, CURDATE() - INTERVAL 116 DAY, 0,    0),
 (17, 20, 17, CURDATE() - INTERVAL 120 DAY, CURDATE() - INTERVAL 106 DAY, CURDATE() - INTERVAL 108 DAY, 0,    0),
 (18, 26, 18, CURDATE() - INTERVAL 112 DAY, CURDATE() - INTERVAL 98 DAY,  CURDATE() - INTERVAL 100 DAY, 0,    0),
 (19, 21, 19, CURDATE() - INTERVAL 105 DAY, CURDATE() - INTERVAL 91 DAY,  CURDATE() - INTERVAL 93 DAY,  0,    0),
 (20, 19, 10, CURDATE() - INTERVAL 98 DAY,  CURDATE() - INTERVAL 84 DAY,  CURDATE() - INTERVAL 85 DAY,  0,    0),
 (21, 23, 11, CURDATE() - INTERVAL 90 DAY,  CURDATE() - INTERVAL 76 DAY,  CURDATE() - INTERVAL 70 DAY,  3.00, 0),
 (22, 24, 12, CURDATE() - INTERVAL 84 DAY,  CURDATE() - INTERVAL 70 DAY,  CURDATE() - INTERVAL 72 DAY,  0,    0),
 (23, 17, 13, CURDATE() - INTERVAL 77 DAY,  CURDATE() - INTERVAL 63 DAY,  CURDATE() - INTERVAL 64 DAY,  0,    0),
 (24, 30, 14, CURDATE() - INTERVAL 70 DAY,  CURDATE() - INTERVAL 56 DAY,  CURDATE() - INTERVAL 58 DAY,  0,    0),
 (25, 28, 15, CURDATE() - INTERVAL 63 DAY,  CURDATE() - INTERVAL 49 DAY,  CURDATE() - INTERVAL 50 DAY,  0,    0),
 (26, 3,  16, CURDATE() - INTERVAL 56 DAY,  CURDATE() - INTERVAL 42 DAY,  CURDATE() - INTERVAL 44 DAY,  0,    0),
 (27, 19, 17, CURDATE() - INTERVAL 49 DAY,  CURDATE() - INTERVAL 35 DAY,  CURDATE() - INTERVAL 30 DAY,  2.50, 1),
 (28, 27, 18, CURDATE() - INTERVAL 42 DAY,  CURDATE() - INTERVAL 28 DAY,  CURDATE() - INTERVAL 29 DAY,  0,    0),
 (29, 31, 19, CURDATE() - INTERVAL 36 DAY,  CURDATE() - INTERVAL 22 DAY,  CURDATE() - INTERVAL 24 DAY,  0,    0),
 (30, 17, 10, CURDATE() - INTERVAL 30 DAY,  CURDATE() - INTERVAL 16 DAY,  CURDATE() - INTERVAL 18 DAY,  0,    0),
 (31, 22, 11, CURDATE() - INTERVAL 26 DAY,  CURDATE() - INTERVAL 12 DAY,  CURDATE() - INTERVAL 15 DAY,  0,    0),
 (32, 24, 13, CURDATE() - INTERVAL 21 DAY,  CURDATE() - INTERVAL 7 DAY,   CURDATE() - INTERVAL 9 DAY,   0,    0),
 (33, 29, 15, CURDATE() - INTERVAL 18 DAY,  CURDATE() - INTERVAL 4 DAY,   CURDATE() - INTERVAL 5 DAY,   0,    0),
 (34, 5,  16, CURDATE() - INTERVAL 14 DAY,  CURDATE(),                    CURDATE() - INTERVAL 2 DAY,   0,    0),
 -- still out (two of them overdue)
 (35, 17, 12, CURDATE() - INTERVAL 6 DAY,   CURDATE() + INTERVAL 8 DAY,   NULL,                          0,    0),
 (36, 19, 14, CURDATE() - INTERVAL 4 DAY,   CURDATE() + INTERVAL 10 DAY,  NULL,                          0,    0),
 (37, 24, 17, CURDATE() - INTERVAL 9 DAY,   CURDATE() + INTERVAL 5 DAY,   NULL,                          0,    0),
 (38, 26, 18, CURDATE() - INTERVAL 3 DAY,   CURDATE() + INTERVAL 11 DAY,  NULL,                          0,    0),
 (39, 20, 19, CURDATE() - INTERVAL 20 DAY,  CURDATE() - INTERVAL 6 DAY,   NULL,                          0,    0),
 (40, 23, 10, CURDATE() - INTERVAL 17 DAY,  CURDATE() - INTERVAL 3 DAY,   NULL,                          0,    0);

-- ---------------------------------------------------------- work requests
-- One of each kind and status, so every screen has something to show.
INSERT INTO work_request (id, type, status, sender_id, from_enterprise_id, to_enterprise_id, book_id, quantity, message, request_date) VALUES
 -- ready for the demo (waiting for someone to act)
 (1,  'Hold',           'Pending',                 7,  1, 1, 3,  1,  'Will pick up on Saturday',               NOW() - INTERVAL 1 DAY),
 (2,  'Stock Return',   'Requested',               2,  1, 3, 5,  1,  'Too many copies after the holiday rush', NOW() - INTERVAL 2 DAY),
 (3,  'Purchase Order', 'Pending Approval',        5,  1, 3, 12, 3,  'High demand from students',              NOW() - INTERVAL 1 DAY),
 (4,  'Hold',           'Pending',                 13, 1, 1, 26, 1,  'For my niece''s birthday',               NOW() - INTERVAL 3 HOUR),
 (9,  'Purchase Order', 'Approved',                9,  1, 3, 46, 2,  'Sci-fi shelf is running low',            NOW() - INTERVAL 4 DAY),
 (12, 'Damaged Return', 'Reported',                9,  1, 3, 25, 1,  'Water damage on the cover',              NOW() - INTERVAL 2 DAY),
 -- history
 (5,  'Hold',           'Issued',                  12, 1, 1, 17, 1,  'Book club pick',                         NOW() - INTERVAL 7 DAY),
 (6,  'Hold',           'Returned',                16, 1, 1, 5,  1,  NULL,                                     NOW() - INTERVAL 15 DAY),
 (7,  'Hold',           'Rejected',                15, 1, 1, 25, 1,  'Need it this week',                      NOW() - INTERVAL 20 DAY),
 (8,  'Purchase Order', 'Shipped',                 5,  1, 3, 33, 3,  'Popular with the book club',             NOW() - INTERVAL 40 DAY),
 (10, 'Purchase Order', 'Rejected by Distributor', 5,  1, 3, 14, 10, 'Course reserve | Rejected: Out of stock until January', NOW() - INTERVAL 25 DAY),
 (11, 'Purchase Order', 'Rejected',                9,  1, 3, 15, 5,  'Duplicate of an earlier order',          NOW() - INTERVAL 30 DAY),
 (13, 'Damaged Return', 'Replaced',                5,  1, 3, 22, 2,  'Torn pages',                             NOW() - INTERVAL 35 DAY),
 (14, 'Stock Return',   'Accepted',                2,  1, 3, 27, 2,  'Low demand this year',                   NOW() - INTERVAL 45 DAY),
 (15, 'Stock Return',   'Rejected',                2,  1, 3, 31, 1,  'Old edition',                            NOW() - INTERVAL 50 DAY);
