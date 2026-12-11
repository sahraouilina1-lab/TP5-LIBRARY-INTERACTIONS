package library.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class Copy {
    private final String inventoryNumber;
    private final Book book;
    private CopyStatus status = CopyStatus.AVAILABLE;
    private final List<Loan> loans = new ArrayList<>();

    public Copy(String inventoryNumber, Book book) {
        this.inventoryNumber = Objects.requireNonNull(inventoryNumber, "inventoryNumber");
        this.book = Objects.requireNonNull(book, "book");
        book.registerCopy(this);
    }

    public String getInventoryNumber() { return inventoryNumber; }
    public Book getBook() { return book; }
    public CopyStatus getStatus() { return status; }

    public boolean isAvailable() {
        return status == CopyStatus.AVAILABLE;
    }

    public List<Loan> getLoans() {
        return Collections.unmodifiableList(loans);
    }

    public Reservation firstReservation() { return book.firstReservation(); }

    public Optional<Loan> getCurrentLoan() {
        return loans.stream().filter(loan -> !loan.isClosed()).reduce((first, second) -> second);
    }

    void registerLoan(Loan loan) {
        loans.add(Objects.requireNonNull(loan, "loan"));
        status = CopyStatus.BORROWED;
    }

    void makeAvailable() {
        if (status != CopyStatus.LOST) {
            status = CopyStatus.AVAILABLE;
        }
    }

    public void markLost() {
        if (!isAvailable()) {
            throw new IllegalStateException("Only an available copy can be marked lost");
        }
        status = CopyStatus.LOST;
    }
}
