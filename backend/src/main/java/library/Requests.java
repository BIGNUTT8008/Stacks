package library;

import java.time.LocalDate;
import jakarta.validation.constraints.*;

public final class Requests {
    private Requests() {}
    public record BookInput(
        @NotBlank @Size(max=17) @Pattern(regexp="[0-9]{9}[0-9X]|97[89][0-9]{10}", message="Use 10 or 13 ISBN digits without hyphens") String isbn,
        @NotBlank @Size(max=200) String title,
        @NotBlank @Size(max=160) String authorName,
        @Size(max=150) String publisher,
        @Size(max=80) String category,
        @Min(1) @Max(9999) Integer publicationYear) {}

    public record MemberInput(
        @NotBlank @Size(max=40) String membershipNumber,
        @NotBlank @Size(max=120) String fullName,
        @NotBlank @Size(max=180) @Email @Pattern(regexp="[^ @]+@[^ @]+[.][^ @]+", message="Enter a valid email") String email,
        @Size(max=20) @Pattern(regexp="[+]?[0-9]{7,15}", message="Use 7 to 15 digits with optional +") String phone,
        @NotNull @PastOrPresent LocalDate joinDate,
        @NotBlank @Size(max=16) @Pattern(regexp="ACTIVE|INACTIVE") String memberStatus) {}

    public record BookCopyInput(
        @NotNull @Positive Long bookId,
        @NotBlank @Size(max=40) String accessionNumber,
        @Size(max=80) String shelfLocation,
        @NotBlank @Size(max=16) @Pattern(regexp="AVAILABLE|ISSUED|MAINTENANCE") String copyStatus,
        @Size(max=500) String conditionNotes) {}

    public record LoanInput(
        @NotBlank @Size(max=48) String loanNumber,
        @NotNull @Positive Long copyId,
        @NotNull @Positive Long memberId,
        @NotNull @PastOrPresent LocalDate issueDate,
        @NotNull LocalDate dueDate) {}

    public record ReservationInput(
        @NotNull @Positive Long bookId,
        @NotNull @Positive Long memberId,
        @NotNull @PastOrPresent LocalDate reservationDate,
        @NotNull LocalDate expiryDate) {}

    public record Due(@NotNull LocalDate dueDate) {}
    public record Expiry(@NotNull LocalDate expiryDate) {}
    public record ReturnInput(@NotNull Boolean damaged) {}
    public record Fulfill(@NotNull @Positive Long copyId, @NotBlank @Size(max=48) String loanNumber,
                          @NotNull LocalDate dueDate) {}
}
