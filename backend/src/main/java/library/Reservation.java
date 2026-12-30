package library;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name="reservations")
public class Reservation {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    public Long reservationId;

    @Column(name="book_id", nullable=false)
    public Long bookId;

    @Column(name="member_id", nullable=false)
    public Long memberId;

    @Column(name="reservation_date", nullable=false)
    public LocalDate reservationDate;

    @Column(name="expiry_date", nullable=false)
    public LocalDate expiryDate;

    @Column(name="reservation_status", length=16, nullable=false)
    public String reservationStatus;
}
