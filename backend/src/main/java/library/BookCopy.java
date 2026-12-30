package library;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name="book_copies")
public class BookCopy {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    public Long copyId;

    @Column(name="book_id", nullable=false)
    public Long bookId;

    @Column(name="accession_number", length=40, nullable=false, unique=true)
    public String accessionNumber;

    @Column(name="shelf_location", length=80)
    public String shelfLocation;

    @Column(name="copy_status", length=16, nullable=false)
    public String copyStatus;

    @Column(name="condition_notes", length=500)
    public String conditionNotes;
}
