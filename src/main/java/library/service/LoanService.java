package library.service;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Objects;
import library.model.Copy;
import library.model.Loan;
import library.model.Member;
import library.model.Reservation;
public class LoanService {
    public static final int SUSPENSION_DAYS = 7;
    private final Catalog catalog;
    private final MemberRegistry members;
    private final Mailer mailer;
    private final Clock clock;
    public LoanService(Catalog catalog, MemberRegistry members, Mailer mailer, Clock clock) {
        this.catalog = Objects.requireNonNull(catalog);
        this.members = Objects.requireNonNull(members);
        this.mailer = Objects.requireNonNull(mailer);
        this.clock = Objects.requireNonNull(clock);
    }
    private LocalDate today() { return LocalDate.now(clock); }
    public Loan lendCopy(String memberNumber, String inventoryNumber) {
        Member member = members.find(memberNumber);
        Copy copy = catalog.findCopy(inventoryNumber);
        return member.borrow(copy, today());
    }
    public void returnCopy(String inventoryNumber) {
        Copy copy = catalog.findCopy(inventoryNumber);
        Loan loan = copy.getCurrentLoan().orElseThrow(
            () -> new IllegalStateException("Copy has no current loan: " + inventoryNumber));
        LocalDate today = today();
        loan.close(today);
        if (loan.isLate(today)) {
            loan.getMember().suspend(today.plusDays(SUSPENSION_DAYS));
        }
        Reservation reservation = copy.firstReservation();
        if (reservation != null) {
            reservation.copyReturned();
            mailer.notifyAvailable(reservation);
        }
    }
}
