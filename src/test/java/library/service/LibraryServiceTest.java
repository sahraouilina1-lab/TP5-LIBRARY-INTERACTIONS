package library.service;
import library.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
class LibraryServiceTest {
    private static final LocalDate START = LocalDate.of(2026, 10, 1);
    private Author author;
    private Book book;
    private Copy copy;
    private StudentMember student;
    private Catalog catalog;
    private MemberRegistry registry;
    private TestClock clock;
    private FakeMailer mailer;
    private LoanService loans;
    private ReservationService reservations;
    @BeforeEach void setUp() {
        author = new Author("Author");
        book = new Book("ISBN-1", "Software Engineering", 2020, author);
        copy = new Copy("C-1", book);
        student = new StudentMember("M-1", "Student", "student@example.org", "L3");
        catalog = new Catalog(); catalog.addBook(book); catalog.addCopy(copy);
        registry = new MemberRegistry(); registry.register(student);
        clock = new TestClock("2026-10-01T10:00:00Z");
        mailer = new FakeMailer();
        loans = new LoanService(catalog, registry, mailer, clock);
        reservations = new ReservationService(catalog, mailer, clock);
    }
    @Test void lendCopyUsesControlledClockAndDueDateIsFourteenDaysLater() {
        Loan loan = loans.lendCopy("M-1", "C-1");
        assertEquals(START, loan.getLoanDate());
        assertEquals(START.plusDays(14), loan.getDueDate());
    }
    @Test void unknownMemberIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> loans.lendCopy("UNKNOWN", "C-1"));
    }
    @Test void returnTwentyDaysAfterLoanSuspendsMemberForSevenDays() {
        Loan loan = loans.lendCopy("M-1", "C-1");
        clock.advanceDays(20);
        loans.returnCopy("C-1");
        assertTrue(loan.isClosed());
        assertEquals(START.plusDays(27), student.getSuspendedUntil());
        assertTrue(student.isSuspended(START.plusDays(20)));
        assertFalse(student.isSuspended(START.plusDays(27)));
    }
    @Test void returnOnDueDateDoesNotSuspendMember() {
        loans.lendCopy("M-1", "C-1");
        clock.advanceDays(14);
        loans.returnCopy("C-1");
        assertNull(student.getSuspendedUntil());
    }
    @Test void returnNotifiesFirstWaitingMember() {
        Member first = new StudentMember("M-2", "First", "first@example.org", "L3");
        Member second = new StudentMember("M-3", "Second", "second@example.org", "L3");
        first.reserve(book, START);
        second.reserve(book, START.plusDays(1));
        loans.lendCopy("M-1", "C-1");
        clock.advanceDays(3);
        loans.returnCopy("C-1");
        assertEquals(ReservationStatus.AVAILABLE, first.getReservations().get(0).getStatus());
        assertEquals(ReservationStatus.WAITING, second.getReservations().get(0).getStatus());
        assertEquals(java.util.List.of("available:M-2"), mailer.messages);
    }
    @Test void noReservationWhenACopyIsAvailable() {
        assertEquals(Optional.empty(), reservations.reserve(student, "ISBN-1"));
        assertTrue(mailer.messages.isEmpty());
    }
    @Test void reservationAndConfirmationWhenAllCopiesAreOnLoan() {
        loans.lendCopy("M-1", "C-1");
        Member other = new StudentMember("M-2", "Other", "other@example.org", "L3");
        Optional<Reservation> result = reservations.reserve(other, "ISBN-1");
        assertTrue(result.isPresent());
        assertEquals(ReservationStatus.WAITING, result.get().getStatus());
        assertEquals(java.util.List.of("confirmation:M-2:ISBN-1"), mailer.messages);
    }
    @Test void secondReservationOfSameBookIsRefused() {
        loans.lendCopy("M-1", "C-1");
        reservations.reserve(student, "ISBN-1");
        assertThrows(IllegalStateException.class, () -> reservations.reserve(student, "ISBN-1"));
    }
    @Test void borrowingReservedBookFulfillsReservation() {
        loans.lendCopy("M-1", "C-1");
        Reservation reservation = reservations.reserve(student, "ISBN-1").orElseThrow();
        // The copy is returned, making the first waiting reservation available.
        clock.advanceDays(1);
        loans.returnCopy("C-1");
        assertEquals(ReservationStatus.AVAILABLE, reservation.getStatus());
        // A fresh service call borrows the now-available copy and fulfills the reservation.
        loans.lendCopy("M-1", "C-1");
        assertEquals(ReservationStatus.FULFILLED, reservation.getStatus());
    }
    @Test void unknownCopyIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> loans.returnCopy("NO-COPY"));
    }
}
