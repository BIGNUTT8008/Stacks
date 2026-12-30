package library;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    boolean existsByBookId(Long bookId);
    boolean existsByMemberId(Long memberId);
    boolean existsByMemberIdAndReservationStatusAndExpiryDateGreaterThanEqual(Long memberId,String status,java.time.LocalDate date);
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    java.util.List<Reservation> findByBookIdAndReservationStatusOrderByReservationDateAscReservationIdAsc(Long bookId, String status);
}
