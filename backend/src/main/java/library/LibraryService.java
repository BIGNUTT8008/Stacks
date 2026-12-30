package library;

import java.util.*;
import java.time.LocalDate;
import java.util.stream.Collectors;
import jakarta.persistence.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
import static library.Requests.*;

@Service
@Transactional(isolation=Isolation.READ_COMMITTED)
public class LibraryService {
    private final EntityManager em;
    private final BookRepository books;
    private final BookCopyRepository copies;
    private final MemberRepository members;
    private final LoanRepository loans;
    private final ReservationRepository reservations;

    public LibraryService(EntityManager em, BookRepository books, BookCopyRepository copies,
                          MemberRepository members, LoanRepository loans, ReservationRepository reservations) {
        this.em=em;
        this.books=books;
        this.copies=copies;
        this.members=members;
        this.loans=loans;
        this.reservations=reservations;
    }

    // Dashboard and API reads also compute these states immediately at the date boundary.
    @org.springframework.scheduling.annotation.Scheduled(fixedDelay=60000)
    public void refreshDates() {
        em.createQuery("update Loan l set l.loanStatus='OVERDUE' where l.returnDate is null and l.loanStatus='ACTIVE' and l.dueDate < :today")
            .setParameter("today",today()).executeUpdate();
        em.createQuery("update Reservation r set r.reservationStatus='EXPIRED' where r.reservationStatus='ACTIVE' and r.expiryDate < :today")
            .setParameter("today",today()).executeUpdate();
    }
    private void validDate(LocalDate date,String field) {
        check(date.getYear()<1000 || date.getYear()>9999,field,"Use a year from 1000 through 9999.");
    }
    private LocalDate today() { return LocalDate.now(); }
    private void reject(boolean bad,String reason) {
        if(bad) throw new Problem(409,reason,null);
    }
    private void check(boolean bad,String field,String message) {
        if(bad) throw new Problem(400,message,field);
    }
    private <T> T require(T value,Class<T> type) {
        if(value==null) throw new Problem(404,type.getSimpleName()+" not found.",null);
        return value;
    }
    private <T> T lock(Class<T> type,Long id) {
        return require(em.find(type,id,LockModeType.PESSIMISTIC_WRITE),type);
    }
    // Read only the immutable parent key before acquiring the title lock.
    private BookCopy lockCopy(Long id) {
        Long title=em.createQuery("select c.bookId from BookCopy c where c.copyId=:id",Long.class)
            .setParameter("id",id).getResultStream().findFirst()
            .orElseThrow(()->new Problem(404,"BookCopy not found.",null));
        lock(Book.class,title);
        return lock(BookCopy.class,id);
    }
    private void active(Member m) {
        reject(!"ACTIVE".equals(m.memberStatus),"Member is inactive.");
    }
    private Loan current(Loan l) {
        l.loanStatus=l.returnDate!=null?"RETURNED":l.dueDate.isBefore(today())?"OVERDUE":"ACTIVE";
        return l;
    }
    private Reservation current(Reservation r) {
        if("ACTIVE".equals(r.reservationStatus) && r.expiryDate.isBefore(today()))
            r.reservationStatus="EXPIRED";
        return r;
    }
    private List<Reservation> waiting(Long bookId) {
        return reservations.findByBookIdAndReservationStatusOrderByReservationDateAscReservationIdAsc(bookId,"ACTIVE")
            .stream().map(this::current).filter(r->r.reservationStatus.equals("ACTIVE")).toList();
    }
    private boolean match(String q,Object... values) {
        return Arrays.stream(values).filter(Objects::nonNull)
            .anyMatch(v->v.toString().toLowerCase(Locale.ROOT).contains(q.strip().toLowerCase(Locale.ROOT)));
    }
    private boolean same(Object filter,Object actual) { return filter==null || filter.equals(actual); }

    public Book book(Long id) { return require(em.find(Book.class,id),Book.class); }
    public Member member(Long id) { return require(em.find(Member.class,id),Member.class); }
    public BookCopy copy(Long id) { return require(em.find(BookCopy.class,id),BookCopy.class); }
    @Transactional(readOnly=true)
    public Loan loan(Long id) { return current(require(em.find(Loan.class,id),Loan.class)); }
    @Transactional(readOnly=true)
    public Reservation reservation(Long id) { return current(require(em.find(Reservation.class,id),Reservation.class)); }

