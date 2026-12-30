CREATE DATABASE IF NOT EXISTS library13 CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE library13;

CREATE TABLE books (
  book_id BIGINT AUTO_INCREMENT PRIMARY KEY,
  isbn VARCHAR(17) NOT NULL UNIQUE,
  title VARCHAR(200) NOT NULL,
  author_name VARCHAR(160) NOT NULL,
  publisher VARCHAR(150),
  category VARCHAR(80),
  publication_year INT
) ENGINE=InnoDB;

CREATE TABLE members (
  member_id BIGINT AUTO_INCREMENT PRIMARY KEY,
  membership_number VARCHAR(40) NOT NULL UNIQUE,
  full_name VARCHAR(120) NOT NULL,
  email VARCHAR(180) NOT NULL UNIQUE,
  phone VARCHAR(20),
  join_date DATE NOT NULL,
  member_status VARCHAR(16) NOT NULL CHECK (member_status IN ('ACTIVE','INACTIVE'))
) ENGINE=InnoDB;

CREATE TABLE book_copies (
  copy_id BIGINT AUTO_INCREMENT PRIMARY KEY,
  book_id BIGINT NOT NULL,
  CONSTRAINT fk_book_copies_book_id FOREIGN KEY (book_id) REFERENCES books(book_id) ON DELETE RESTRICT,
  accession_number VARCHAR(40) NOT NULL UNIQUE,
  shelf_location VARCHAR(80),
  copy_status VARCHAR(16) NOT NULL CHECK (copy_status IN ('AVAILABLE','ISSUED','MAINTENANCE')),
  condition_notes VARCHAR(500)
) ENGINE=InnoDB;

CREATE TABLE loans (
  loan_id BIGINT AUTO_INCREMENT PRIMARY KEY,
  loan_number VARCHAR(48) NOT NULL UNIQUE,
  copy_id BIGINT NOT NULL,
  CONSTRAINT fk_loans_copy_id FOREIGN KEY (copy_id) REFERENCES book_copies(copy_id) ON DELETE RESTRICT,
  member_id BIGINT NOT NULL,
  CONSTRAINT fk_loans_member_id FOREIGN KEY (member_id) REFERENCES members(member_id) ON DELETE RESTRICT,
  issue_date DATE NOT NULL,
  due_date DATE NOT NULL,
  return_date DATE,
  loan_status VARCHAR(16) NOT NULL CHECK (loan_status IN ('ACTIVE','RETURNED','OVERDUE')),
  CHECK (due_date >= issue_date),
  CHECK ((return_date IS NULL AND loan_status <> 'RETURNED') OR (return_date IS NOT NULL AND return_date >= issue_date AND loan_status = 'RETURNED')),
  INDEX open_loans (return_date,due_date)
) ENGINE=InnoDB;

CREATE TABLE reservations (
  reservation_id BIGINT AUTO_INCREMENT PRIMARY KEY,
  book_id BIGINT NOT NULL,
  CONSTRAINT fk_reservations_book_id FOREIGN KEY (book_id) REFERENCES books(book_id) ON DELETE RESTRICT,
  member_id BIGINT NOT NULL,
  CONSTRAINT fk_reservations_member_id FOREIGN KEY (member_id) REFERENCES members(member_id) ON DELETE RESTRICT,
  reservation_date DATE NOT NULL,
  expiry_date DATE NOT NULL,
  reservation_status VARCHAR(16) NOT NULL CHECK (reservation_status IN ('ACTIVE','FULFILLED','CANCELLED','EXPIRED')),
  CHECK (expiry_date >= reservation_date),
  INDEX waiting (book_id,reservation_status,reservation_date,reservation_id)
) ENGINE=InnoDB;

