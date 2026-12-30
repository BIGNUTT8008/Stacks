package library;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name="members")
public class Member {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    public Long memberId;

    @Column(name="membership_number", length=40, nullable=false, unique=true)
    public String membershipNumber;

    @Column(name="full_name", length=120, nullable=false)
    public String fullName;

    @Column(name="email", length=180, nullable=false, unique=true)
    public String email;

    @Column(name="phone", length=20)
    public String phone;

    @Column(name="join_date", nullable=false)
    public LocalDate joinDate;

    @Column(name="member_status", length=16, nullable=false)
    public String memberStatus;
}