    public List<Book> books(String q) {
        return books.findAll().stream().filter(b->match(q,b.title,b.authorName,b.isbn,b.category,b.publisher)).toList();
    }
    public List<Member> members(String q,String status) {
        return members.findAll().stream().filter(m->same(status,m.memberStatus)
            && match(q,m.fullName,m.membershipNumber,m.email,m.phone)).toList();
    }
    public List<BookCopy> copies(String q,String status,Long bookId) {
        return copies.findAll().stream().filter(c->same(status,c.copyStatus) && same(bookId,c.bookId)
            && match(q,c.accessionNumber,c.shelfLocation,c.conditionNotes)).toList();
    }
    @Transactional(readOnly=true)
    public List<Loan> loans(String q,String status,Long memberId,Long copyId) {
        return loans.findAll().stream().map(this::current).filter(l->same(status,l.loanStatus)
            && same(memberId,l.memberId) && same(copyId,l.copyId) && match(q,l.loanNumber)).toList();
    }
    @Transactional(readOnly=true)
    public List<Reservation> reservations(String q,String status,Long memberId,Long bookId) {
        return reservations.findAll().stream().map(this::current).filter(r->same(status,r.reservationStatus)
            && same(memberId,r.memberId) && same(bookId,r.bookId) && match(q,r.reservationId,r.bookId,r.memberId))
            .sorted(Comparator.comparing((Reservation r)->r.reservationDate).thenComparing(r->r.reservationId)).toList();
    }

    public Book saveBook(Long id,BookInput x) {
        check(x.publicationYear()!=null && x.publicationYear()>today().getYear(),"publicationYear","Year is in the future.");
        Book b=id==null?new Book():lock(Book.class,id);
        b.isbn=x.isbn();
        b.title=x.title().strip();
        b.authorName=x.authorName().strip();
        b.publisher=x.publisher();
        b.category=x.category();
        b.publicationYear=x.publicationYear();
        return books.saveAndFlush(b);
    }
    public Member saveMember(Long id,MemberInput x) {
        validDate(x.joinDate(),"joinDate");
        Member m=id==null?new Member():lock(Member.class,id);
        if(id!=null) {
            reject(!m.joinDate.equals(x.joinDate()) && (loans.existsByMemberId(id)||reservations.existsByMemberId(id)),
                "Join date is fixed once history exists.");
            if("INACTIVE".equals(x.memberStatus())) {
                reject(loans.existsByMemberIdAndReturnDateIsNull(id),"Return outstanding loans first.");
                reject(reservations.existsByMemberIdAndReservationStatusAndExpiryDateGreaterThanEqual(id,"ACTIVE",today()),"Cancel outstanding reservations first.");
            }
        }
        m.membershipNumber=x.membershipNumber().strip();
        m.fullName=x.fullName().strip();
        m.email=x.email();
        m.phone=x.phone();
        m.joinDate=x.joinDate();
        m.memberStatus=x.memberStatus();
        return members.saveAndFlush(m);
    }
    public BookCopy saveCopy(Long id,BookCopyInput x) {
        lock(Book.class,x.bookId());
        BookCopy c=id==null?new BookCopy():lock(BookCopy.class,id);
        reject(id!=null && !x.bookId().equals(c.bookId),"Cannot move a copy between titles.");
        boolean open=id!=null && loans.existsByCopyIdAndReturnDateIsNull(id);
        reject(open!="ISSUED".equals(x.copyStatus()),"Use issue or return to change lending status.");
        c.bookId=x.bookId();
        c.accessionNumber=x.accessionNumber().strip();
        c.shelfLocation=x.shelfLocation();
        c.copyStatus=x.copyStatus();
        c.conditionNotes=x.conditionNotes();
        return copies.saveAndFlush(c);
    }

    public Loan issue(LoanInput x) { return issue(x,null); }
    private Loan issue(LoanInput x,Long expectedReservation) {
        validDate(x.issueDate(),"issueDate");
        validDate(x.dueDate(),"dueDate");
        Member m=lock(Member.class,x.memberId());
        active(m);
        BookCopy c=lockCopy(x.copyId());
        reject(!"AVAILABLE".equals(c.copyStatus) || loans.existsByCopyIdAndReturnDateIsNull(c.copyId),
            "Copy is not available.");
        check(x.issueDate().isBefore(m.joinDate),"issueDate","Cannot precede membership.");
        check(x.dueDate().isBefore(x.issueDate()),"dueDate","Due date must be on or after issue.");
        List<Reservation> queue=waiting(c.bookId);
        Reservation first=queue.isEmpty()?null:queue.get(0);
        reject(expectedReservation!=null && (first==null || !expectedReservation.equals(first.reservationId)),
            "Only the first active reservation can be fulfilled with a matching copy.");
        if(first!=null) {
            reject(!first.memberId.equals(m.memberId),"This title is reserved for the next reader in line.");
            check(x.issueDate().isBefore(first.reservationDate),"issueDate","Cannot precede reservation.");
            first.reservationStatus="FULFILLED";
        }
        Loan l=new Loan();
        l.loanNumber=x.loanNumber().strip();
        l.memberId=m.memberId;
        l.copyId=c.copyId;
        l.issueDate=x.issueDate();
        l.dueDate=x.dueDate();
        c.copyStatus="ISSUED";
        return loans.saveAndFlush(current(l));
    }
    public Loan due(Long id,Due x) {
        validDate(x.dueDate(),"dueDate");
        Loan l=lock(Loan.class,id);
        reject(l.returnDate!=null,"Returned loans are closed.");
        check(x.dueDate().isBefore(l.issueDate),"dueDate","Cannot precede issue.");
        l.dueDate=x.dueDate();
        return current(l);
    }
    public Loan giveBack(Long id,ReturnInput x) {
        Loan l=lock(Loan.class,id);
        reject(l.returnDate!=null,"Already returned.");
        BookCopy c=lockCopy(l.copyId);
        c.copyStatus=x.damaged()?"MAINTENANCE":"AVAILABLE";
        l.returnDate=today();
        return current(l);
    }

