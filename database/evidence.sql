USE library13;
SHOW TABLES;
SELECT table_name, engine FROM information_schema.tables WHERE table_schema = DATABASE();
SELECT table_name, column_name, referenced_table_name, referenced_column_name
FROM information_schema.key_column_usage
WHERE table_schema = DATABASE() AND referenced_table_name IS NOT NULL
ORDER BY table_name, column_name;
SELECT b.title, c.accession_number, c.copy_status, m.membership_number,
       l.loan_number, l.due_date, l.return_date, l.loan_status
FROM book_copies c
JOIN books b ON b.book_id=c.book_id
LEFT JOIN loans l ON l.copy_id=c.copy_id
LEFT JOIN members m ON m.member_id=l.member_id
ORDER BY c.copy_id,l.loan_id;
SELECT r.reservation_id, b.title, m.membership_number, r.reservation_status, r.expiry_date
FROM reservations r
JOIN books b ON b.book_id=r.book_id
JOIN members m ON m.member_id=r.member_id
ORDER BY r.reservation_date,r.reservation_id;
SELECT copy_id, COUNT(*) AS open_loans FROM loans WHERE return_date IS NULL
GROUP BY copy_id HAVING COUNT(*)>1;
