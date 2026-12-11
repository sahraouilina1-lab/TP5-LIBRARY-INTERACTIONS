package library.model;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
public abstract class Member {
    private final String memberNumber, name, email;
    private final List<Loan> loans = new ArrayList<>();
    private final List<Reservation> reservations = new ArrayList<>();
    private LocalDate suspendedUntil;
    protected Member(String memberNumber, String name, String email) {
        this.memberNumber = Objects.requireNonNull(memberNumber);
        this.name = Objects.requireNonNull(name);
        this.email = Objects.requireNonNull(email);
    }
    public String getMemberNumber() { return memberNumber; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public abstract int maxLoans();
    public LocalDate getSuspendedUntil() { return suspendedUntil; }
    public void suspend(LocalDate until) {
        Objects.requireNonNull(until, "until");
        if (suspendedUntil == null || until.isAfter(suspendedUntil)) suspendedUntil = until;
    }
    public boolean isSuspended(LocalDate today) {
        Objects.requireNonNull(today, "today");
        return suspendedUntil != null && today.isBefore(suspendedUntil);
    }
    public boolean canBorrow(LocalDate today) {
        long active = loans.stream().filter(l -> !l.isClosed()).count();
        return !isSuspended(today) && active < maxLoans();
    }
    /** Compatibility helper for model-only callers; service code should pass its controlled date. */
    @Deprecated public boolean canBorrow() { return canBorrow(LocalDate.now()); }
    public Loan borrow(Copy copy, LocalDate startDate) {
        Objects.requireNonNull(copy); Objects.requireNonNull(startDate);
        if (!canBorrow(startDate)) throw new IllegalStateException("Member cannot borrow today");
        if (!copy.isAvailable()) throw new IllegalStateException("Copy is not available");
        Loan loan = Loan.create(this, copy, startDate);
        loans.add(loan); copy.registerLoan(loan);
        Reservation reservation = reservations.stream()
            .filter(r -> r.getBook() == copy.getBook() && r.getStatus() == ReservationStatus.AVAILABLE)
            .findFirst().orElse(null);
        if (reservation != null) reservation.fulfill();
        return loan;
    }
    public Reservation reserve(Book book, LocalDate date) {
        Objects.requireNonNull(book); Objects.requireNonNull(date);
        boolean duplicate = reservations.stream().anyMatch(r -> r.getBook() == book && r.isOpen());
        if (duplicate) throw new IllegalStateException("An open reservation for this book already exists");
        Reservation r = Reservation.create(this, book, date);
        reservations.add(r); book.registerReservation(r); return r;
    }
    public List<Loan> getLoans() { return Collections.unmodifiableList(loans); }
    public List<Reservation> getReservations() { return Collections.unmodifiableList(reservations); }
}
