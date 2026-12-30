package library;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name="loans")
public class Loan {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    public Long loanId;

    @Column(name="loan_number", length=48, nullable=false, unique=true)
    public String loanNumber;

    @Column(name="copy_id", nullable=false)
    public Long copyId;

    @Column(name="member_id", nullable=false)
    public Long memberId;

    @Column(name="issue_date", nullable=false)
    public LocalDate issueDate;

    @Column(name="due_date", nullable=false)
    public LocalDate dueDate;

    @Column(name="return_date")
    public LocalDate returnDate;

    @Column(name="loan_status", length=16, nullable=false)
    public String loanStatus;
}
