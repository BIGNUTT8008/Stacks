package library;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.List;
import static library.Requests.*;

@RestController
@RequestMapping("/api")
public class DeskController {
    private final LibraryService desk;
    private final OpenLibraryService openLibrary;
    public DeskController(LibraryService desk, OpenLibraryService openLibrary) {
        this.desk=desk;
        this.openLibrary=openLibrary;
    }

    @GetMapping("/dashboard")
    public LibraryService.Dashboard dashboard() { return desk.dashboard(); }

    @GetMapping("/books")
    public List<Book> books(@RequestParam(defaultValue="") String q) {
        return desk.books(q);
    }

    @GetMapping("/books/{id}")
    public Book book(@PathVariable Long id) { return desk.book(id); }

    @GetMapping("/books/lookup/{isbn}")
    public OpenLibraryService.BookLookup lookupBook(@PathVariable String isbn) {
        return openLibrary.lookupByIsbn(isbn);
    }

    @PostMapping("/books")
    @ResponseStatus(HttpStatus.CREATED)
    public Book addBook(@Valid @RequestBody BookInput body) {
        return desk.saveBook(null,body);
    }

    @PutMapping("/books/{id}")
    public Book updateBook(@PathVariable Long id,@Valid @RequestBody BookInput body) {
        return desk.saveBook(id,body);
    }

    @DeleteMapping("/books/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteBook(@PathVariable Long id) { desk.deleteBook(id); }

    @GetMapping("/members")
    public List<Member> members(@RequestParam(defaultValue="") String q,
        @RequestParam(required=false) String status) {
        return desk.members(q,status);
    }

    @GetMapping("/members/{id}")
    public Member member(@PathVariable Long id) { return desk.member(id); }

    @PostMapping("/members")
    @ResponseStatus(HttpStatus.CREATED)
    public Member addMember(@Valid @RequestBody MemberInput body) {
        return desk.saveMember(null,body);
    }

    @PutMapping("/members/{id}")
    public Member updateMember(@PathVariable Long id,@Valid @RequestBody MemberInput body) {
        return desk.saveMember(id,body);
    }

    @DeleteMapping("/members/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMember(@PathVariable Long id) { desk.deleteMember(id); }

    @GetMapping("/book-copies")
    public List<BookCopy> copies(@RequestParam(defaultValue="") String q,
        @RequestParam(required=false) String status,
        @RequestParam(required=false) Long bookId) {
        return desk.copies(q,status,bookId);
    }

    @GetMapping("/book-copies/{id}")
    public BookCopy copy(@PathVariable Long id) { return desk.copy(id); }

    @PostMapping("/book-copies")
    @ResponseStatus(HttpStatus.CREATED)
    public BookCopy addBookCopy(@Valid @RequestBody BookCopyInput body) {
        return desk.saveCopy(null,body);
    }

    @PutMapping("/book-copies/{id}")
    public BookCopy updateBookCopy(@PathVariable Long id,@Valid @RequestBody BookCopyInput body) {
        return desk.saveCopy(id,body);
    }

    @DeleteMapping("/book-copies/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteBookCopy(@PathVariable Long id) { desk.deleteCopy(id); }

    @GetMapping("/loans")
    public List<Loan> loans(@RequestParam(defaultValue="") String q,
        @RequestParam(required=false) String status,
        @RequestParam(required=false) Long memberId,
        @RequestParam(required=false) Long copyId) {
        return desk.loans(q,status,memberId,copyId);
    }

    @GetMapping("/loans/{id}")
    public Loan loan(@PathVariable Long id) { return desk.loan(id); }

    @PostMapping({"/loans","/loans/issue"})
    @ResponseStatus(HttpStatus.CREATED)
    public Loan addLoan(@Valid @RequestBody LoanInput body) {
        return desk.issue(body);
    }

    @PutMapping("/loans/{id}")
    public Loan updateLoan(@PathVariable Long id,@Valid @RequestBody Due body) {
        return desk.due(id,body);
    }

    @DeleteMapping("/loans/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteLoan(@PathVariable Long id) { desk.deleteLoan(id); }

    @GetMapping("/reservations")
    public List<Reservation> reservations(@RequestParam(defaultValue="") String q,
        @RequestParam(required=false) String status,
        @RequestParam(required=false) Long memberId,
        @RequestParam(required=false) Long bookId) {
        return desk.reservations(q,status,memberId,bookId);
    }

    @GetMapping("/reservations/{id}")
    public Reservation reservation(@PathVariable Long id) { return desk.reservation(id); }

    @PostMapping("/reservations")
    @ResponseStatus(HttpStatus.CREATED)
    public Reservation addReservation(@Valid @RequestBody ReservationInput body) {
        return desk.reserve(body);
    }

    @PutMapping("/reservations/{id}")
    public Reservation updateReservation(@PathVariable Long id,@Valid @RequestBody Expiry body) {
        return desk.expiry(id,body);
    }

    @DeleteMapping("/reservations/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteReservation(@PathVariable Long id) { desk.deleteReservation(id); }

    @GetMapping("/loans/overdue")
    public List<Loan> overdue() { return desk.loans("","OVERDUE",null,null); }

    @PutMapping("/loans/{id}/return")
    public Loan giveBack(@PathVariable Long id,@Valid @RequestBody ReturnInput body) {
        return desk.giveBack(id,body);
    }

    @PutMapping("/reservations/{id}/cancel")
    public Reservation cancel(@PathVariable Long id) { return desk.cancel(id); }

    @PutMapping("/reservations/{id}/fulfill")
    public Loan fulfill(@PathVariable Long id,@Valid @RequestBody Fulfill body) {
        return desk.fulfill(id,body);
    }
}
