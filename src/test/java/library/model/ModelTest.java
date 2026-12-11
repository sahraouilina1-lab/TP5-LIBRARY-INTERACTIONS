package library.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ModelTest {
    private static final LocalDate DAY = LocalDate.of(2026, 10, 1);
    private Author author;
    private Book book;
    private Copy copy;
    private Member student;

    @BeforeEach
    void setUp() {
        author = new Author("First author");
        book = new Book("978-0-00-000001-1", "Software Engineering", 2016, author);
        copy = new Copy("C-001", book);
        student = new StudentMember("M-01", "Student 1", "s1@example.org", "L3");
    }

    @Test
    void bookAndAuthorKnowEachOther() {
        assertTrue(book.getAuthors().contains(author));
        assertTrue(author.getBooks().contains(book));
    }

    @Test
    void newCopyIsAvailableAndRegisteredWithBook() {
        assertTrue(copy.isAvailable());
        assertEquals(1, book.getCopies().size());
        assertEquals(1, book.availableCopies());
    }

    @Test
    void borrowingLinksLoanToMemberAndCopyAndChangesStatus() {
        Loan loan = student.borrow(copy, DAY);
        assertTrue(student.getLoans().contains(loan));
        assertTrue(copy.getLoans().contains(loan));
        assertSame(student, loan.getMember());
        assertSame(copy, loan.getCopy());
        assertEquals(CopyStatus.BORROWED, copy.getStatus());
    }

    @Test
    void studentCannotBorrowSixthActiveCopy() {
        for (int i = 0; i < 5; i++) {
            Book anotherBook = new Book("ISBN-" + i, "Book " + i, 2020, author);
            student.borrow(new Copy("CP-" + i, anotherBook), DAY);
        }
        Book sixthBook = new Book("ISBN-6", "Sixth book", 2020, author);
        assertThrows(IllegalStateException.class,
                () -> student.borrow(new Copy("CP-6", sixthBook), DAY));
    }

    @Test
    void teacherCanBorrowTenCopies() {
        Member teacher = new TeacherMember("T-01", "Teacher", "t@example.org", "CS");
        for (int i = 0; i < 10; i++) {
            Book b = new Book("T-ISBN-" + i, "Teacher book " + i, 2020, author);
            teacher.borrow(new Copy("T-C-" + i, b), DAY);
        }
        assertEquals(10, teacher.getLoans().size());
        assertFalse(teacher.canBorrow());
    }

    @Test
    void sameCopyCannotBeBorrowedTwiceAtSameTime() {
        student.borrow(copy, DAY);
        Member anotherStudent = new StudentMember("M-02", "Student 2", "s2@example.org", "L3");
        assertThrows(IllegalStateException.class, () -> anotherStudent.borrow(copy, DAY));
    }

    @Test
    void closingLoanMakesCopyAvailableAndKeepsLoanHistory() {
        Loan loan = student.borrow(copy, DAY);
        loan.close(DAY.plusDays(10));
        assertTrue(copy.isAvailable());
        assertTrue(loan.isClosed());
        assertEquals(1, copy.getLoans().size());
        assertEquals(1, student.getLoans().size());
    }

    @Test
    void loanIsDueAfterFourteenDaysAndLateFromFollowingDay() {
        Loan loan = student.borrow(copy, DAY);
        assertEquals(DAY.plusDays(14), loan.getDueDate());
        assertFalse(loan.isLate(DAY.plusDays(14)));
        assertTrue(loan.isLate(DAY.plusDays(15)));
    }

    @Test
    void collectionsReturnedByGettersCannotBeModified() {
        assertThrows(UnsupportedOperationException.class,
                () -> book.getAuthors().add(new Author("Another")));
        assertThrows(UnsupportedOperationException.class,
                () -> author.getBooks().clear());
        assertThrows(UnsupportedOperationException.class,
                () -> student.getLoans().clear());
    }

    @Test
    void onlyAvailableCopyCanBeMarkedLost() {
        copy.markLost();
        assertEquals(CopyStatus.LOST, copy.getStatus());
        Book b = new Book("ISBN-B", "Borrowed", 2020, author);
        Copy borrowedCopy = new Copy("C-B", b);
        student.borrow(borrowedCopy, DAY);
        assertThrows(IllegalStateException.class, borrowedCopy::markLost);
    }

    @Test
    void reservationIsRegisteredOnBothMemberAndBookAndKeepsOrder() {
        Member teacher = new TeacherMember("T-02", "Teacher", "t2@example.org", "CS");
        Reservation first = student.reserve(book, DAY);
        Reservation second = teacher.reserve(book, DAY.plusDays(1));
        assertTrue(student.getReservations().contains(first));
        assertTrue(book.getReservations().contains(first));
        assertSame(first, book.firstReservation());
        assertEquals(List.of(first, second), book.getReservations());
    }

    @Test
    void partEScenarioBookHasTwoAuthorsTwoCopiesStudentBorrowsBothTeacherReserves() {
        Author secondAuthor = new Author("Second author");
        book.addAuthor(secondAuthor);
        Copy secondCopy = new Copy("C-002", book);
        Loan firstLoan = student.borrow(copy, DAY);
        Loan secondLoan = student.borrow(secondCopy, DAY);
        Member teacher = new TeacherMember("T-03", "Teacher", "t3@example.org", "CS");
        Reservation reservation = teacher.reserve(book, DAY.plusDays(1));

        assertEquals(2, book.getAuthors().size());
        assertEquals(2, book.getCopies().size());
        assertSame(student, firstLoan.getMember());
        assertSame(student, secondLoan.getMember());
        assertEquals(CopyStatus.BORROWED, copy.getStatus());
        assertEquals(CopyStatus.BORROWED, secondCopy.getStatus());
        assertSame(book, reservation.getBook());
        assertSame(reservation, book.firstReservation());
    }

    @Test
    void suspendedMemberCannotBorrowUntilSuspensionEnd() {
        student.suspend(DAY.plusDays(7));
        assertTrue(student.isSuspended(DAY));
        assertFalse(student.canBorrow(DAY));
        assertFalse(student.isSuspended(DAY.plusDays(7)));
        assertTrue(student.canBorrow(DAY.plusDays(7)));
    }

    @Test
    void onlyWaitingReservationIsReturnedAsFirstReservation() {
        Reservation first = student.reserve(book, DAY);
        first.cancel();
        Member teacher = new TeacherMember("T-W", "Teacher", "tw@example.org", "CS");
        Reservation second = teacher.reserve(book, DAY.plusDays(1));
        assertSame(second, book.firstReservation());
    }

    @Test
    void returningCopyMakesWaitingReservationAvailableAndBorrowingFulfillsIt() {
        Loan loan = student.borrow(copy, DAY);
        Member teacher = new TeacherMember("T-F", "Teacher", "tf@example.org", "CS");
        Reservation reservation = teacher.reserve(book, DAY.plusDays(1));
        loan.close(DAY.plusDays(2));
        reservation.copyReturned();
        assertEquals(ReservationStatus.AVAILABLE, reservation.getStatus());
        teacher.borrow(copy, DAY.plusDays(3));
        assertEquals(ReservationStatus.FULFILLED, reservation.getStatus());
    }

    @Test
    void memberCannotCreateSecondOpenReservationForSameBook() {
        student.reserve(book, DAY);
        assertThrows(IllegalStateException.class, () -> student.reserve(book, DAY.plusDays(1)));
    }
}
