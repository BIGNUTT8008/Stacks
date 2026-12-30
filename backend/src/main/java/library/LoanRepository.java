package library;

import org.springframework.data.jpa.repository.JpaRepository;

public interface LoanRepository extends JpaRepository<Loan, Long> {
    boolean existsByCopyIdAndReturnDateIsNull(Long copyId);
    boolean existsByCopyId(Long copyId);
    boolean existsByMemberId(Long memberId);
    boolean existsByMemberIdAndReturnDateIsNull(Long memberId);
}
