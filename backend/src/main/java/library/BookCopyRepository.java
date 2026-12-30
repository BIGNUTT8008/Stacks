package library;

import org.springframework.data.jpa.repository.JpaRepository;

public interface BookCopyRepository extends JpaRepository<BookCopy, Long> {
    boolean existsByBookIdAndCopyStatus(Long bookId, String status);
    boolean existsByBookId(Long bookId);
}