    public Reservation reserve(ReservationInput x) {
        validDate(x.reservationDate(),"reservationDate");
        validDate(x.expiryDate(),"expiryDate");
        Member m=lock(Member.class,x.memberId());
        active(m);
        lock(Book.class,x.bookId());
        check(!today().equals(x.reservationDate()),"reservationDate","Reserve today to preserve queue order.");
        check(x.expiryDate().isBefore(x.reservationDate()),"expiryDate","Cannot precede reservation.");
        reject(copies.existsByBookIdAndCopyStatus(x.bookId(),"AVAILABLE"),"An available copy exists.");
        reject(waiting(x.bookId()).stream().anyMatch(r->r.memberId.equals(m.memberId)),"Already reserved by this member.");
        Reservation r=new Reservation();
        r.bookId=x.bookId();
        r.memberId=m.memberId;
        r.reservationDate=x.reservationDate();
        r.expiryDate=x.expiryDate();
        r.reservationStatus="ACTIVE";
        return reservations.saveAndFlush(r);
    }
    private Reservation pending(Long id) {
        Reservation r=current(lock(Reservation.class,id));
        reject(!"ACTIVE".equals(r.reservationStatus),"Only active reservations may change.");
        return r;
    }
    public Reservation expiry(Long id,Expiry x) {
        validDate(x.expiryDate(),"expiryDate");
        Reservation r=pending(id);
        check(x.expiryDate().isBefore(today()),"expiryDate","Expiry cannot be in the past.");
        r.expiryDate=x.expiryDate();
        return r;
    }
    public Reservation cancel(Long id) {
        Reservation r=pending(id);
        r.reservationStatus="CANCELLED";
        return r;
    }
    public Loan fulfill(Long id,Fulfill x) {
        Long member=em.createQuery("select r.memberId from Reservation r where r.reservationId=:id",Long.class)
            .setParameter("id",id).getResultStream().findFirst()
            .orElseThrow(()->new Problem(404,"Reservation not found.",null));
        return issue(new LoanInput(x.loanNumber(),x.copyId(),member,today(),x.dueDate()),id);
    }

    public void deleteBook(Long id) {
        Book b=lock(Book.class,id);
        reject(copies.existsByBookId(id)||reservations.existsByBookId(id),"Title has copies or reservation history.");
        books.delete(b);
    }
    public void deleteMember(Long id) {
        Member m=lock(Member.class,id);
        reject(loans.existsByMemberId(id)||reservations.existsByMemberId(id),"History exists. Deactivate instead.");
        members.delete(m);
    }
    public void deleteCopy(Long id) {
        BookCopy c=lockCopy(id);
        reject(loans.existsByCopyId(id),"Copy has loan history.");
        copies.delete(c);
    }
    public void deleteLoan(Long id) {
        loan(id);
        throw new Problem(409,"Loan history is retained. Use return.",null);
    }
    public void deleteReservation(Long id) {
        reservation(id);
        throw new Problem(409,"Reservation history is retained. Use cancel.",null);
    }

    public record Availability(Long bookId,String title,long total,long available) {}
    public record Dashboard(LocalDate today,long availableCopies,long activeLoans,long overdueLoans,
                            Map<String,Long> copyStatuses,Map<String,Long> loanStatuses,
                            List<Availability> availability,List<Loan> overdue) {}
    @Transactional(isolation=Isolation.REPEATABLE_READ,readOnly=true)
    public Dashboard dashboard() {
        List<BookCopy> all=copies.findAll();
        var counts=all.stream().collect(Collectors.groupingBy(c->c.copyStatus,Collectors.counting()));
        var circulation=loans("",null,null,null);
        var totals=circulation.stream().collect(Collectors.groupingBy(l->l.loanStatus,Collectors.counting()));
        var late=circulation.stream().filter(l->l.loanStatus.equals("OVERDUE")).toList();
        var byTitle=all.stream().collect(Collectors.groupingBy(c->c.bookId));
        var report=books.findAll().stream().map(b->{
            var stock=byTitle.getOrDefault(b.bookId,List.of());
            return new Availability(b.bookId,b.title,stock.size(),
                stock.stream().filter(c->c.copyStatus.equals("AVAILABLE")).count());
        }).toList();
        return new Dashboard(today(),counts.getOrDefault("AVAILABLE",0L),totals.getOrDefault("ACTIVE",0L)+late.size(),
            late.size(),counts,totals,report,late);
    }
}
