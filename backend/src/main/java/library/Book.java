package library;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name="books")
public class Book {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    public Long bookId;

    @Column(name="isbn", length=17, nullable=false, unique=true)
    public String isbn;

    @Column(name="title", length=200, nullable=false)
    public String title;

    @Column(name="author_name", length=160, nullable=false)
    public String authorName;

    @Column(name="publisher", length=150)
    public String publisher;

    @Column(name="category", length=80)
    public String category;

    @Column(name="publication_year")
    public Integer publicationYear;
}
